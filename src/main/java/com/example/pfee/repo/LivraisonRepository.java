package com.example.pfee.repo;

import com.example.pfee.model.EtatLivraison;
import com.example.pfee.model.Livraison;
import com.example.pfee.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivraisonRepository extends JpaRepository<Livraison, Long> {


    Livraison findByNumero(String numero);

    List<Livraison> findByStatut(String statut);
    List<Livraison> findByUserUserId(Long userId);
    List<Livraison> findByUserasLivreur(User user);
    List<Livraison> findByUserasLivreurUserId(Long livreurId);
    long countByStatut(EtatLivraison statut);

    @Query("SELECT MONTH(l.datelivraison) AS month, COUNT(l) AS count FROM Livraison l GROUP BY MONTH(l.datelivraison) ORDER BY MONTH(l.datelivraison)")
    List<Object[]> countLivraisonsByMonth();
}
