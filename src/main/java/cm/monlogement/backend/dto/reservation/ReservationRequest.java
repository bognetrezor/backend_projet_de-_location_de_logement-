package cm.monlogement.backend.dto.reservation;

import cm.monlogement.backend.entity.ModePaiement;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * DTO pour la création d'une réservation/achat
 */
public class ReservationRequest {
    
    @NotBlank(message = "Le nom complet est requis")
    private String nomComplet;

    @NotBlank(message = "Le numéro de paiement est requis")
    private String numeroPaiement;

    @NotBlank(message = "Le téléphone est requis")
    private String telephone;

    @NotNull(message = "La date de réservation est requise")
    private LocalDateTime dateReservation;

    private LocalDateTime dateReservationSouhaitee;

    private LocalDateTime dateDebutLocation;

    private LocalDateTime dateFinLocation;

    @NotNull(message = "La durée en mois est requise")
    @Min(value = 1, message = "La durée minimum est de 1 mois")
    private Integer dureeEnMois;

    @NotNull(message = "Le mode de paiement est requis")
    private ModePaiement modePaiement;

    private String messageProprietaire;

    @NotNull(message = "L'acceptation de réservation est requise")
    private Boolean accepteReservation;

    @NotNull(message = "L'ID du logement est requis")
    private Long logementId;

    public ReservationRequest() {}

    // Getters et Setters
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

    public String getMessageProprietaire() { return messageProprietaire; }
    public void setMessageProprietaire(String messageProprietaire) { 
        this.messageProprietaire = messageProprietaire; 
    }

    public Boolean getAccepteReservation() { return accepteReservation; }
    public void setAccepteReservation(Boolean accepteReservation) { 
        this.accepteReservation = accepteReservation; 
    }

    public Long getLogementId() { return logementId; }
    public void setLogementId(Long logementId) { this.logementId = logementId; }

    @Override
    public String toString() {
        return "ReservationRequest{" +
                "nomComplet='" + nomComplet + '\'' +
                ", dureeEnMois=" + dureeEnMois +
                ", modePaiement=" + modePaiement +
                ", logementId=" + logementId +
                '}';
    }
}
