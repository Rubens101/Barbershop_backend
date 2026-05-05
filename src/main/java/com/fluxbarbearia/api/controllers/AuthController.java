package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.DadosAutenticacao;
import com.fluxbarbearia.api.dtos.DadosTokenJWT;
import com.fluxbarbearia.api.infra.security.TokenService;
import com.fluxbarbearia.api.models.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager manager;

    @Autowired
    private TokenService tokenService;

    @Operation(summary = "Login", security = {})
    @PostMapping("/login")
    public ResponseEntity<DadosTokenJWT> efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        // Converte o DTO para um token que o Spring Security entende
        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        
        // O Manager chama o AutenticacaoService que criamos para validar o usuário
        var authentication = manager.authenticate(authenticationToken);

        // Se passar, gera o JWT
        var tokenJWT = tokenService.gerarToken((User) authentication.getPrincipal());

        return ResponseEntity.ok(new DadosTokenJWT(tokenJWT));
    }
}