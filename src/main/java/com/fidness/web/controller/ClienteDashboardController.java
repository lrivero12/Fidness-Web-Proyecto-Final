package com.fidness.web.controller;

import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.ClienteMembresia;
import com.fidness.web.domain.ClienteRutina;
import com.fidness.web.domain.Reserva;
import com.fidness.web.domain.RutinaEjercicio;

import com.fidness.web.repository.ClienteRepository;
import com.fidness.web.repository.ReservaRepository;

import com.fidness.web.service.ClienteMembresiaService;
import com.fidness.web.service.ClienteRutinaService;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cliente")
public class ClienteDashboardController {

    private final ClienteRepository clienteRepository;
    private final ReservaRepository reservaRepository;
    private final ClienteMembresiaService clienteMembresiaService;
    private final ClienteRutinaService clienteRutinaService;

    // ==========================================
    // CONSTRUCTOR E INYECCION DE DEPENDENCIAS
    // ==========================================

    public ClienteDashboardController(
            ClienteRepository clienteRepository,
            ReservaRepository reservaRepository,
            ClienteMembresiaService clienteMembresiaService,
            ClienteRutinaService clienteRutinaService) {

        this.clienteRepository = clienteRepository;
        this.reservaRepository = reservaRepository;
        this.clienteMembresiaService = clienteMembresiaService;
        this.clienteRutinaService = clienteRutinaService;
    }

    // ==========================================
    // 1. MOSTRAR DASHBOARD DEL CLIENTE
    // ==========================================

