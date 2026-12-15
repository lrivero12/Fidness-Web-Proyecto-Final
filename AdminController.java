package com.fidness.web.controller;

import com.fidness.web.repository.UsuarioRepository;
import com.fidness.web.repository.ClienteRepository;
import com.fidness.web.repository.EntrenadorRepository;
import com.fidness.web.repository.CategoriaRepository;
import com.fidness.web.repository.EjercicioRepository;
import com.fidness.web.repository.ClaseRepository;
import com.fidness.web.repository.ReservaRepository;
import com.fidness.web.repository.MembresiaRepository;
import com.fidness.web.repository.RutinaRepository;
import com.fidness.web.repository.ClienteRutinaRepository;

import com.fidness.web.service.ClienteMembresiaService;

import com.fidness.web.domain.Clase;
import com.fidness.web.domain.Rutina;
import com.fidness.web.domain.ClienteRutina;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    // ==========================================
    // REPOSITORIOS
    // ==========================================

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final CategoriaRepository categoriaRepository;
    private final EjercicioRepository ejercicioRepository;
    private final ClaseRepository claseRepository;
    private final ReservaRepository reservaRepository;

    private final MembresiaRepository membresiaRepository;
    private final RutinaRepository rutinaRepository;
    private final ClienteRutinaRepository clienteRutinaRepository;

    // ==========================================
    // SERVICIOS
    // ==========================================

    private final ClienteMembresiaService clienteMembresiaService;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AdminController(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            EntrenadorRepository entrenadorRepository,
            CategoriaRepository categoriaRepository,
            EjercicioRepository ejercicioRepository,
            ClaseRepository claseRepository,
            ReservaRepository reservaRepository,
            MembresiaRepository membresiaRepository,
            RutinaRepository rutinaRepository,
            ClienteRutinaRepository clienteRutinaRepository,
            ClienteMembresiaService clienteMembresiaService) {

        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.entrenadorRepository = entrenadorRepository;
        this.categoriaRepository = categoriaRepository;
        this.ejercicioRepository = ejercicioRepository;
        this.claseRepository = claseRepository;
        this.reservaRepository = reservaRepository;

        this.membresiaRepository = membresiaRepository;
        this.rutinaRepository = rutinaRepository;
        this.clienteRutinaRepository = clienteRutinaRepository;

        this.clienteMembresiaService = clienteMembresiaService;
    }

    // ==========================================
    // MOSTRAR DASHBOARD DEL ADMINISTRADOR
    // ==========================================

    @GetMapping("/dashboard")
    public String mostrarDashboard(Model model) {

        // ==========================================
        // 1. ESTADISTICAS DE USUARIOS
        // ==========================================

        model.addAttribute(
                "totalUsuarios",
                usuarioRepository.count()
        );

        model.addAttribute(
                "totalClientes",
                clienteRepository.count()
        );

        model.addAttribute(
                "totalEntrenadores",
                entrenadorRepository.count()
        );

        // ==========================================
        // 2. CATEGORIAS Y EJERCICIOS
        // ==========================================

        model.addAttribute(
                "totalCategorias",
                categoriaRepository.count()
        );

        model.addAttribute(
                "totalEjercicios",
                ejercicioRepository.count()
        );

        // ==========================================
        // 3. ESTADISTICAS DE CLASES
        // ==========================================

        List<Clase> clases = claseRepository.findAll();

        long totalClases = clases.size();

        long clasesProgramadas = clases.stream()
                .filter(c ->
                        "PROGRAMADA".equals(c.getEstado()))
                .count();

        long clasesCanceladas = clases.stream()
                .filter(c ->
                        "CANCELADA".equals(c.getEstado()))
                .count();

        model.addAttribute(
                "totalClases",
                totalClases
        );

        model.addAttribute(
                "clasesProgramadas",
                clasesProgramadas
        );

        model.addAttribute(
                "clasesCanceladas",
                clasesCanceladas
        );

        // ==========================================
        // 4. ESTADISTICAS DE RESERVAS
        // ==========================================

        model.addAttribute(
                "totalReservas",
                reservaRepository.count()
        );

        // ==========================================
        // 5. ESTADISTICAS DE MEMBRESIAS
        // ==========================================

        long totalMembresias =
                membresiaRepository.count();

        long membresiasVigentes =
                clienteMembresiaService.contarVigentes();

        long membresiasProximasAVencer =
                clienteMembresiaService.contarProximasAVencer();

        long membresiasVencidas =
                clienteMembresiaService.contarVencidas();

        model.addAttribute(
                "totalMembresias",
                totalMembresias
        );

        model.addAttribute(
                "membresiasVigentes",
                membresiasVigentes
        );

        model.addAttribute(
                "membresiasProximasAVencer",
                membresiasProximasAVencer
        );

        model.addAttribute(
                "membresiasVencidas",
                membresiasVencidas
        );

        // ==========================================
        // 6. ESTADISTICAS DE RUTINAS
        // ==========================================

        List<Rutina> rutinas =
                rutinaRepository.findAll();

        long totalRutinas = rutinas.size();

        long rutinasActivas = rutinas.stream()
                .filter(r ->
                        Boolean.TRUE.equals(r.getEstado()))
                .count();

        long rutinasInactivas = rutinas.stream()
                .filter(r ->
                        !Boolean.TRUE.equals(r.getEstado()))
                .count();

        model.addAttribute(
                "totalRutinas",
                totalRutinas
        );

        model.addAttribute(
                "rutinasActivas",
                rutinasActivas
        );

        model.addAttribute(
                "rutinasInactivas",
                rutinasInactivas
        );

        // ==========================================
        // 7. ESTADISTICAS DE RUTINAS ASIGNADAS
        // ==========================================

        List<ClienteRutina> asignacionesRutinas =
                clienteRutinaRepository.findAll();

        long totalRutinasAsignadas =
                asignacionesRutinas.size();

        long rutinasVigentes =
                asignacionesRutinas.stream()
                        .filter(ClienteRutina::isVigente)
                        .count();

        long rutinasPendientes =
                asignacionesRutinas.stream()
                        .filter(r ->
                                "PENDIENTE".equals(
                                        r.getEstadoActual()))
                        .count();

        long rutinasFinalizadas =
                asignacionesRutinas.stream()
                        .filter(r ->
                                "FINALIZADA".equals(
                                        r.getEstadoActual()))
                        .count();

        long rutinasCanceladas =
                asignacionesRutinas.stream()
                        .filter(r ->
                                "CANCELADA".equals(
                                        r.getEstadoActual()))
                        .count();

        model.addAttribute(
                "totalRutinasAsignadas",
                totalRutinasAsignadas
        );

        model.addAttribute(
                "rutinasVigentes",
                rutinasVigentes
        );

        model.addAttribute(
                "rutinasPendientes",
                rutinasPendientes
        );

        model.addAttribute(
                "rutinasFinalizadas",
                rutinasFinalizadas
        );

        model.addAttribute(
                "rutinasCanceladas",
                rutinasCanceladas
        );

        // ==========================================
        // 8. BUSCAR PROXIMA CLASE PROGRAMADA
        // ==========================================

        LocalDateTime ahora = LocalDateTime.now();

        Optional<Clase> proximaClase = clases.stream()
                .filter(c ->
                        "PROGRAMADA".equals(c.getEstado()))
                .filter(c -> c.getFecha() != null)
                .filter(c -> c.getHoraInicio() != null)
                .filter(c -> {

                    LocalDateTime inicio =
                            LocalDateTime.of(
                                    c.getFecha(),
                                    c.getHoraInicio()
                            );

                    return inicio.isAfter(ahora);
                })
                .min(
                        Comparator.comparing(
                                c -> LocalDateTime.of(
                                        c.getFecha(),
                                        c.getHoraInicio()
                                )
                        )
                );

        model.addAttribute(
                "proximaClase",
                proximaClase.orElse(null)
        );

        // ==========================================
        // 9. TITULO DEL DASHBOARD
        // ==========================================

        model.addAttribute(
                "titulo",
                "Panel del administrador"
        );

        return "admin/dashboard";
    }
}