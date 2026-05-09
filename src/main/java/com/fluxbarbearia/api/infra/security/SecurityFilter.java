package com.fluxbarbearia.api.infra.security;

import com.fluxbarbearia.api.repositories.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository repository;

    /**
     * Rotas em que o JWT não deve ser processado — assim um Bearer antigo/inválido ou de usuário inativo
     * não bloqueia, por exemplo, {@code POST /api/auth/login} com credenciais novas no corpo.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = requestPath(request);
        if (path.startsWith("/v3/api-docs") || path.startsWith("/swagger-ui") || "/swagger-ui.html".equals(path)) {
            return true;
        }
        String method = request.getMethod();
        if ("POST".equalsIgnoreCase(method)) {
            return "/api/auth/login".equals(path)
                    || "/api/auth/recuperar-senha".equals(path)
                    || "/api/usuarios/registrar".equals(path);
        }
        return false;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String tokenJWT = recuperarToken(request);

        if (tokenJWT != null && !tokenJWT.isBlank()) {
            String subject = tokenService.validarToken(tokenJWT);
            if (subject != null && !subject.isBlank()) {
                var usuarioOptional = repository.findByEmail(subject.trim());

                if (usuarioOptional.isPresent()) {
                    var usuario = usuarioOptional.get();

                    if (!usuario.isEnabled()) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        return;
                    }

                    var authentication = new UsernamePasswordAuthenticationToken(
                            usuario,
                            null,
                            usuario.getAuthorities()
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrai o JWT do header {@code Authorization}. Aceita prefixo {@code Bearer } sem depender de maiúsculas
     * (ex.: {@code bearer }) e ignora espaços extras.
     */
    private String recuperarToken(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }
        String trimmed = authorizationHeader.trim();
        if (trimmed.length() > 7 && trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return trimmed.substring(7).trim();
        }
        return null;
    }

    private static String requestPath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        if (context != null && !context.isEmpty() && uri.startsWith(context)) {
            uri = uri.substring(context.length());
        }
        if (uri.isEmpty()) {
            uri = "/";
        }
        int q = uri.indexOf('?');
        if (q >= 0) {
            uri = uri.substring(0, q);
        }
        return uri;
    }
}
