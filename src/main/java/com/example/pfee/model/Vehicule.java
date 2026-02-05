package com.example.pfee.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name="t_vehicule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Vehicule implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long vehiculeId;
    private String type;
    private String marque;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "UserId")
    @JsonIgnoreProperties({"livraison", "propositionsLivreur", "vehicule"})
    private User user;
}

