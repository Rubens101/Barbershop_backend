package com.fluxbarbearia.api.controllers;

import com.fluxbarbearia.api.dtos.DadosAutenticacao;
import com.fluxbarbearia.api.dtos.DadosRecuperarSenha;
import com.fluxbarbearia.api.dtos.DadosTokenJWT;
import com.fluxbarbearia.api.infra.security.TokenService;
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.services.UserService;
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

    @Autowired
    private UserService userService;

    @Operation(summary = "Login", security = {})
    @PostMapping("/login")
    public ResponseEntity<DadosTokenJWT> efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());

        var authentication = manager.authenticate(authenticationToken);

        var tokenJWT = tokenService.gerarToken((User) authentication.getPrincipal());

        return ResponseEntity.ok(new DadosTokenJWT(tokenJWT));
    }

    @Operation(summary = "Gerar nova senha temporária",
            description = "A nova senha em texto puro é registrada apenas no console (ambiente DEV).", security = {})
    @PostMapping("/recuperar-senha")
    public ResponseEntity<Void> recuperarSenha(@RequestBody @Valid DadosRecuperarSenha dados) {
        userService.recuperarSenha(dados.email());
        return ResponseEntity.noContent().build();
    }
}
