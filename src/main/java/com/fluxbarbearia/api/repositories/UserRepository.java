package com.fluxbarbearia.api.repositories;

import com.fluxbarbearia.api.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Método extra para buscar por email durante o login
    Optional<User> findByEmail(String email);
}