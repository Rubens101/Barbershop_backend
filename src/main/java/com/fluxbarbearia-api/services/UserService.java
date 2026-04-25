package com.fluxbarbearia.api.services;

import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User salvarUsuario(User user) {
        // Aqui você pode adicionar lógica de criptografia de senha no futuro
        return userRepository.save(user);
    }
}