package com.example.pfee.services;

import com.example.pfee.model.EtatLivraison;
import com.example.pfee.model.EtatLivraisonHistorique;
import com.example.pfee.model.Livraison;
import com.example.pfee.repo.LivraisonRepository;
import com.example.pfee.repo.EtatLivraisonHistoriqueRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class EtatLivraisonHistoriqueService {

    @Autowired
    private LivraisonRepository livraisonRepository;

    @Autowired
    private EtatLivraisonHistoriqueRepository etatLivraisonHistoriqueRepository;

    @Transactional
    public boolean changeToEnAttente(Long livraisonId) {
        Optional<Livraison> optionalLivraison = livraisonRepository.findById(livraisonId);
        if (optionalLivraison.isPresent()) {
            Livraison livraison = optionalLivraison.get();
            if (livraison.getStatut() != EtatLivraison.EnAttente) {
                livraison.setStatut(EtatLivraison.EnAttente);
                livraisonRepository.saveAndFlush(livraison);
                EtatLivraisonHistorique etatLivraisonHistorique = new EtatLivraisonHistorique();
                etatLivraisonHistorique.setDateEnAttente(new Date());
                etatLivraisonHistorique.setLivraison(livraison);
                etatLivraisonHistoriqueRepository.save(etatLivraisonHistorique);
            }
            return true;
        }
        return false;
    }

    public boolean changeToEnCours(Long livraisonId) {
        Optional<Livraison> optionalLivraison = livraisonRepository.findById(livraisonId);
        if (optionalLivraison.isPresent()) {
            Livraison livraison = optionalLivraison.get();
            if (livraison.getStatut() != EtatLivraison.EnCours) {
                livraison.setStatut(EtatLivraison.EnCours);
                livraisonRepository.saveAndFlush(livraison);
                EtatLivraisonHistorique etatLivraisonHistorique = new EtatLivraisonHistorique();
                etatLivraisonHistorique.setDateEnCours(new Date());
                etatLivraisonHistorique.setLivraison(livraison);
                etatLivraisonHistoriqueRepository.save(etatLivraisonHistorique);
            }
            return true;
        }
        return false;
    }

    public boolean changeToTerminee(Long livraisonId) {
        Optional<Livraison> optionalLivraison = livraisonRepository.findById(livraisonId);
        if (optionalLivraison.isPresent()) {
            Livraison livraison = optionalLivraison.get();
            if (livraison.getStatut() != EtatLivraison.Terminee) {
                livraison.setStatut(EtatLivraison.Terminee);
                livraisonRepository.saveAndFlush(livraison);
                EtatLivraisonHistorique etatLivraisonHistorique = new EtatLivraisonHistorique();
                etatLivraisonHistorique.setDateTerminee(new Date());
                etatLivraisonHistorique.setLivraison(livraison);
                etatLivraisonHistoriqueRepository.save(etatLivraisonHistorique);
            }
            return true;
        }
        return false;
    }

    public boolean changeToAnnulee(Long livraisonId) {
        Optional<Livraison> optionalLivraison = livraisonRepository.findById(livraisonId);
        if (optionalLivraison.isPresent()) {
            Livraison livraison = optionalLivraison.get();
            if (livraison.getStatut() != EtatLivraison.Annulee) {
                livraison.setStatut(EtatLivraison.Annulee);
                livraison.setUserasLivreur(null);
                livraisonRepository.saveAndFlush(livraison);
                EtatLivraisonHistorique etatLivraisonHistorique = livraison.getEtatLivraisonHistorique();
                if (etatLivraisonHistorique == null) {
                    etatLivraisonHistorique = new EtatLivraisonHistorique();
                    etatLivraisonHistorique.setLivraison(livraison);
                }
                etatLivraisonHistorique.setDateAnnulee(new Date());
                etatLivraisonHistoriqueRepository.save(etatLivraisonHistorique);
            }
            return true;
        }
        return false;
    }


    public List<EtatLivraisonHistorique> getAllEtatLivraisonHistoriquesByLivraisonId(Long livraisonId) {
        Optional<Livraison> optionalLivraison = livraisonRepository.findById(livraisonId);
        if (optionalLivraison.isPresent()) {
            Livraison livraison = optionalLivraison.get();
            List<EtatLivraisonHistorique> historiqueList = new ArrayList<>();
            historiqueList.add(livraison.getEtatLivraisonHistorique());
            return historiqueList;
        } else {
            throw new RuntimeException("Livraison not found with id: " + livraisonId);
        }
    }


}
