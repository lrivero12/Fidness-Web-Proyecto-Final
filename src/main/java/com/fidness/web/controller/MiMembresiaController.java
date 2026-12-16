package com.fidness.web.controller;

import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.ClienteMembresia;

import com.fidness.web.service.ClienteMembresiaService;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente")
public class MiMembresiaController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    private final ClienteMembresiaService
            clienteMembresiaService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public MiMembresiaController(
            UsuarioAutenticadoService usuarioAutenticadoService,
            ClienteMembresiaService clienteMembresiaService) {

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;

        this.clienteMembresiaService =
                clienteMembresiaService;
    }

    // ==========================================
    // 3. MOSTRAR MEMBRESIA DEL CLIENTE
    // ==========================================

    @GetMapping("/membresia")
    public String mostrarMembresia(
            Authentication authentication,
            Model model) {

        // ==========================================
        // 4. IDENTIFICAR CLIENTE AUTENTICADO
        // ==========================================

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Integer idCliente = cliente.getIdCliente();

        String correo = cliente.getUsuario().getCorreo();

        String nombreCompleto =
                cliente.getUsuario().getNombre()
                + " "
                + cliente.getUsuario().getApellidos();

        LocalDate hoy = LocalDate.now();

        // ==========================================
        // 5. CONSULTAR MEMBRESIA VIGENTE
        // ==========================================

        ClienteMembresia membresiaVigente =
                clienteMembresiaService
                        .obtenerVigente(idCliente)
                        .orElse(null);

        // ==========================================
        // 6. CONSULTAR HISTORIAL DE MEMBRESIAS
        // ==========================================

        List<ClienteMembresia> historial =
                clienteMembresiaService
                        .listarPorCliente(idCliente);

        // ==========================================
        // 7. CONSULTAR MEMBRESIAS PENDIENTES
        // ==========================================

        List<ClienteMembresia> membresiasPendientes =
                historial.stream()
                        .filter(cm ->
                                Boolean.TRUE.equals(cm.getEstado())
                        )
                        .filter(cm ->
                                cm.getFechaInicio() != null
                        )
                        .filter(cm ->
                                cm.getFechaInicio().isAfter(hoy)
                        )
                        .sorted(
                                Comparator.comparing(
                                        ClienteMembresia::getFechaInicio
                                )
                        )
                        .toList();

        // ==========================================
        // 8. CALCULAR PROGRESO DE LA MEMBRESIA
        // ==========================================

        long diasTotales = 0;
        long diasTranscurridos = 0;
        long diasRestantes = 0;

        int porcentajeConsumido = 0;

        boolean proximaAVencer = false;

        if (membresiaVigente != null) {

            LocalDate inicio =
                    membresiaVigente.getFechaInicio();

            LocalDate vencimiento =
                    membresiaVigente.getFechaVencimiento();

            if (inicio != null
                    && vencimiento != null
                    && !vencimiento.isBefore(inicio)) {

                diasTotales =
                        ChronoUnit.DAYS.between(
                                inicio,
                                vencimiento
                        ) + 1;

                diasTranscurridos = Math.max(
                        0,
                        ChronoUnit.DAYS.between(inicio, hoy)
                );

                diasTranscurridos = Math.min(
                        diasTotales,
                        diasTranscurridos
                );

                diasRestantes = Math.max(
                        0,
                        ChronoUnit.DAYS.between(hoy, vencimiento)
                );

                if (diasTotales > 0) {

                    porcentajeConsumido = (int) Math.round(
                            (diasTranscurridos * 100.0)
                            / diasTotales
                    );

                    porcentajeConsumido = Math.max(
                            0,
                            Math.min(100, porcentajeConsumido)
                    );
                }

                proximaAVencer = diasRestantes <= 7;
            }
        }

        // ==========================================
        // 9. ESTADISTICAS DEL HISTORIAL
        // ==========================================

        long totalMembresias = historial.size();

        long membresiasVencidas = historial.stream()
                .filter(cm ->
                        Boolean.TRUE.equals(cm.getEstado())
                )
                .filter(cm ->
                        cm.getFechaVencimiento() != null
                )
                .filter(cm ->
                        cm.getFechaVencimiento().isBefore(hoy)
                )
                .count();

        long membresiasInactivas = historial.stream()
                .filter(cm ->
                        !Boolean.TRUE.equals(cm.getEstado())
                )
                .count();

        // ==========================================
        // 10. ENVIAR INFORMACION A LA VISTA
        // ==========================================

        model.addAttribute(
                "cliente",
                cliente
        );

        model.addAttribute(
                "correo",
                correo
        );

        model.addAttribute(
                "nombreCompleto",
                nombreCompleto
        );

        model.addAttribute(
                "titulo",
                "Mi membresía"
        );

        model.addAttribute(
                "membresiaVigente",
                membresiaVigente
        );

        model.addAttribute(
                "historial",
                historial
        );

        model.addAttribute(
                "membresiasPendientes",
                membresiasPendientes
        );

        model.addAttribute(
                "diasTotales",
                diasTotales
        );

        model.addAttribute(
                "diasTranscurridos",
                diasTranscurridos
        );

        model.addAttribute(
                "diasRestantes",
                diasRestantes
        );

        model.addAttribute(
                "porcentajeConsumido",
                porcentajeConsumido
        );

        model.addAttribute(
                "proximaAVencer",
                proximaAVencer
        );

        model.addAttribute(
                "totalMembresias",
                totalMembresias
        );

        model.addAttribute(
                "membresiasVencidas",
                membresiasVencidas
        );

        model.addAttribute(
                "membresiasInactivas",
                membresiasInactivas
        );

        model.addAttribute(
                "totalPendientes",
                membresiasPendientes.size()
        );

        // ==========================================
        // 11. CARGAR VISTA
        // ==========================================

        return "cliente/membresia";
    }
}