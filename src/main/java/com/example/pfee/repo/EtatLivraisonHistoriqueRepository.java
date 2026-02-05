package com.example.pfee.repo;

import com.example.pfee.model.EtatLivraisonHistorique;
import com.example.pfee.model.Livraison;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface EtatLivraisonHistoriqueRepository extends JpaRepository<EtatLivraisonHistorique, Long> {
    List<EtatLivraisonHistorique> findByLivraison(Livraison livraison);

    @Transactional
    @Modifying
    @Query("DELETE FROM EtatLivraisonHistorique e WHERE e.livraison.livrasionId = :livraisonId")
    void deleteByLivraisonId(Long livraisonId);
}

