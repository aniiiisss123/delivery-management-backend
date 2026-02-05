package com.example.pfee.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import lombok.*;

import java.util.Date;

@Data
@Entity
@Table(name = "t_etatlivraisonhistorique")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EtatLivraisonHistorique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date dateEnAttente;
    private Date dateEnCours;
    private Date dateTerminee;
    private Date dateAnnulee;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "livraisonId")
    @JsonIgnoreProperties({"livraison", "propositionsLivreur"})
    private Livraison livraison;
}