    @GetMapping("/dashboard")
    public String mostrarDashboard(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        String correo = authentication.getName();

        Cliente cliente = clienteRepository
                .findByUsuarioCorreoIgnoreCase(correo)
                .filter(c -> c.getUsuario() != null)
                .filter(c -> Boolean.TRUE.equals(
                        c.getUsuario().getEstado()
                ))
                .orElseThrow(() ->
                        new org.springframework.security.access
                                .AccessDeniedException(
                                        "Cliente no autorizado."
                                )
                );

        Integer idCliente = cliente.getIdCliente();

        // ==========================================
        // 2. DATOS PERSONALES
        // ==========================================

        String nombreCompleto =
                cliente.getUsuario().getNombre()
                + " "
                + cliente.getUsuario().getApellidos();

        model.addAttribute("correo", correo);
        model.addAttribute("cliente", cliente);
        model.addAttribute("nombreCompleto", nombreCompleto);
        model.addAttribute("titulo", "Panel del cliente");

        // ==========================================
        // 3. CONSULTAR RESERVAS
        // ==========================================

        List<Reserva> reservas = reservaRepository
                .findByClienteIdClienteOrderByFechaReservaDesc(
                        idCliente
                );

        // ==========================================
        // 4. CONTAR RESERVAS POR ESTADO
        // ==========================================

        long reservasPendientes = reservas.stream()
                .filter(r -> "PENDIENTE".equals(r.getEstado()))
                .count();

        long reservasConfirmadas = reservas.stream()
                .filter(r -> "CONFIRMADA".equals(r.getEstado()))
                .count();

        long totalReservas = reservas.size();

        model.addAttribute(
                "reservasPendientes",
                reservasPendientes
        );

        model.addAttribute(
                "reservasConfirmadas",
                reservasConfirmadas
        );

        model.addAttribute(
                "totalReservas",
                totalReservas
        );

        // ==========================================
        // 5. BUSCAR PROXIMA CLASE CONFIRMADA
        // ==========================================

        LocalDateTime ahora = LocalDateTime.now();

        Optional<Reserva> proximaReserva = reservas.stream()
                .filter(r -> "CONFIRMADA".equals(r.getEstado()))
                .filter(r -> r.getClase() != null)
                .filter(r -> r.getClase().getFecha() != null)
                .filter(r -> r.getClase().getHoraInicio() != null)
                .filter(r -> "PROGRAMADA".equals(
                        r.getClase().getEstado()
                ))
                .filter(r -> {

                    LocalDateTime inicioClase =
                            LocalDateTime.of(
                                    r.getClase().getFecha(),
                                    r.getClase().getHoraInicio()
                            );

                    return inicioClase.isAfter(ahora);
                })
                .min(
                        Comparator.comparing(
                                r -> LocalDateTime.of(
                                        r.getClase().getFecha(),
                                        r.getClase().getHoraInicio()
                                )
                        )
                );

        model.addAttribute(
                "proximaReserva",
                proximaReserva.orElse(null)
        );

        // ==========================================
        // 6. CONSULTAR MEMBRESIA VIGENTE
        // ==========================================

        ClienteMembresia membresiaVigente =
                clienteMembresiaService
                        .obtenerVigente(idCliente)
                        .orElse(null);

        boolean tieneMembresia =
                membresiaVigente != null;

        long diasRestantesMembresia =
                tieneMembresia
                        ? membresiaVigente.getDiasRestantes()
                        : 0;

        boolean membresiaProximaAVencer =
                tieneMembresia
                && diasRestantesMembresia <= 7;

        model.addAttribute(
                "membresiaVigente",
                membresiaVigente
        );

        model.addAttribute(
                "tieneMembresia",
                tieneMembresia
        );

        model.addAttribute(
                "diasRestantesMembresia",
                diasRestantesMembresia
        );

        model.addAttribute(
                "membresiaProximaAVencer",
                membresiaProximaAVencer
        );

        // ==========================================
        // 7. CONSULTAR RUTINA VIGENTE
        // ==========================================

        ClienteRutina rutinaVigente =
                clienteRutinaService
                        .obtenerVigente(idCliente)
                        .orElse(null);

        boolean tieneRutina =
                rutinaVigente != null;

        // ==========================================
        // 8. INDICADORES DE ENTRENAMIENTO
        // ==========================================

        long totalEjerciciosRutina = 0;
        long totalSeriesRutina = 0;
        long diasRestantesRutina = 0;

        int semanaActualRutina = 0;
        int porcentajeProgresoRutina = 0;

        boolean rutinaProximaAFinalizar = false;

        if (tieneRutina) {

            List<RutinaEjercicio> ejercicios =
                    clienteRutinaService
                            .listarEjerciciosCliente(
                                    rutinaVigente.getIdClienteRutina(),
                                    idCliente
                            );

            totalEjerciciosRutina =
                    ejercicios.size();

            totalSeriesRutina =
                    ejercicios.stream()
                            .mapToLong(
                                    RutinaEjercicio::getSeries
                            )
                            .sum();

            diasRestantesRutina =
                    rutinaVigente.getDiasRestantes();

            semanaActualRutina =
                    rutinaVigente.getSemanaActual();

            porcentajeProgresoRutina =
                    rutinaVigente.getPorcentajeProgreso();

            rutinaProximaAFinalizar =
                    diasRestantesRutina <= 7;
        }

        // ==========================================
        // 9. ENVIAR INFORMACION DE RUTINA A LA VISTA
        // ==========================================

        model.addAttribute(
                "rutinaVigente",
                rutinaVigente
        );

        model.addAttribute(
                "tieneRutina",
                tieneRutina
        );

        model.addAttribute(
                "totalEjerciciosRutina",
                totalEjerciciosRutina
        );

        model.addAttribute(
                "totalSeriesRutina",
                totalSeriesRutina
        );

        model.addAttribute(
                "diasRestantesRutina",
                diasRestantesRutina
        );

        model.addAttribute(
                "semanaActualRutina",
                semanaActualRutina
        );

        model.addAttribute(
                "porcentajeProgresoRutina",
                porcentajeProgresoRutina
        );

        model.addAttribute(
                "rutinaProximaAFinalizar",
                rutinaProximaAFinalizar
        );

        // ==========================================
        // 10. CARGAR VISTA
        // ==========================================

        return "cliente/dashboard";
    }
}