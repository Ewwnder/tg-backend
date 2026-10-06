package com.tg.avisaai.infrastructure.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.tg.avisaai.application.auth.JwtService;

import io.jsonwebtoken.Jwt;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
     
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // 2. Valida o token
            if (jwtService.tokenValido(token)) {
                String userId = jwtService.extrairUserId(token);
              
                String role = "ROLE_" + jwtService.extrairRole(token); // Ex: "ADMIN" ou "USER"

                // 3. Cria a autoridade (cargo) para o Spring Security entender
                var authorities = Collections.singletonList(new SimpleGrantedAuthority(role));

                // 4. Cria o objeto de autenticação do Spring
                var authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);

                // 5. Salva o usuário no contexto de segurança (autenticado com sucesso!)
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
    }
    filterChain.doFilter(request, response);
}


}
