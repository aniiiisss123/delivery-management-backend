package com.example.pfee.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Entity
@Table(name="t_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class User implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long userId;
    private String username;
    private String firstname;
    private String lastname;
    @Transient
    private String password;
    private String email;
    private Integer phone;
    private String gouvernorat;

    private String adresse;
    private Date datebirth;
    @Enumerated(EnumType.STRING)
    private Profile typeUser;
    private float pricePerKm;
    private Long cin;
    private String type;
    private String marque;



    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    @JsonIgnoreProperties({"user", "userasLivreur", "propositionlivreur"})
    private List<Livraison> livraison;

    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    @JsonIgnoreProperties({"user", "livraison"})
    private List<PropositionLivreur> propositionsLivreur;



}
