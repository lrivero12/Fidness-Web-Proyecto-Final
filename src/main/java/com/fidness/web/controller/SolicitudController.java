package com.fidness.web.controller;

import com.fidness.web.domain.Entrenador;

import com.fidness.web.service.ReservaService;
import com.fidness.web.service.UsuarioAutenticadoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenador/solicitudes")
public class SolicitudController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final ReservaService reservaService;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public SolicitudController(
            ReservaService reservaService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.reservaService = reservaService;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. LISTAR SOLICITUDES
    // ==========================================

    @GetMapping
    public String listarSolicitudes(
            Authentication authentication,
            Model model) {

        // ==========================================
        // 3.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 3.2. CONSULTAR RESERVAS DEL ENTRENADOR
        // ==========================================

        model.addAttribute(
                "solicitudes",
                reservaService.listarReservasEntrenador(
                        idEntrenador
                )
        );

        // ==========================================
        // 3.3. CONSULTAR SOLICITUDES PENDIENTES
        // ==========================================

        model.addAttribute(
                "solicitudesPendientes",
                reservaService.listarSolicitudesPendientes(
                        idEntrenador
                )
        );

        // ==========================================
        // 3.4. INFORMACION DEL ENTRENADOR
        // ==========================================

        model.addAttribute(
                "nombreEntrenador",
                entrenador.getUsuario().getNombre()
        );

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "titulo",
                "Solicitudes de reserva"
        );

        return "entrenador/solicitudes/listar";
    }

    // ==========================================
    // 4. CONFIRMAR SOLICITUD
    // ==========================================

    @PostMapping("/confirmar/{id}")
    public String confirmarSolicitud(
            @PathVariable("id") Integer id,
            Authentication authentication,
            RedirectAttributes ra) {

        // ==========================================
        // 4.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        try {

            // ==========================================
            // 4.2. VALIDAR IDENTIFICADOR
            // ==========================================

            validarIdentificador(id);

            // ==========================================
            // 4.3. CONFIRMAR RESERVA AUTORIZADA
            // ==========================================

            // ReservaService debe verificar que
            // la reserva corresponda a una clase
            // del entrenador autenticado.

            reservaService.confirmarReserva(
                    id,
                    idEntrenador
            );

            // ==========================================
            // 4.4. CONFIRMAR OPERACION
            // ==========================================

            ra.addFlashAttribute(
                    "mensaje",
                    "Solicitud confirmada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "No fue posible confirmar la solicitud. "
                    + "Verifica que esté pendiente, corresponda "
                    + "a una de tus clases y cumpla las "
                    + "condiciones de disponibilidad."
            );
        }

        return "redirect:/entrenador/solicitudes";
    }

    // ==========================================
    // 5. RECHAZAR SOLICITUD
    // ==========================================

    @PostMapping("/rechazar/{id}")
    public String rechazarSolicitud(
            @PathVariable("id") Integer id,
            Authentication authentication,
            RedirectAttributes ra) {

        // ==========================================
        // 5.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        try {

            // ==========================================
            // 5.2. VALIDAR IDENTIFICADOR
            // ==========================================

            validarIdentificador(id);

            // ==========================================
            // 5.3. RECHAZAR RESERVA AUTORIZADA
            // ==========================================

            // La propiedad de la reserva debe
            // comprobarse en ReservaService antes
            // de modificar su estado.

            reservaService.rechazarReserva(
                    id,
                    idEntrenador
            );

            // ==========================================
            // 5.4. CONFIRMAR OPERACION
            // ==========================================

            ra.addFlashAttribute(
                    "mensaje",
                    "Solicitud rechazada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "No fue posible rechazar la solicitud. "
                    + "Verifica que esté pendiente y corresponda "
                    + "a una de tus clases."
            );
        }

        return "redirect:/entrenador/solicitudes";
    }

    // ==========================================
    // 6. VALIDAR IDENTIFICADOR DE RESERVA
    // ==========================================

    private void validarIdentificador(Integer id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la reserva no es válido."
            );
        }
    }
}