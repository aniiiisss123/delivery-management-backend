package com.example.pfee.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
@Data
@Entity
@Table(name="t_livraison")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Livraison implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long livrasionId;
    private String numero;
    @Enumerated(EnumType.STRING)
    private EtatLivraison statut;
    private String gouvernorat;

    private String adressedepart;
    private String adressedestination;
    private Integer trajet;
    private Date datelivraison;
    private String typecolis;
    private String poidscolis;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "UserId")
    @JsonIgnoreProperties({"user", "propositionsLivreur"})
    private User user;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "LivreurId")
    @JsonIgnoreProperties({"livraison", "propositionsLivreur"})
    private User userasLivreur;

    @OneToMany(mappedBy = "livraison", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JsonIgnoreProperties({"livraison"})
    private List<PropositionLivreur> propositionlivreur;


    @OneToOne(mappedBy = "livraison", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JsonIgnoreProperties("livraison")
    private EtatLivraisonHistorique etatLivraisonHistorique;

    @PrePersist
    public void prePersist() {
        if (this.numero == null) {
            this.numero = "N°" + (this.livrasionId == null ? "0" : this.livrasionId.toString());
        }
    }
}


