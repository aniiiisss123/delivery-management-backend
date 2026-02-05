package com.example.pfee.controller;

import com.example.pfee.model.Profile;
import com.example.pfee.model.User;
import com.example.pfee.model.Vehicule;
import com.example.pfee.repo.VehiculeRepository;
import com.example.pfee.services.UserService;
import com.example.pfee.services.VehiculeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin("http://localhost:4200")
public class VehiculeController {
    @Autowired
    private VehiculeService vehiculeService;

    @PostMapping
    @RequestMapping("/addVehicule")
    public Long addVehicule(@RequestBody Vehicule vehicule) {
        Vehicule savedVehicule = vehiculeService.addVehicule(vehicule);
        return savedVehicule.getVehiculeId();
    }

    @GetMapping
    @RequestMapping("/getVehiculeByType/{type}")
    public List<Vehicule> getVehiculeByType(@PathVariable("type") String type) {
        try {
            return vehiculeService.getVehiculeByType(type);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    @GetMapping
    @RequestMapping("/getAllVehicules")
    public List<Vehicule>getAllVehicules( ){
        return vehiculeService.getAllVehicules();

    }
    @PutMapping
    @RequestMapping("/updateVehicule/{vehiculeId}")
    public Vehicule updateVehicule(@PathVariable("vehiculeId") Long vehiculeId, @RequestBody Vehicule updatedVehicule){
        return vehiculeService.updateVehicule(vehiculeId, updatedVehicule);
    }

    @PutMapping
    @RequestMapping("/assignVehicule")
    public void assignVehicule(@RequestParam Long vehiculeId,
                               @RequestParam String username){
        vehiculeService.assignVehicule(vehiculeId, username);
    }



}
