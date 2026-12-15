package com.fidness.web.controller;

import com.fidness.web.domain.Entrenador;
import com.fidness.web.domain.Reserva;

import com.fidness.web.repository.ReservaRepository;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/entrenador/asistentes")
public class AsistenteController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final ReservaRepository reservaRepository;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public AsistenteController(
            ReservaRepository reservaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.reservaRepository = reservaRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. LISTAR ASISTENTES CONFIRMADOS
    // ==========================================

    @GetMapping
    public String listarAsistentes(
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
        // 3.2. CONSULTAR ASISTENTES AUTORIZADOS
        // ==========================================

        // Se consultan exclusivamente las reservas:
        //
        // - Correspondientes al entrenador autenticado.
        // - Con estado CONFIRMADA.
        // - Ordenadas por fecha y hora de la clase.

        List<Reserva> asistentes = reservaRepository
                .findByClaseEntrenadorIdEntrenadorAndEstadoOrderByClaseFechaAscClaseHoraInicioAsc(
                        idEntrenador,
                        "CONFIRMADA"
                );

        // ==========================================
        // 3.3. CALCULAR TOTAL DE ASISTENTES
        // ==========================================

        long totalAsistentes = asistentes.size();

        // ==========================================
        // 3.4. OBTENER INFORMACION DEL ENTRENADOR
        // ==========================================

        String nombreEntrenador =
                entrenador.getUsuario().getNombre();

        // ==========================================
        // 3.5. ENVIAR INFORMACION A LA VISTA
        // ==========================================

        model.addAttribute(
                "asistentes",
                asistentes
        );

        model.addAttribute(
                "totalAsistentes",
                totalAsistentes
        );

        model.addAttribute(
                "nombreEntrenador",
                nombreEntrenador
        );

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "titulo",
                "Asistentes confirmados"
        );

        // ==========================================
        // 3.6. CARGAR VISTA
        // ==========================================

        return "entrenador/asistentes/listar";
    }
}