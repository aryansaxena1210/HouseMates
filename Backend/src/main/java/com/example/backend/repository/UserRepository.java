package com.example.backend.repository;

import com.example.backend.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndPasswordHash(String email, String passwordHash);

    Optional<User> findByEmail(String email);

    List<User> findAllByName(String Name);
}