package com.example.pfee.repo;

import com.example.pfee.model.Livraison;
import com.example.pfee.model.PropositionLivreur;
import com.example.pfee.model.User;
import com.example.pfee.model.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropositionLivreurRepository extends JpaRepository<PropositionLivreur, Long> {
    List<PropositionLivreur> findByLivraisonLivrasionId(Long livrasionId);
    List<PropositionLivreur> findByUser(User user);




}
