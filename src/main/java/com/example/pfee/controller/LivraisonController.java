package com.example.pfee.controller;

import com.example.pfee.model.EtatLivraison;
import com.example.pfee.model.EtatLivraisonHistorique;
import com.example.pfee.model.Livraison;

import com.example.pfee.model.PropositionLivreur;
import com.example.pfee.repo.PropositionLivreurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.pfee.repo.EtatLivraisonHistoriqueRepository;
import com.example.pfee.repo.LivraisonRepository;
import com.example.pfee.services.EtatLivraisonHistoriqueService;
import com.example.pfee.services.LivraisonService;
import com.example.pfee.services.PropositionLivreurService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class LivraisonController {
    @Autowired
    private LivraisonService livraisonService;
    @Autowired
    private final PropositionLivreurService propositionLivreurService;
    private final EtatLivraisonHistoriqueRepository etatLivraisonHistoriqueRepository;
    private final LivraisonRepository livraisonRepository;
    private final EtatLivraisonHistoriqueService etatLivraisonHistoriqueService;
    private final PropositionLivreurRepository propositionLivreurRepository;




    @PostMapping
    @RequestMapping("/addLivraison")
    public ResponseEntity<String> addLivraison(@RequestBody Livraison livraison,
                                               @RequestParam String username) {
        Livraison savedLivraison = livraisonService.addLivraison(livraison, username);
        Long livraisonId = savedLivraison.getLivrasionId();

        String responseMessage = "{\"message\": \"Livraison added Successfully\", \"livraisonId\": " + livraisonId + "}";

        return ResponseEntity.status(HttpStatus.OK).body(responseMessage);
    }
    @GetMapping
    @RequestMapping("/getLivraisonByNumero/{livrasionId}")
    public Livraison getLivraisonByNumero(@PathVariable("livrasionId") String numero) {
        try {
            return livraisonService.getLivraisonByNumero(numero);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    @DeleteMapping
    @RequestMapping("/deleteLivraison/{livraisonId}")
    public ResponseEntity<Void> deleteLivraison(@PathVariable("livraisonId") Long livraisonId){
        try {
            livraisonService.deleteLivraison(livraisonId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    @RequestMapping("/getAllLivraisons")
    public List<Livraison> getAllLivraisons( ){
        return livraisonService.getAllLivraisons();

    }
    @GetMapping
    @RequestMapping("/getLivraisonByStatut/{statut}")
    public List<Livraison> getLivraisonByStatut(@PathVariable("statut") String statut){
        try {
            return livraisonService.getLivraisonByStatut(statut);
        } catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    @GetMapping("/getLivraisonByUserUserId/{id}")
    public List<Livraison> getLivraisonByUserUserId(@PathVariable("id") Long userId) {
        try {
            return livraisonService.getLivraisonByUserUserId(userId);
        } catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    @PutMapping
    @RequestMapping("/updateLivraison/{livraisonId}")
    public Livraison updateLivraison(@PathVariable("livraisonId") Long livraisonId, @RequestBody  Livraison updatedLivraison){
        return livraisonService.updateLivraison(livraisonId, updatedLivraison);
    }

    @PutMapping
    @RequestMapping("/acceptProposition")
    public void acceptProposition(@RequestParam Long livrasionId,
                                  @RequestParam Long propoistionId){
        propositionLivreurService.acceptProposition(livrasionId, propoistionId);
    }
    @GetMapping
    @RequestMapping("/getPropositionsByLivraisonId/{livraisonId}")
    public List<PropositionLivreur> getPropositionsByLivraisonId(@PathVariable Long livraisonId) {
        return propositionLivreurService.getPropositionsByLivraisonId(livraisonId);
    }
    @PostMapping("/acceptLivreur/{livreurId}/{livraisonId}")
    public ResponseEntity<Object> acceptLivreur(@PathVariable Long livreurId, @PathVariable Long livraisonId) {
        livraisonService.acceptLivreur(livreurId, livraisonId);
        // Construct a JSON response object
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Livraison updated successfully.");
        // Return the JSON response along with a status code
        return new ResponseEntity<>(response, HttpStatus.OK);
    }



    @GetMapping("/etatlivraisonhistoriques/{livraisonId}")
    public ResponseEntity<List<EtatLivraisonHistorique>> getAllEtatLivraisonHistoriques(@PathVariable Long livraisonId) {
        List<EtatLivraisonHistorique> etatLivraisonHistoriques = etatLivraisonHistoriqueService.getAllEtatLivraisonHistoriquesByLivraisonId(livraisonId);
        return new ResponseEntity<>(etatLivraisonHistoriques, HttpStatus.OK);
    }



    @GetMapping("/getlivraisonbylivreurId/{livreurId}")
    public ResponseEntity<List<Livraison>> findByUserasLivreurUserId(@PathVariable Long livreurId) {
        List<Livraison> livraisons = livraisonService.getLivraisonByLivreurId(livreurId);
        return ResponseEntity.ok().body(livraisons);
    }
    @PostMapping("/confirmer/{livraisonId}")
    public void confirmerLivraison(@PathVariable Long livraisonId) {
        livraisonService.confirmerLivraison(livraisonId);
    }

    // Endpoint pour annuler une livraison
    @PostMapping("/annuler/{livraisonId}")
    public void annulerLivraison(@PathVariable Long livraisonId) {
        livraisonService.annulerLivraison(livraisonId);
    }

    @PostMapping("/addPropositions/{livraisonId}")
    public ResponseEntity<String> addPropositions(@PathVariable String numero) {
        try {
            Livraison livraison = livraisonService.getLivraisonByNumero(numero);
            propositionLivreurService.addPropositions(livraison);
            return ResponseEntity.status(HttpStatus.OK).body("Propositions added Successfully for livraisonId: " + numero);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to add propositions. Error: " + e.getMessage());
        }
    }
    @DeleteMapping("/deletePropositionsByLivraison/{livraisonId}")
    public String deletePropositionsByLivraison(@PathVariable Long livraisonId) {
        try {
            List<PropositionLivreur> propositions = propositionLivreurRepository.findByLivraisonLivrasionId(livraisonId);
            propositionLivreurRepository.deleteAll(propositions);
            return "Propositions associated with Livraison ID " + livraisonId + " deleted successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to delete propositions associated with Livraison ID " + livraisonId + ". Error: " + e.getMessage();
        }
    }
    @GetMapping("/countLivraisonsByStatus")
    public ResponseEntity<Map<String, Long>> countLivraisonsByStatus() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("Terminee", livraisonService.countByStatut(EtatLivraison.Terminee));
        counts.put("EnCours", livraisonService.countByStatut(EtatLivraison.EnCours));
        counts.put("EnAttente", livraisonService.countByStatut(EtatLivraison.EnAttente));
        counts.put("Annulee", livraisonService.countByStatut(EtatLivraison.Annulee));
        return ResponseEntity.ok(counts);
    }

    @GetMapping("/countLivraisonsByMonth")
    public List<Object[]> countLivraisonsByMonth() {
        return livraisonRepository.countLivraisonsByMonth();
    }
}