package com.example.pfee.services;

import com.example.pfee.model.Livraison;
import com.example.pfee.model.PropositionLivreur;
import com.example.pfee.model.User;
import com.example.pfee.repo.LivraisonRepository;
import com.example.pfee.repo.PropositionLivreurRepository;
import com.example.pfee.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PropositionLivreurService {

    private final LivraisonRepository livraisonRepository;
    private final PropositionLivreurRepository propositionLivreurRepository;
    private final EtatLivraisonHistoriqueService etatLivraisonHistoriqueService;

    private final UserRepository userRepository;

    public List<PropositionLivreur> getPropositionsByLivraisonId(Long livraisonId) {
        return propositionLivreurRepository.findByLivraisonLivrasionId(livraisonId);
    }

    public void addPropositions(Livraison livraison) {
        List<User> users = userRepository.findAll();
        List<PropositionLivreur> propositionLivreurs = new ArrayList<>();
        for (User user : users) {
            Float pricePerKm = user.getPricePerKm();
            if (pricePerKm != 0.0) {
                Integer prix = (int) (pricePerKm * livraison.getTrajet());
                PropositionLivreur propositionLivreur = new PropositionLivreur();
                propositionLivreur.setPrix(prix);
                propositionLivreur.setLivraison(livraison);
                propositionLivreur.setUser(user);
                propositionLivreurs.add(propositionLivreur);
            }
        }
        propositionLivreurRepository.saveAll(propositionLivreurs);
    }

    public void acceptProposition(Long livraisonId, Long propositionId) {
        Optional<Livraison> livraisonOptional = livraisonRepository.findById(livraisonId);
        if (livraisonOptional.isPresent()) {
            Livraison livraison = livraisonOptional.get();
            User livreur = new User();
            for (PropositionLivreur propositionLivreur : livraison.getPropositionlivreur()) {
                if (Objects.equals(propositionLivreur.getPropoistionId(), propositionId)) {
                    livreur = propositionLivreur.getUser();
                    break;
                }
            }
            if (livreur != null) {
                livraison.setUserasLivreur(livreur);
                try {
                    etatLivraisonHistoriqueService.changeToEnAttente(livraisonId);
                } catch (DataIntegrityViolationException e) {

                    System.err.println("Error: Unique constraint violation when changing status to 'En Attente'.");
                }
                livraisonRepository.save(livraison);
            }
        }
    }

}