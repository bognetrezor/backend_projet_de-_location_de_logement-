package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant une réservation d'achat
 */
@Entity
@Table(name = "reservations_achat")
@EntityListeners(AuditingEntityListener.class)
public class ReservationAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Informations de l'acheteur
    @NotBlank(message = "Le nom complet est requis")
    @Column(name = "nom_complet", nullable = false, length = 100)
    private String nomComplet;

    @NotBlank(message = "Le numéro de paiement est requis")
    @Column(name = "numero_paiement", nullable = false, length = 20)
    private String numeroPaiement;

    @NotBlank(message = "Le téléphone est requis")
    @Column(nullable = false, length = 20)
    private String telephone;

    // Détails de la réservation
    @NotNull(message = "La date de réservation est requise")
    @Column(name = "date_reservation", nullable = false)
    private LocalDateTime dateReservation;

    @Column(name = "date_reservation_souhaitee")
    private LocalDateTime dateReservationSouhaitee;

    @Column(name = "date_debut_location")
    private LocalDateTime dateDebutLocation;

    @Column(name = "date_fin_location")
    private LocalDateTime dateFinLocation;

    @NotNull(message = "La durée en mois est requise")
    @Min(value = 1, message = "La durée minimum est de 1 mois")
    @Column(name = "duree_en_mois", nullable = false)
    private Integer dureeEnMois;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Le mode de paiement est requis")
    @Column(name = "mode_paiement", nullable = false)
    private ModePaiement modePaiement;

    @Column(name = "montant_total", precision = 10, scale = 2)
    private BigDecimal montantTotal;

    // Informations complémentaires
    @Column(name = "message_proprietaire", length = 1000)
    private String messageProprietaire;

    @NotNull(message = "L'acceptation de réservation est requise")
    @Column(name = "accepte_reservation", nullable = false)
    private Boolean accepteReservation;

    // Statut et validation
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    @Column(name = "validee_par_proprietaire")
    private Boolean valideeParProprietaire = false;

    @Column(name = "date_validation_proprietaire")
    private LocalDateTime dateValidationProprietaire;

    @Column(name = "commentaire_proprietaire", length = 500)
    private String commentaireProprietaire;

    // Métadonnées
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acheteur_id", nullable = false)
    private User acheteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logement_id", nullable = false)
    private Logement logement;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private PaiementSimule paiement;

    // Constructeurs
    public ReservationAchat() {}

    public ReservationAchat(String nomComplet, String numeroPaiement, String telephone,
                           LocalDateTime dateReservation, Integer dureeEnMois,
                           ModePaiement modePaiement, Boolean accepteReservation,
                           User acheteur, Logement logement) {
        this.nomComplet = nomComplet;
        this.numeroPaiement = numeroPaiement;
        this.telephone = telephone;
        this.dateReservation = dateReservation;
        this.dureeEnMois = dureeEnMois;
        this.modePaiement = modePaiement;
        this.accepteReservation = accepteReservation;
        this.acheteur = acheteur;
        this.logement = logement;
        
        // Calcul automatique du montant
        if (logement != null && dureeEnMois != null) {
            this.montantTotal = logement.getPrix().multiply(BigDecimal.valueOf(dureeEnMois));
        }
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public String getNumeroPaiement() { return numeroPaiement; }
    public void setNumeroPaiement(String numeroPaiement) { this.numeroPaiement = numeroPaiement; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime dateReservation) { this.dateReservation = dateReservation; }

    public LocalDateTime getDateReservationSouhaitee() { return dateReservationSouhaitee; }
    public void setDateReservationSouhaitee(LocalDateTime dateReservationSouhaitee) { 
        this.dateReservationSouhaitee = dateReservationSouhaitee; 
    }

    public LocalDateTime getDateDebutLocation() { return dateDebutLocation; }
    public void setDateDebutLocation(LocalDateTime dateDebutLocation) { 
        this.dateDebutLocation = dateDebutLocation; 
    }

    public LocalDateTime getDateFinLocation() { return dateFinLocation; }
    public void setDateFinLocation(LocalDateTime dateFinLocation) { 
        this.dateFinLocation = dateFinLocation; 
    }

    public Integer getDureeEnMois() { return dureeEnMois; }
    public void setDureeEnMois(Integer dureeEnMois) { 
        this.dureeEnMois = dureeEnMois;
        // Recalculer le montant si possible
        if (this.logement != null && dureeEnMois != null) {
            this.montantTotal = this.logement.getPrix().multiply(BigDecimal.valueOf(dureeEnMois));
        }
    }

    public ModePaiement getModePaiement() { return modePaiement; }
    public void setModePaiement(ModePaiement modePaiement) { this.modePaiement = modePaiement; }

    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }

    public String getMessageProprietaire() { return messageProprietaire; }
    public void setMessageProprietaire(String messageProprietaire) { 
        this.messageProprietaire = messageProprietaire; 
    }

    public Boolean getAccepteReservation() { return accepteReservation; }
    public void setAccepteReservation(Boolean accepteReservation) { 
        this.accepteReservation = accepteReservation; 
    }

    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }

    public Boolean getValideeParProprietaire() { return valideeParProprietaire; }
    public void setValideeParProprietaire(Boolean valideeParProprietaire) { 
        this.valideeParProprietaire = valideeParProprietaire; 
    }

    public LocalDateTime getDateValidationProprietaire() { return dateValidationProprietaire; }
    public void setDateValidationProprietaire(LocalDateTime dateValidationProprietaire) { 
        this.dateValidationProprietaire = dateValidationProprietaire; 
    }

    public String getCommentaireProprietaire() { return commentaireProprietaire; }
    public void setCommentaireProprietaire(String commentaireProprietaire) { 
        this.commentaireProprietaire = commentaireProprietaire; 
    }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { 
        this.dateModification = dateModification; 
    }

    public User getAcheteur() { return acheteur; }
    public void setAcheteur(User acheteur) { this.acheteur = acheteur; }

    public Logement getLogement() { return logement; }
    public void setLogement(Logement logement) { 
        this.logement = logement;
        // Recalculer le montant si possible
        if (logement != null && this.dureeEnMois != null) {
            this.montantTotal = logement.getPrix().multiply(BigDecimal.valueOf(this.dureeEnMois));
        }
    }

    public PaiementSimule getPaiement() { return paiement; }
    public void setPaiement(PaiementSimule paiement) { this.paiement = paiement; }

    // Méthodes utilitaires
    public String getCodeReservation() {
        return "RES_" + getId();
    }

    public boolean isEnAttente() {
        return statut == StatutReservation.EN_ATTENTE;
    }

    public boolean isConfirmee() {
        return statut == StatutReservation.CONFIRME;
    }

    public boolean isAnnulee() {
        return statut == StatutReservation.ANNULE;
    }

    public boolean isTerminee() {
        return statut == StatutReservation.TERMINEE;
    }

    public void validerParProprietaire(String commentaire) {
        this.valideeParProprietaire = true;
        this.dateValidationProprietaire = LocalDateTime.now();
        this.commentaireProprietaire = commentaire;
        this.statut = StatutReservation.CONFIRME;
    }

    public void refuserParProprietaire(String motif) {
        this.valideeParProprietaire = false;
        this.dateValidationProprietaire = LocalDateTime.now();
        this.commentaireProprietaire = motif;
        this.statut = StatutReservation.ANNULE;
    }

    @Override
    public String toString() {
        return "ReservationAchat{" +
                "id=" + id +
                ", nomComplet='" + nomComplet + '\'' +
                ", dureeEnMois=" + dureeEnMois +
                ", montantTotal=" + montantTotal +
                ", statut=" + statut +
                ", logementId=" + (logement != null ? logement.getId() : null) +
                '}';
    }
}
