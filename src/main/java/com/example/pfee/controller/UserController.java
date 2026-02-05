package com.example.pfee.controller;

import com.example.pfee.config.KeycloakSecurityUtil;
import com.example.pfee.mapper.UserMapper;
import com.example.pfee.model.Profile;
import com.example.pfee.model.User;
import com.example.pfee.services.UserService;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
public class UserController {
    @Autowired
    private UserService userService;
    private final UserMapper userMapper;
    private final KeycloakSecurityUtil keycloakUtil;


    @Value("${realm}")
    private String realm;

    @PostMapping
    @RequestMapping("/add-user")
    public void addUser(@RequestBody User user){
        UserRepresentation userRep = userMapper.mapUserRep(user);
        Keycloak keycloak = keycloakUtil.getKeycloakInstance();
        Response response = keycloak.realm(realm).users().create(userRep);
        if (response.getStatus() == 201) {
        userService.addUser(user);
        String userId = keycloak.realm(realm).users().search(user.getUsername()).get(0).getId();
        userService.assignRoles(userId, user.getTypeUser());
        }
    }


    @DeleteMapping("/deleteUser")
    public void deleteUser(@RequestParam Long id){
        try {
            userService.deleteUser(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping
    @RequestMapping("/getUserByUsername/{username}")
    public User getUserByUsername(@PathVariable("username") String username){
        try {
            return userService.getUserByUsername(username);
        } catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
    @GetMapping
    @RequestMapping("/getUserByRole/{type}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getUserByTypeUser(@PathVariable("type") Profile typeUser){
        try {
            return userService.getUserByTypeUser(typeUser);
        } catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }
    @GetMapping
    @RequestMapping("/getAllUsers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User>getAllUsers( ){
        return userService.getAllUsers();

    }
    @PutMapping
    @RequestMapping("/updateUser/{id}")
    public User updateUser(@PathVariable("id") Long userId, @RequestBody User updatedUser){
        return userService.updateUser(userId, updatedUser);
    }
    @GetMapping("/getUserByUserId/{userId}")
    public ResponseEntity<User> getUserByUserId(@PathVariable Long userId) {
        Optional<User> userOptional = userService.getUserByUserId(userId);
        return userOptional.map(user -> new ResponseEntity<>(user, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    @GetMapping("/countUsersByProfile/{type}")
    public Long countUsersByProfile(@PathVariable("type") Profile typeUser) {
        return userService.countUsersByProfile(typeUser);
    }

}
