package com.tg.avisaai.infrastructure.security;

import com.tg.avisaai.presentation.controllers.AuthController;
import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.tg.avisaai.application.auth.JwtService;

import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final AuthController authController;

    private final JwtService jwtService;
   
    private final HandlerExceptionResolver exceptionResolver;

    public JwtFilter(JwtService jwtService,  @Qualifier ("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver, AuthController authController) {
        this.exceptionResolver = exceptionResolver;
        this.jwtService = jwtService;
        this.authController = authController;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        try{
            String authHeader = request.getHeader("Authorization");
    

            if (authHeader != null) {

                if(!authHeader.startsWith("Bearer ")){
                    throw new JwtException("Formato do Token inválido. Deve começar com 'Bearer '");
                }

                String token = authHeader.substring(7).trim();

                if(token.isEmpty() || token.isBlank()) throw new JwtException("Token JWT ausente após o prefixo Bearer");

                if (jwtService.tokenValido(token)) {
                    String userId = jwtService.extrairUserId(token);
                
                    String role = "ROLE_" + jwtService.extrairRole(token); // Ex: "ADMIN" ou "USER"

                    // 3. Cria a autoridade (cargo) para o Spring Security entender
                    var authorities = Collections.singletonList(new SimpleGrantedAuthority(role));

                    // 4. Cria o objeto de autenticação do Spring
                    var authentication = new UsernamePasswordAuthenticationToken(userId, null, authorities);

                    // 5. Salva o usuário no contexto de segurança (autenticado com sucesso!)
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }else{
                    throw new JwtException("Não foi possível validar o AccessToken JWT");
                }
            }
            filterChain.doFilter(request, response);
        }catch(JwtException | IllegalArgumentException ex){
            exceptionResolver.resolveException(request, response, null, ex);
        }

    }


}

