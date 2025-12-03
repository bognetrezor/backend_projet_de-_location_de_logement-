package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant un paiement simulé
 */
@Entity
@Table(name = "paiements_simules")
@EntityListeners(AuditingEntityListener.class)
public class PaiementSimule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le numéro de paiement est requis")
    @Column(name = "numero_paiement", nullable = false, length = 20)
    private String numeroPaiement;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "L'opérateur est requis")
    @Column(nullable = false)
    private ModePaiement operateur;

    @NotNull(message = "Le montant est requis")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statut = StatutPaiement.PENDING;

    @Column(name = "code_transaction", length = 50)
    private String codeTransaction;

    @Column(name = "reference_externe", length = 100)
    private String referenceExterne;

    // Simulation spécifique
    @Column(name = "simulation_reussie")
    private Boolean simulationReussie;

    @Column(name = "motif_echec", length = 200)
    private String motifEchec;

    @Column(name = "delai_simulation")
    private Integer delaiSimulation; // en millisecondes

    @Column(name = "simulation_mode", nullable = false)
    private Boolean simulationMode = true;

    // Métadonnées
    @CreatedDate
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @LastModifiedDate
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    // Relations
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private ReservationAchat reservation;

    // Constructeurs
    public PaiementSimule() {}

    public PaiementSimule(String numeroPaiement, ModePaiement operateur, 
                         BigDecimal montant, ReservationAchat reservation) {
        this.numeroPaiement = numeroPaiement;
        this.operateur = operateur;
        this.montant = montant;
        this.reservation = reservation;
        this.codeTransaction = genererCodeTransaction();
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroPaiement() { return numeroPaiement; }
    public void setNumeroPaiement(String numeroPaiement) { this.numeroPaiement = numeroPaiement; }

    public ModePaiement getOperateur() { return operateur; }
    public void setOperateur(ModePaiement operateur) { this.operateur = operateur; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public StatutPaiement getStatut() { return statut; }
    public void setStatut(StatutPaiement statut) { this.statut = statut; }

    public String getCodeTransaction() { return codeTransaction; }
    public void setCodeTransaction(String codeTransaction) { this.codeTransaction = codeTransaction; }

    public String getReferenceExterne() { return referenceExterne; }
    public void setReferenceExterne(String referenceExterne) { this.referenceExterne = referenceExterne; }

    public Boolean getSimulationReussie() { return simulationReussie; }
    public void setSimulationReussie(Boolean simulationReussie) { this.simulationReussie = simulationReussie; }

    public String getMotifEchec() { return motifEchec; }
    public void setMotifEchec(String motifEchec) { this.motifEchec = motifEchec; }

    public Integer getDelaiSimulation() { return delaiSimulation; }
    public void setDelaiSimulation(Integer delaiSimulation) { this.delaiSimulation = delaiSimulation; }

    public Boolean getSimulationMode() { return simulationMode; }
    public void setSimulationMode(Boolean simulationMode) { this.simulationMode = simulationMode; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateModification() { return dateModification; }
    public void setDateModification(LocalDateTime dateModification) { 
        this.dateModification = dateModification; 
    }

    public LocalDateTime getDateTraitement() { return dateTraitement; }
    public void setDateTraitement(LocalDateTime dateTraitement) { this.dateTraitement = dateTraitement; }

    public ReservationAchat getReservation() { return reservation; }
    public void setReservation(ReservationAchat reservation) { this.reservation = reservation; }

    // Méthodes utilitaires
    public boolean isSuccess() {
        return statut == StatutPaiement.SUCCESS;
    }

    public boolean isFailed() {
        return statut == StatutPaiement.FAILED;
    }

    public boolean isPending() {
        return statut == StatutPaiement.PENDING;
    }

    public void marquerCommeSucces() {
        this.statut = StatutPaiement.SUCCESS;
        this.simulationReussie = true;
        this.dateTraitement = LocalDateTime.now();
        this.motifEchec = null;
    }

    public void marquerCommeEchec(String motif) {
        this.statut = StatutPaiement.FAILED;
        this.simulationReussie = false;
        this.dateTraitement = LocalDateTime.now();
        this.motifEchec = motif;
    }

    private String genererCodeTransaction() {
        String prefix = operateur != null ? operateur.getCode().toUpperCase() : "PAY";
        return prefix + System.currentTimeMillis();
    }

    public String getMessageStatut() {
        switch (statut) {
            case SUCCESS:
                return "Paiement traité avec succès";
            case FAILED:
                return "Échec du paiement: " + (motifEchec != null ? motifEchec : "Erreur inconnue");
            case PENDING:
                return "Paiement en cours de traitement";
            default:
                return "Statut inconnu";
        }
    }

    @Override
    public String toString() {
        return "PaiementSimule{" +
                "id=" + id +
                ", numeroPaiement='" + numeroPaiement + '\'' +
                ", operateur=" + operateur +
                ", montant=" + montant +
                ", statut=" + statut +
                ", codeTransaction='" + codeTransaction + '\'' +
                ", simulationMode=" + simulationMode +
                '}';
    }
}
