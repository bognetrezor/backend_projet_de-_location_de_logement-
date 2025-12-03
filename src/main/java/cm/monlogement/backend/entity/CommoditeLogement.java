package cm.monlogement.backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entité représentant une commodité d'un logement
 */
@Entity
@Table(name = "commodites_logement")
public class CommoditeLogement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de la commodité est requis")
    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "La catégorie est requise")
    @Column(nullable = false)
    private CategorieCommodite categorie;

    @Column(name = "icone_css", length = 50)
    private String iconeCss;

    // Relation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logement_id", nullable = false)
    private Logement logement;

    // Constructeurs
    public CommoditeLogement() {}

    public CommoditeLogement(String nom, CategorieCommodite categorie, Logement logement) {
        this.nom = nom;
        this.categorie = categorie;
        this.logement = logement;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public CategorieCommodite getCategorie() { return categorie; }
    public void setCategorie(CategorieCommodite categorie) { this.categorie = categorie; }

    public String getIconeCss() { return iconeCss; }
    public void setIconeCss(String iconeCss) { this.iconeCss = iconeCss; }

    public Logement getLogement() { return logement; }
    public void setLogement(Logement logement) { this.logement = logement; }

    @Override
    public String toString() {
        return "CommoditeLogement{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", categorie=" + categorie +
                '}';
    }
}
