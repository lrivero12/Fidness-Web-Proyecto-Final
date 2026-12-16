package com.fidness.web.security;

import com.fidness.web.domain.Usuario;
import com.fidness.web.repository.UsuarioRepository;

import java.util.Set;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    // ==========================================
    // ROLES AUTORIZADOS DEL SISTEMA
    // ==========================================

    private static final Set<String> ROLES_PERMITIDOS = Set.of(
            "ADMINISTRADOR",
            "ENTRENADOR",
            "CLIENTE"
    );

    // ==========================================
    // REPOSITORIO
    // ==========================================

    private final UsuarioRepository usuarioRepository;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public CustomUserDetailsService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository = usuarioRepository;
    }

    // ==========================================
    // AUTENTICACIÓN DEL USUARIO
    // ==========================================

    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        // ==========================================
        // 1. VALIDAR CORREO ELECTRÓNICO
        // ==========================================

        if (correo == null || correo.isBlank()) {

            throw new UsernameNotFoundException(
                    "Credenciales no válidas"
            );
        }

        String correoNormalizado = correo.trim();

        // ==========================================
        // 2. BUSCAR USUARIO EN LA BASE DE DATOS
        // ==========================================

        Usuario usuario = usuarioRepository
                .findByCorreo(correoNormalizado)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Credenciales no válidas"
                        )
                );

        // ==========================================
        // 3. VALIDAR CONTRASEÑA ALMACENADA
        // ==========================================

        if (usuario.getContrasena() == null
                || usuario.getContrasena().isBlank()) {

            throw new UsernameNotFoundException(
                    "Credenciales no válidas"
            );
        }

        // ==========================================
        // 4. VALIDAR EXISTENCIA DEL ROL
        // ==========================================

        if (usuario.getRol() == null
                || usuario.getRol().getNombre() == null
                || usuario.getRol().getNombre().isBlank()) {

            throw new UsernameNotFoundException(
                    "Credenciales no válidas"
            );
        }

        String rol = usuario.getRol().getNombre();

        // ==========================================
        // 5. VALIDAR ROL AUTORIZADO
        // ==========================================

        if (!ROLES_PERMITIDOS.contains(rol)) {

            throw new UsernameNotFoundException(
                    "Credenciales no válidas"
            );
        }

        // ==========================================
        // 6. VERIFICAR ESTADO DEL USUARIO
        // ==========================================

        boolean usuarioActivo =
                Boolean.TRUE.equals(usuario.getEstado());

        // ==========================================
        // 7. CONSTRUIR USUARIO DE SPRING SECURITY
        // ==========================================

        return User.builder()

                .username(usuario.getCorreo())

                .password(usuario.getContrasena())

                .roles(rol)

                .disabled(!usuarioActivo)

                .accountExpired(false)

                .accountLocked(false)

                .credentialsExpired(false)

                .build();
    }
}