package com.fidness.web.controller;

import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.Usuario;
import com.fidness.web.repository.UsuarioRepository;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente/perfil")
public class PerfilClienteController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final UsuarioRepository usuarioRepository;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public PerfilClienteController(
            UsuarioRepository usuarioRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.usuarioRepository = usuarioRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. MOSTRAR PERFIL DEL CLIENTE AUTENTICADO
    // ==========================================

    @GetMapping
    public String mostrarPerfil(
            Authentication authentication,
            Model model) {

        // Obtener únicamente el cliente autenticado.

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Usuario usuario = cliente.getUsuario();

        // Enviar información a la vista.

        model.addAttribute("usuario", usuario);
        model.addAttribute("cliente", cliente);
        model.addAttribute("titulo", "Mi perfil");

        return "cliente/perfil";
    }

    // ==========================================
    // 4. ACTUALIZAR INFORMACION PERSONAL
    // ==========================================

    @PostMapping("/actualizar")
    public String actualizarPerfil(

            Authentication authentication,

            @RequestParam String nombre,

            @RequestParam String apellidos,

            @RequestParam(required = false)
            String telefono,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaNacimiento,

            RedirectAttributes ra) {

        // ==========================================
        // 4.1. VALIDAR CLIENTE AUTENTICADO
        // ==========================================

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Usuario usuario = cliente.getUsuario();

        // ==========================================
        // 4.2. VALIDAR CAMPOS OBLIGATORIOS
        // ==========================================

        if (nombre == null || nombre.isBlank()
                || apellidos == null || apellidos.isBlank()) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "Nombre y apellidos son obligatorios."
            );

            return "redirect:/cliente/perfil";
        }

        // ==========================================
        // 4.3. NORMALIZAR DATOS
        // ==========================================

        nombre = nombre.trim();

        apellidos = apellidos.trim();

        telefono = telefono == null
                || telefono.isBlank()
                ? null
                : telefono.trim();

        // ==========================================
        // 4.4. VALIDAR LONGITUD DE CAMPOS
        // ==========================================

        if (nombre.length() > 80
                || apellidos.length() > 100
                || (telefono != null
                    && telefono.length() > 20)) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "Uno de los campos supera la longitud permitida."
            );

            return "redirect:/cliente/perfil";
        }

        // ==========================================
        // 4.5. VALIDAR FECHA DE NACIMIENTO
        // ==========================================

        if (fechaNacimiento != null
                && fechaNacimiento.isAfter(LocalDate.now())) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "La fecha de nacimiento no puede ser futura."
            );

            return "redirect:/cliente/perfil";
        }

        // ==========================================
        // 4.6. ACTUALIZAR CAMPOS AUTORIZADOS
        // ==========================================

        // Solo se permite modificar información personal.
        // No se permite modificar:
        //
        // - Identificador del usuario.
        // - Correo electrónico.
        // - Contraseña.
        // - Rol.
        // - Estado de la cuenta.
        // - Fecha de registro.

        usuario.setNombre(nombre);

        usuario.setApellidos(apellidos);

        usuario.setTelefono(telefono);

        usuario.setFechaNacimiento(fechaNacimiento);

        // ==========================================
        // 4.7. GUARDAR CAMBIOS
        // ==========================================

        usuarioRepository.save(usuario);

        // ==========================================
        // 4.8. CONFIRMAR ACTUALIZACION
        // ==========================================

        ra.addFlashAttribute(
                "mensaje",
                "Perfil actualizado correctamente."
        );

        return "redirect:/cliente/perfil";
    }
}