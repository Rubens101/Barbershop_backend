package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/cadastro")
    public ResponseEntity<User> cadastrar(@RequestBody User user) {
        User novoUsuario = userService.salvarUsuario(user);
        return ResponseEntity.ok(novoUsuario);
    }
}