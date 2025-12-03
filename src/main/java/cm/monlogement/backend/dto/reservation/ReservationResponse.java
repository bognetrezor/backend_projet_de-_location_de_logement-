package cm.monlogement.backend.dto.reservation;

import cm.monlogement.backend.entity.ModePaiement;
import cm.monlogement.backend.entity.StatutReservation;
import cm.monlogement.backend.entity.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour la réponse d'une réservation
 */
public class ReservationResponse {
    
    private Long id;
    private String codeReservation;
    private String nomComplet;
    private String numeroPaiement;
    private String telephone;
    private LocalDateTime dateReservation;
    private LocalDateTime dateReservationSouhaitee;
    private LocalDateTime dateDebutLocation;
    private LocalDateTime dateFinLocation;
    private Integer dureeEnMois;
    private ModePaiement modePaiement;
    private BigDecimal montantTotal;
    private String messageProprietaire;
    private Boolean accepteReservation;
    private StatutReservation statut;
    private Boolean valideeParProprietaire;
    private LocalDateTime dateValidationProprietaire;
    private String commentaireProprietaire;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    
    // Informations acheteur
    private Long acheteurId;
    private String acheteurNom;
    private String acheteurPrenom;
    private String acheteurEmail;
    
    // Informations logement
    private Long logementId;
    private String logementTitre;
    private String logementQuartier;
    private String logementVille;
    private BigDecimal logementPrix;
    private String logementImagePrincipale;
    
    // Informations propriétaire
    private Long proprietaireId;
    private String proprietaireNom;
    private String proprietairePrenom;
    private String proprietaireTelephone;
    
    // Informations paiement
    private Long paiementId;
    private StatutPaiement statutPaiement;
    private String codeTransaction;
    private String messageStatutPaiement;

    public ReservationResponse() {}

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodeReservation() { return codeReservation; }
    public void setCodeReservation(String codeReservation) { this.codeReservation = codeReservation; }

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
    public void setDureeEnMois(Integer dureeEnMois) { this.dureeEnMois = dureeEnMois; }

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

    // Acheteur
    public Long getAcheteurId() { return acheteurId; }
    public void setAcheteurId(Long acheteurId) { this.acheteurId = acheteurId; }

    public String getAcheteurNom() { return acheteurNom; }
    public void setAcheteurNom(String acheteurNom) { this.acheteurNom = acheteurNom; }

    public String getAcheteurPrenom() { return acheteurPrenom; }
    public void setAcheteurPrenom(String acheteurPrenom) { this.acheteurPrenom = acheteurPrenom; }

    public String getAcheteurEmail() { return acheteurEmail; }
    public void setAcheteurEmail(String acheteurEmail) { this.acheteurEmail = acheteurEmail; }

    // Logement
    public Long getLogementId() { return logementId; }
    public void setLogementId(Long logementId) { this.logementId = logementId; }

    public String getLogementTitre() { return logementTitre; }
    public void setLogementTitre(String logementTitre) { this.logementTitre = logementTitre; }

    public String getLogementQuartier() { return logementQuartier; }
    public void setLogementQuartier(String logementQuartier) { this.logementQuartier = logementQuartier; }

    public String getLogementVille() { return logementVille; }
    public void setLogementVille(String logementVille) { this.logementVille = logementVille; }

    public BigDecimal getLogementPrix() { return logementPrix; }
    public void setLogementPrix(BigDecimal logementPrix) { this.logementPrix = logementPrix; }

    public String getLogementImagePrincipale() { return logementImagePrincipale; }
    public void setLogementImagePrincipale(String logementImagePrincipale) { 
        this.logementImagePrincipale = logementImagePrincipale; 
    }

    // Propriétaire
    public Long getProprietaireId() { return proprietaireId; }
    public void setProprietaireId(Long proprietaireId) { this.proprietaireId = proprietaireId; }

    public String getProprietaireNom() { return proprietaireNom; }
    public void setProprietaireNom(String proprietaireNom) { this.proprietaireNom = proprietaireNom; }

    public String getProprietairePrenom() { return proprietairePrenom; }
    public void setProprietairePrenom(String proprietairePrenom) { 
        this.proprietairePrenom = proprietairePrenom; 
    }

    public String getProprietaireTelephone() { return proprietaireTelephone; }
    public void setProprietaireTelephone(String proprietaireTelephone) { 
        this.proprietaireTelephone = proprietaireTelephone; 
    }

    // Paiement
    public Long getPaiementId() { return paiementId; }
    public void setPaiementId(Long paiementId) { this.paiementId = paiementId; }

    public StatutPaiement getStatutPaiement() { return statutPaiement; }
    public void setStatutPaiement(StatutPaiement statutPaiement) { this.statutPaiement = statutPaiement; }

    public String getCodeTransaction() { return codeTransaction; }
    public void setCodeTransaction(String codeTransaction) { this.codeTransaction = codeTransaction; }

    public String getMessageStatutPaiement() { return messageStatutPaiement; }
    public void setMessageStatutPaiement(String messageStatutPaiement) { 
        this.messageStatutPaiement = messageStatutPaiement; 
    }

    // Méthodes utilitaires
    public String getAcheteurNomComplet() {
        return acheteurPrenom + " " + acheteurNom;
    }

    public String getProprietaireNomComplet() {
        return proprietairePrenom + " " + proprietaireNom;
    }

    public String getLogementLocalisation() {
        return logementQuartier + ", " + logementVille;
    }

    public boolean isEnAttente() {
        return statut == StatutReservation.EN_ATTENTE;
    }

    public boolean isConfirmee() {
        return statut == StatutReservation.CONFIRME;
    }

    @Override
    public String toString() {
        return "ReservationResponse{" +
                "id=" + id +
                ", codeReservation='" + codeReservation + '\'' +
                ", nomComplet='" + nomComplet + '\'' +
                ", dureeEnMois=" + dureeEnMois +
                ", montantTotal=" + montantTotal +
                ", statut=" + statut +
                ", logementTitre='" + logementTitre + '\'' +
                '}';
    }
}
