package com.fidness.web.service;

import com.fidness.web.domain.Usuario;
import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.Entrenador;

import com.fidness.web.repository.UsuarioRepository;
import com.fidness.web.repository.ClienteRepository;
import com.fidness.web.repository.EntrenadorRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class UsuarioAutenticadoService {

    // ==========================================
    // 1. REPOSITORIOS
    // ==========================================

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final EntrenadorRepository entrenadorRepository;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public UsuarioAutenticadoService(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            EntrenadorRepository entrenadorRepository) {

        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.entrenadorRepository = entrenadorRepository;
    }

    // ==========================================
    // 3. VALIDAR AUTENTICACION
    // ==========================================

    private String obtenerCorreo(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AccessDeniedException(
                    "Debes iniciar sesión."
            );
        }

        String correo = authentication.getName();

        if (correo == null || correo.isBlank()) {

            throw new AccessDeniedException(
                    "Usuario no autorizado."
            );
        }

        return correo;
    }

    // ==========================================
    // 4. VALIDAR ROL DE LA SESION
    // ==========================================

    private void verificarRol(
            Authentication authentication,
            String rol) {

        obtenerCorreo(authentication);

        boolean autorizado = authentication
                .getAuthorities()
                .stream()
                .anyMatch(autoridad ->
                        ("ROLE_" + rol)
                                .equals(autoridad.getAuthority())
                );

        if (!autorizado) {

            throw new AccessDeniedException(
                    "No tienes permisos para realizar esta operación."
            );
        }
    }

    // ==========================================
    // 5. VALIDAR ESTADO ACTUAL DEL USUARIO
    // ==========================================

    private void verificarUsuarioActivo(
            Usuario usuario) {

        if (usuario == null
                || !Boolean.TRUE.equals(usuario.getEstado())) {

            throw new AccessDeniedException(
                    "Usuario no autorizado."
            );
        }
    }

    // ==========================================
    // 6. VALIDAR ROL ACTUAL EN BASE DE DATOS
    // ==========================================

    private void verificarRolActual(
            Usuario usuario,
            String rolEsperado) {

        if (usuario.getRol() == null
                || !rolEsperado.equals(
                        usuario.getRol().getNombre()
                )) {

            throw new AccessDeniedException(
                    "No tienes permisos para realizar esta operación."
            );
        }
    }

    // ==========================================
    // 7. OBTENER USUARIO AUTENTICADO
    // ==========================================

    public Usuario obtenerUsuario(
            Authentication authentication) {

        String correo = obtenerCorreo(authentication);

        Usuario usuario = usuarioRepository
                .findByCorreo(correo)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Usuario no autorizado."
                        )
                );

        verificarUsuarioActivo(usuario);

        if (usuario.getRol() == null
                || usuario.getRol().getNombre() == null) {

            throw new AccessDeniedException(
                    "Usuario no autorizado."
            );
        }

        verificarRol(
                authentication,
                usuario.getRol().getNombre()
        );

        return usuario;
    }

    // ==========================================
    // 8. OBTENER CLIENTE AUTENTICADO
    // ==========================================

    public Cliente obtenerCliente(
            Authentication authentication) {

        verificarRol(authentication, "CLIENTE");

        String correo = obtenerCorreo(authentication);

        Cliente cliente = clienteRepository
                .findByUsuarioCorreoIgnoreCase(correo)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Cliente no autorizado."
                        )
                );

        verificarUsuarioActivo(cliente.getUsuario());

        verificarRolActual(
                cliente.getUsuario(),
                "CLIENTE"
        );

        return cliente;
    }

    // ==========================================
    // 9. OBTENER ENTRENADOR AUTENTICADO
    // ==========================================

    public Entrenador obtenerEntrenador(
            Authentication authentication) {

        verificarRol(authentication, "ENTRENADOR");

        String correo = obtenerCorreo(authentication);

        Entrenador entrenador = entrenadorRepository
                .findByUsuarioCorreoIgnoreCase(correo)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Entrenador no autorizado."
                        )
                );

        verificarUsuarioActivo(entrenador.getUsuario());

        verificarRolActual(
                entrenador.getUsuario(),
                "ENTRENADOR"
        );

        return entrenador;
    }

    // ==========================================
    // 10. OBTENER ADMINISTRADOR AUTENTICADO
    // ==========================================

    public Usuario obtenerAdministrador(
            Authentication authentication) {

        verificarRol(
                authentication,
                "ADMINISTRADOR"
        );

        Usuario usuario = obtenerUsuario(authentication);

        verificarRolActual(
                usuario,
                "ADMINISTRADOR"
        );

        return usuario;
    }
}