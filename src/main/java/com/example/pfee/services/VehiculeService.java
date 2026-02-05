package com.example.pfee.services;

import com.example.pfee.model.User;
import com.example.pfee.model.Vehicule;
import com.example.pfee.repo.UserRepository;
import com.example.pfee.repo.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehiculeService {
    @Autowired
    private VehiculeRepository vehiculeRepository;
    @Autowired
    private UserRepository userRepository;

    public Vehicule addVehicule(Vehicule vehicule) {
        return vehiculeRepository.save(vehicule);
    }


    public List<Vehicule> getVehiculeByType(String  type) {
        List<Vehicule> VehiculesByType= vehiculeRepository.findByType( type);
        return VehiculesByType;
    }

    public List<Vehicule> getAllVehicules() {
        List<Vehicule> allVehicules = vehiculeRepository.findAll();
        return allVehicules;
    }
    public Vehicule updateVehicule(Long vehiculeId, Vehicule updatedVehicule) {
        Vehicule existingVehicule = vehiculeRepository.findById(vehiculeId).orElse(null);

        if (existingVehicule != null) {
            existingVehicule.setType(updatedVehicule.getType());
            existingVehicule.setMarque(updatedVehicule.getMarque());
           ;

            return vehiculeRepository.save(existingVehicule);
        }

        return existingVehicule;
    }

    public void assignVehicule(Long vehiculeId, String username) {
        List<User> users = userRepository.findByUsername(username);
        User user = users.get(0);
        Optional<Vehicule> optionalVehicule = vehiculeRepository.findById(vehiculeId);
        if(optionalVehicule.isPresent() && user != null ){
            Vehicule vehicule = optionalVehicule.get();
            vehicule.setUser(user);
            vehiculeRepository.save(vehicule);
        }
    }
}