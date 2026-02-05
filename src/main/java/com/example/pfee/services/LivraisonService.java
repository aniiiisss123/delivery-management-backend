package com.example.pfee.services;


import com.example.pfee.model.*;
import com.example.pfee.repo.EtatLivraisonHistoriqueRepository;
import com.example.pfee.repo.LivraisonRepository;
import com.example.pfee.repo.PropositionLivreurRepository;
import com.example.pfee.repo.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service

public class LivraisonService {

    private final LivraisonRepository livraisonRepository;
    private final UserRepository userRepository;
    private final PropositionLivreurService propositionLivreurService;

    private final EtatLivraisonHistoriqueService etatLivraisonHistoriqueService;

    private final PropositionLivreurRepository propositionLivreurRepository;
    private final EtatLivraisonHistoriqueRepository etatLivraisonHistoriqueRepository;



    public LivraisonService(LivraisonRepository livraisonRepository,
                            UserRepository userRepository,
                            PropositionLivreurService propositionLivreurService,
                            EtatLivraisonHistoriqueService etatLivraisonHistoriqueService,
                            PropositionLivreurRepository propositionLivreurRepository,
                            EtatLivraisonHistoriqueRepository etatLivraisonHistoriqueRepository) {
        this.livraisonRepository = livraisonRepository;
        this.userRepository = userRepository;
        this.propositionLivreurService = propositionLivreurService;
        this.etatLivraisonHistoriqueService = etatLivraisonHistoriqueService;
        this.propositionLivreurRepository = propositionLivreurRepository;
        this.etatLivraisonHistoriqueRepository = etatLivraisonHistoriqueRepository;
    }






    public Livraison addLivraison(Livraison livraison, String username) {
        List<User> users = userRepository.findByUsername(username);

        if (!users.isEmpty()) {
            User user = users.get(0);

            livraison.setUser(user);

            livraison.setStatut(EtatLivraison.EnAttente);

            Livraison savedLivraison = livraisonRepository.save(livraison);

            propositionLivreurService.addPropositions(savedLivraison);

            Long livraisonId = savedLivraison.getLivrasionId();

            etatLivraisonHistoriqueService.changeToEnAttente(livraisonId);

            return savedLivraison;
        } else {
            throw new IllegalArgumentException("No user found with the given username: " + username);
        }
    }

    public Livraison getLivraisonByNumero (String livraisonNum){
        return livraisonRepository.findByNumero(livraisonNum);
    }

    @Transactional
    public void deleteLivraison(Long livraisonId) {
        try {
            Livraison deletedLivraison = livraisonRepository.findById(livraisonId).orElse(null);
            if (deletedLivraison == null) {
                System.err.println("Livraison not found for ID: " + livraisonId);
                return;
            }
            List<PropositionLivreur> propositionLivreurs = deletedLivraison.getPropositionlivreur();
            if(!propositionLivreurs.isEmpty()){
                for (PropositionLivreur propositionLivreur: propositionLivreurs){
                    propositionLivreur.setUser(null);
                }
                propositionLivreurRepository.saveAll(propositionLivreurs);
            }

            deletedLivraison.setUser(null);
            deletedLivraison.setUserasLivreur(null);
            livraisonRepository.save(deletedLivraison);

            livraisonRepository.delete(deletedLivraison);
        } catch (DataIntegrityViolationException e) {
            System.err.println("Failed to delete Livraison. Error: " + e.getMessage());
        }
    }

    public List<Livraison> getAllLivraisons() {
        List<Livraison> allLivraisons=livraisonRepository.findAll();
        return allLivraisons;
    }

    public List<Livraison> getLivraisonByStatut (String statut){
        List<Livraison> livraisonByStatut = livraisonRepository.findByStatut(statut);
        return livraisonByStatut ;
    }

    public Livraison updateLivraison(Long livraisonId, Livraison updatedLivraison) {
        Optional<Livraison> existingLivraisonOptional = livraisonRepository.findById(livraisonId);

        if (existingLivraisonOptional.isPresent()) {
            Livraison existingLivraison = existingLivraisonOptional.get();

            existingLivraison.setNumero(updatedLivraison.getNumero());
            existingLivraison.setStatut(updatedLivraison.getStatut());
            existingLivraison.setGouvernorat(updatedLivraison.getGouvernorat());

            existingLivraison.setAdressedepart(updatedLivraison.getAdressedepart());
            existingLivraison.setAdressedestination(updatedLivraison.getAdressedestination());
            existingLivraison.setTrajet(updatedLivraison.getTrajet());
            existingLivraison.setDatelivraison(updatedLivraison.getDatelivraison());
            existingLivraison.setTypecolis(updatedLivraison.getTypecolis());
            existingLivraison.setPoidscolis(updatedLivraison.getPoidscolis());

            existingLivraison.setUser(updatedLivraison.getUser());
            existingLivraison.setUserasLivreur(updatedLivraison.getUserasLivreur());

            return livraisonRepository.save(existingLivraison);
        } else {
            return null;
        }
    }


    public List<Livraison> getLivraisonByUserUserId(Long userId) {
        List<Livraison> livraisons = livraisonRepository.findByUserUserId(userId);
        return livraisons;
    }

    public void acceptLivreur(Long livreurId, Long livraisonId) {
        Optional<Livraison> optionalLivraison = livraisonRepository.findById(livraisonId);
        if (optionalLivraison.isPresent()) {
            Livraison livraison = optionalLivraison.get();
            Optional<User> optionalLivreur = userRepository.findById(livreurId);
            optionalLivreur.ifPresent(livraison::setUserasLivreur);
            livraison.setStatut(EtatLivraison.EnCours);
            livraisonRepository.saveAndFlush(livraison);
            etatLivraisonHistoriqueService.changeToEnCours(livraisonId);
        }
    }

    public List<Livraison> getLivraisonByLivreurId(Long livreurId) {
        return livraisonRepository.findByUserasLivreurUserId(livreurId);


    }
    public void confirmerLivraison(Long livraisonId) {
        etatLivraisonHistoriqueService.changeToTerminee(livraisonId);
    }

    public void annulerLivraison(Long livraisonId) {
        etatLivraisonHistoriqueService.changeToAnnulee(livraisonId);
    }

    public long countByStatut(EtatLivraison statut) {
        return livraisonRepository.countByStatut(statut);
    }
    // Method to count deliveries by month
    public List<Map<String, Object>> countLivraisonsByMonth() {
        List<Object[]> result = livraisonRepository.countLivraisonsByMonth();
        List<Map<String, Object>> data = new ArrayList<>();

        for (Object[] row : result) {
            int monthNumber = (Integer) row[0];
            Long count = (Long) row[1];

            Map<String, Object> item = new HashMap<>();
            item.put("monthNumber", monthNumber);
            item.put("count", count);
            data.add(item);
        }

        return data;
    }

}