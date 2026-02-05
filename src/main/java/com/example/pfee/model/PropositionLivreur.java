package com.example.pfee.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name="t_propositionLivreur")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PropositionLivreur implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long propoistionId;
    private Integer prix;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "LivrasionId")
    @JsonIgnoreProperties({"user", "userasLivreur", "propositionlivreur"})
    private Livraison livraison;
    @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"livraison", "propositionsLivreur"})
    private User user;




}
