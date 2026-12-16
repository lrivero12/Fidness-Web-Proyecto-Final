package com.fidness.web.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // ==========================================
    // REDIRECCIÓN PRINCIPAL SEGÚN EL ROL
    // ==========================================

    @GetMapping("/")
    public String inicio(Authentication authentication) {

        // ==========================================
        // 1. VERIFICAR AUTENTICACIÓN
        // ==========================================

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return "redirect:/login";
        }

        // ==========================================
        // 2. ROL ADMINISTRADOR
        // ==========================================

        if (tieneRol(authentication, "ROLE_ADMINISTRADOR")) {

            return "redirect:/admin/dashboard";
        }

        // ==========================================
        // 3. ROL ENTRENADOR
        // ==========================================

        if (tieneRol(authentication, "ROLE_ENTRENADOR")) {

            return "redirect:/entrenador/dashboard";
        }

        // ==========================================
        // 4. ROL CLIENTE
        // ==========================================

        if (tieneRol(authentication, "ROLE_CLIENTE")) {

            return "redirect:/cliente/dashboard";
        }

        // ==========================================
        // 5. ROL NO AUTORIZADO
        // ==========================================

        throw new AccessDeniedException(
                "El usuario no posee un rol autorizado."
        );
    }

    // ==========================================
    // MÉTODO AUXILIAR PARA VALIDAR ROLES
    // ==========================================

    private boolean tieneRol(
            Authentication authentication,
            String rol) {

        return authentication
                .getAuthorities()
                .stream()
                .anyMatch(autoridad ->
                        rol.equals(autoridad.getAuthority())
                );
    }
}