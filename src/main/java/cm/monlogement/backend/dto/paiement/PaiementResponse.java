package cm.monlogement.backend.dto.paiement;

import cm.monlogement.backend.entity.ModePaiement;
import cm.monlogement.backend.entity.StatutPaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour la réponse d'un paiement simulé
 */
public class PaiementResponse {
    
    private Long id;
    private String numeroPaiement;
    private ModePaiement operateur;
    private BigDecimal montant;
    private StatutPaiement statut;
    private String codeTransaction;
    private String referenceExterne;
    private Boolean simulationReussie;
    private String motifEchec;
    private Integer delaiSimulation;
    private Boolean simulationMode;
    private LocalDateTime dateCreation;
    private LocalDateTime dateTraitement;
    private String messageStatut;
    
    // Informations de la réservation associée
    private Long reservationId;
    private String codeReservation;

    public PaiementResponse() {}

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

    public LocalDateTime getDateTraitement() { return dateTraitement; }
    public void setDateTraitement(LocalDateTime dateTraitement) { this.dateTraitement = dateTraitement; }

    public String getMessageStatut() { return messageStatut; }
    public void setMessageStatut(String messageStatut) { this.messageStatut = messageStatut; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public String getCodeReservation() { return codeReservation; }
    public void setCodeReservation(String codeReservation) { this.codeReservation = codeReservation; }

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

    @Override
    public String toString() {
        return "PaiementResponse{" +
                "id=" + id +
                ", numeroPaiement='" + numeroPaiement + '\'' +
                ", operateur=" + operateur +
                ", montant=" + montant +
                ", statut=" + statut +
                ", codeTransaction='" + codeTransaction + '\'' +
                ", simulationMode=" + simulationMode +
                ", reservationId=" + reservationId +
                '}';
    }
}
