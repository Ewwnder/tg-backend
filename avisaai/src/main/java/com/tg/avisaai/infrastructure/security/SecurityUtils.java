package com.tg.avisaai.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component 
public class SecurityUtils {


    public static String getUsuarioIdLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() != null) {
            return (String) auth.getPrincipal(); 
        }
        return null;
    }

}
