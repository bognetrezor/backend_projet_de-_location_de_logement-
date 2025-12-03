package cm.monlogement.backend.dto.paiement;

import cm.monlogement.backend.entity.ModePaiement;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO pour simuler un paiement
 */
public class PaiementRequest {
    
    @NotBlank(message = "Le numéro de paiement est requis")
    private String numeroPaiement;

    @NotNull(message = "L'opérateur est requis")
    private ModePaiement operateur;

    @NotNull(message = "Le montant est requis")
    @DecimalMin(value = "100", message = "Le montant minimum est de 100 FCFA")
    private BigDecimal montant;

    @NotNull(message = "L'ID de la réservation est requis")
    private Long reservationId;

    public PaiementRequest() {}

    public PaiementRequest(String numeroPaiement, ModePaiement operateur, 
                          BigDecimal montant, Long reservationId) {
        this.numeroPaiement = numeroPaiement;
        this.operateur = operateur;
        this.montant = montant;
        this.reservationId = reservationId;
    }

    // Getters et Setters
    public String getNumeroPaiement() { return numeroPaiement; }
    public void setNumeroPaiement(String numeroPaiement) { this.numeroPaiement = numeroPaiement; }

    public ModePaiement getOperateur() { return operateur; }
    public void setOperateur(ModePaiement operateur) { this.operateur = operateur; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    @Override
    public String toString() {
        return "PaiementRequest{" +
                "numeroPaiement='" + numeroPaiement + '\'' +
                ", operateur=" + operateur +
                ", montant=" + montant +
                ", reservationId=" + reservationId +
                '}';
    }
}
