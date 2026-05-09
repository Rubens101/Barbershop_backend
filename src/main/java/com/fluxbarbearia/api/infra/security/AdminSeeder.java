package com.fluxbarbearia.api.infra.security;

// <-- AJUSTE AQUI
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import com.fluxbarbearia.api.models.PerfilUsuario; // Certifique-se que o caminho do seu Enum é este
import com.fluxbarbearia.api.models.User;
import com.fluxbarbearia.api.repositories.UserRepository;

@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String emailAdmin = "admin@flux.com";

            // Buscamos o usuário. Se o seu Repository retornar Optional, usamos .isEmpty()
            var usuarioExistente = userRepository.findByEmail(emailAdmin);

            if (usuarioExistente == null || (usuarioExistente instanceof java.util.Optional && ((java.util.Optional<?>) usuarioExistente).isEmpty())) {
                
                User admin = new User();
            admin.setNome("Admin Sistema");
            admin.setEmail(emailAdmin);
            admin.setSenha(passwordEncoder.encode("123456")); 

            // Correção 1: Usando o Enum em vez de String
            admin.setPerfil(PerfilUsuario.ADMIN); 

            admin.setAtivo(true);
            admin.setPontosFidelidade(0);

            // Correção 2: Usando BigDecimal em vez de double
            admin.setSaldoDevedor(BigDecimal.ZERO); 

            userRepository.save(admin);
                System.out.println("✅ [SEEDER] Usuário Admin criado com sucesso!");
            } else {
                System.out.println("⚡ [SEEDER] Usuário Admin já existe. Ignorando criação.");
            }
        };
    }
}