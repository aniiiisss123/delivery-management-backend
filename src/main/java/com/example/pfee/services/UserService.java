package com.example.pfee.services;

import com.example.pfee.config.KeycloakSecurityUtil;
import com.example.pfee.mapper.UserMapper;
import com.example.pfee.model.*;
import com.example.pfee.repo.UserRepository;
import com.example.pfee.repo.VehiculeRepository;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.example.pfee.repo.PropositionLivreurRepository; // Add this import
import com.example.pfee.repo.LivraisonRepository;


import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final LivraisonRepository livraisonRepository;
    private final PropositionLivreurRepository propositionLivreurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final UserMapper userMapper;
    private final KeycloakSecurityUtil keycloakUtil;


    @Value("${realm}")
    private String realm;


    public void addUser(User user) {
            userRepository.save(user);
    }

    public void assignRoles(String userId, Profile typeUser) {
        Keycloak keycloak = keycloakUtil.getKeycloakInstance();
        List<String> realmRoles = new ArrayList<>();
        realmRoles.add(typeUser.toString());
        List<RoleRepresentation> roleReps = realmRoles.stream()
                .map(roleName -> keycloak.realm(realm).roles().get(roleName).toRepresentation())
                .collect(Collectors.toList());
        keycloak.realm(realm).users().get(userId).roles().realmLevel().add(roleReps);
    }

    public User getUserByUsername(String username) {
        List<User> users = userRepository.findByUsername(username);

        return users.get(0);
    }

    @Transactional
    public void deleteUser(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            List<Livraison> livraisons = user.getLivraison();
            List<PropositionLivreur> propositionLivreurs = user.getPropositionsLivreur();

            if (livraisons != null && propositionLivreurs != null) {
                propositionLivreurRepository.deleteAll(propositionLivreurs);
                livraisonRepository.deleteAll(livraisons);
                user.setLivraison(null);
                user.setPropositionsLivreur(null);
            } else if (livraisons != null) {
                livraisonRepository.deleteAll(livraisons);
                user.setLivraison(null);
            }
            Keycloak keycloak = keycloakUtil.getKeycloakInstance();
            String userId = keycloak.realm(realm).users().search(user.getUsername()).get(0).getId();
            keycloak.realm(realm).users().delete(userId);
            userRepository.delete(user);
        }
    }

    public List<User> getUserByTypeUser(Profile typeUser) {
        List<User> usersByRole = userRepository.findByTypeUser(typeUser);
        return usersByRole;
    }

    public List<User> getAllUsers() {
        List<User> allUsers = userRepository.findAll();
        return allUsers;

    }

    public User updateUser(Long userId, User updatedUser) {
        User existingUser = userRepository.findById(userId).orElse(null);

        if (existingUser != null) {
            if (updatedUser.getFirstname() != null) {
                existingUser.setFirstname(updatedUser.getFirstname());
            }
            if (updatedUser.getLastname() != null) {
                existingUser.setLastname(updatedUser.getLastname());
            }
            if (updatedUser.getEmail() != null) {
                existingUser.setEmail(updatedUser.getEmail());
            }
            if (updatedUser.getPhone() != null) {
                existingUser.setPhone(updatedUser.getPhone());
            }
            if (updatedUser.getGouvernorat() != null) {
                existingUser.setGouvernorat(updatedUser.getGouvernorat());
            }
            if (updatedUser.getAdresse() != null) {
                existingUser.setAdresse(updatedUser.getAdresse());
            }
            if (updatedUser.getDatebirth() != null) {
                existingUser.setDatebirth(updatedUser.getDatebirth());
            }
            if (updatedUser.getPricePerKm() != 0) {
                existingUser.setPricePerKm(updatedUser.getPricePerKm());
            }
            if (updatedUser.getType()  != null) {
                existingUser.setType(updatedUser.getType());
            }
            if (updatedUser.getMarque() != null) {
                existingUser.setMarque(updatedUser.getMarque());
            }

            Keycloak keycloak = keycloakUtil.getKeycloakInstance();
            String keycloakUserId = keycloak.realm(realm).users().search(existingUser.getUsername()).get(0).getId();
            UserRepresentation userRep = keycloak.realm(realm).users().get(keycloakUserId).toRepresentation();
            userRep = userMapper.mapUserRepForUpdate(updatedUser, userRep);
            keycloak.realm(realm).users().get(keycloakUserId).update(userRep);

            User savedUser = userRepository.save(existingUser);

            return savedUser;
        } else {
            return null;
        }
    }
    public Optional<User> getUserByUserId(Long userId) {
        return userRepository.findById(userId);
    }
    public Long countUsersByProfile(Profile typeUser) {
        return userRepository.countByTypeUser(typeUser);
    }
}
