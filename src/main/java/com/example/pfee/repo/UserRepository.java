package com.example.pfee.repo;

import com.example.pfee.model.Profile;
import com.example.pfee.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByUsername(String username);

    List<User> findByTypeUser(Profile typeUser);
    Long countByTypeUser(Profile typeUser);



}
