package com.example.pfee.mapper;

import com.example.pfee.model.User;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class UserMapper {


    public UserRepresentation mapUserRep(User user){
        UserRepresentation userRep = new UserRepresentation();
        userRep.setUsername(user.getUsername());
        userRep.setFirstName(user.getFirstname());
        userRep.setLastName(user.getLastname());
        userRep.setEmail(user.getEmail());
        userRep.setEnabled(true);
        userRep.setEmailVerified(false);
        List<CredentialRepresentation> creds = new ArrayList<>();
        CredentialRepresentation cred = new CredentialRepresentation();
        cred.setValue(user.getPassword());
        cred.setTemporary(true);
        creds.add(cred);
        userRep.setCredentials(creds);
        List<String> realmRoles = new ArrayList<>();
        realmRoles.add(user.getTypeUser().toString());
        userRep.setRealmRoles(realmRoles);
        userRep.setRequiredActions(Collections.singletonList("UPDATE_PASSWORD"));
        return userRep;
    }



    public UserRepresentation mapUserRepForUpdate(User user, UserRepresentation existingUserRep) {
        existingUserRep.setFirstName(user.getFirstname());
        existingUserRep.setLastName(user.getLastname());
        existingUserRep.setEmail(user.getEmail());

        return existingUserRep;
    }
}



