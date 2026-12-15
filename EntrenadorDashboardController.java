package com.fidness.web.controller;

import com.fidness.web.domain.Clase;
import com.fidness.web.domain.Entrenador;
import com.fidness.web.domain.Reserva;
import com.fidness.web.domain.Usuario;
import com.fidness.web.domain.Rutina;
import com.fidness.web.domain.ClienteRutina;

import com.fidness.web.repository.ClaseRepository;
import com.fidness.web.repository.EntrenadorRepository;
import com.fidness.web.repository.ReservaRepository;
import com.fidness.web.repository.UsuarioRepository;
import com.fidness.web.repository.EjercicioRepository;
import com.fidness.web.repository.RutinaRepository;
import com.fidness.web.repository.ClienteRutinaRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/entrenador")
public class EntrenadorDashboardController {

    private final UsuarioRepository usuarioRepository;
    private final EntrenadorRepository entrenadorRepository;
    private final ClaseRepository claseRepository;
    private final ReservaRepository reservaRepository;
    private final EjercicioRepository ejercicioRepository;
    private final RutinaRepository rutinaRepository;
    private final ClienteRutinaRepository clienteRutinaRepository;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public EntrenadorDashboardController(
            UsuarioRepository usuarioRepository,
            EntrenadorRepository entrenadorRepository,
            ClaseRepository claseRepository,
            ReservaRepository reservaRepository,
            EjercicioRepository ejercicioRepository,
            RutinaRepository rutinaRepository,
            ClienteRutinaRepository clienteRutinaRepository) {

        this.usuarioRepository = usuarioRepository;
        this.entrenadorRepository = entrenadorRepository;
        this.claseRepository = claseRepository;
        this.reservaRepository = reservaRepository;
        this.ejercicioRepository = ejercicioRepository;
        this.rutinaRepository = rutinaRepository;
        this.clienteRutinaRepository = clienteRutinaRepository;
    }

    // ==========================================
    // 1. MOSTRAR DASHBOARD DEL ENTRENADOR
    // ==========================================

    @GetMapping("/dashboard")
    public String mostrarDashboard(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        // ==========================================
        // 2. OBTENER USUARIO AUTENTICADO
        // ==========================================

        String correo = authentication.getName();

        Usuario usuario = usuarioRepository
                .findByCorreo(correo)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró el usuario autenticado."
                        )
                );

        Entrenador entrenador = entrenadorRepository
                .findByUsuarioCorreoIgnoreCase(correo)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró el entrenador autenticado."
                        )
                );

        Integer idEntrenador = entrenador.getIdEntrenador();

        // ==========================================
        // 3. INFORMACIÓN PERSONAL
        // ==========================================

        String nombreCompleto =
                usuario.getNombre() + " " + usuario.getApellidos();

        model.addAttribute("usuario", usuario);
        model.addAttribute("entrenador", entrenador);
        model.addAttribute("nombreCompleto", nombreCompleto);
        model.addAttribute("titulo", "Panel del entrenador");

        // ==========================================
        // 4. CONSULTAR CLASES DEL ENTRENADOR
        // ==========================================

        List<Clase> clases = claseRepository
                .findByEntrenadorIdEntrenadorOrderByFechaAscHoraInicioAsc(
                        idEntrenador
                );

        long totalClases = clases.size();

        long clasesProgramadas = clases.stream()
                .filter(c -> "PROGRAMADA".equals(c.getEstado()))
                .count();

        long clasesCanceladas = clases.stream()
                .filter(c -> "CANCELADA".equals(c.getEstado()))
                .count();

        long clasesFinalizadas = clases.stream()
                .filter(c -> "FINALIZADA".equals(c.getEstado()))
                .count();

        model.addAttribute("totalClases", totalClases);
        model.addAttribute("clasesProgramadas", clasesProgramadas);
        model.addAttribute("clasesCanceladas", clasesCanceladas);
        model.addAttribute("clasesFinalizadas", clasesFinalizadas);

        // ==========================================
        // 5. CONSULTAR RESERVAS Y SOLICITUDES
        // ==========================================

        List<Reserva> reservas = reservaRepository
                .findByClaseEntrenadorIdEntrenadorOrderByFechaReservaDesc(
                        idEntrenador
                );

        long totalReservas = reservas.size();

        long solicitudesPendientes = reservas.stream()
                .filter(r -> "PENDIENTE".equals(r.getEstado()))
                .count();

        long reservasConfirmadas = reservas.stream()
                .filter(r -> "CONFIRMADA".equals(r.getEstado()))
                .count();

        long reservasRechazadas = reservas.stream()
                .filter(r -> "RECHAZADA".equals(r.getEstado()))
                .count();

        long reservasCanceladas = reservas.stream()
                .filter(r -> "CANCELADA".equals(r.getEstado()))
                .count();

        model.addAttribute("totalReservas", totalReservas);
        model.addAttribute("solicitudesPendientes", solicitudesPendientes);
        model.addAttribute("reservasConfirmadas", reservasConfirmadas);
        model.addAttribute("reservasRechazadas", reservasRechazadas);
        model.addAttribute("reservasCanceladas", reservasCanceladas);

        // ==========================================
        // 6. CATÁLOGO GENERAL DE EJERCICIOS
        // ==========================================

        long totalEjercicios = ejercicioRepository.count();

        long ejerciciosActivos = ejercicioRepository
                .findByEstadoTrueOrderByNombreAsc()
                .size();

        long ejerciciosInactivos =
                totalEjercicios - ejerciciosActivos;

        model.addAttribute("totalEjercicios", totalEjercicios);
        model.addAttribute("ejerciciosActivos", ejerciciosActivos);
        model.addAttribute("ejerciciosInactivos", ejerciciosInactivos);

        // ==========================================
        // 7. RUTINAS DEL ENTRENADOR
        // ==========================================

        List<Rutina> rutinas = rutinaRepository
                .findAll()
                .stream()
                .filter(r -> r.getEntrenador() != null)
                .filter(r -> Objects.equals(
                        r.getEntrenador().getIdEntrenador(),
                        idEntrenador
                ))
                .toList();

        long totalRutinas = rutinas.size();

        long rutinasActivas = rutinas.stream()
                .filter(r -> Boolean.TRUE.equals(r.getEstado()))
                .count();

        long rutinasInactivas =
                totalRutinas - rutinasActivas;

        model.addAttribute("totalRutinas", totalRutinas);
        model.addAttribute("rutinasActivas", rutinasActivas);
        model.addAttribute("rutinasInactivas", rutinasInactivas);

        // ==========================================
        // 8. ASIGNACIONES DE RUTINAS
        // ==========================================

        List<ClienteRutina> asignaciones =
                clienteRutinaRepository.findAll()
                        .stream()
                        .filter(a -> a.getRutina() != null)
                        .filter(a -> a.getRutina().getEntrenador() != null)
                        .filter(a -> Objects.equals(
                                a.getRutina()
                                        .getEntrenador()
                                        .getIdEntrenador(),
                                idEntrenador
                        ))
                        .toList();

        long totalRutinasAsignadas = asignaciones.size();

        long rutinasVigentes = asignaciones.stream()
                .filter(ClienteRutina::isVigente)
                .count();

        long rutinasPendientes = asignaciones.stream()
                .filter(a -> "PENDIENTE".equals(a.getEstadoActual()))
                .count();

        long rutinasFinalizadas = asignaciones.stream()
                .filter(a -> "FINALIZADA".equals(a.getEstadoActual()))
                .count();

        long rutinasCanceladas = asignaciones.stream()
                .filter(a -> "CANCELADA".equals(a.getEstadoActual()))
                .count();

        long rutinasProximasAFinalizar = asignaciones.stream()
                .filter(a -> "PROXIMA A FINALIZAR".equals(
                        a.getEstadoActual()
                ))
                .count();

        // Clientes diferentes con rutinas vigentes

        long clientesConRutinaVigente = asignaciones.stream()
                .filter(ClienteRutina::isVigente)
                .filter(a -> a.getCliente() != null)
                .map(a -> a.getCliente().getIdCliente())
                .distinct()
                .count();

        model.addAttribute(
                "totalRutinasAsignadas",
                totalRutinasAsignadas
        );

        model.addAttribute("rutinasVigentes", rutinasVigentes);
        model.addAttribute("rutinasPendientes", rutinasPendientes);
        model.addAttribute("rutinasFinalizadas", rutinasFinalizadas);
        model.addAttribute("rutinasCanceladas", rutinasCanceladas);

        model.addAttribute(
                "rutinasProximasAFinalizar",
                rutinasProximasAFinalizar
        );

        model.addAttribute(
                "clientesConRutinaVigente",
                clientesConRutinaVigente
        );

        // ==========================================
        // 9. BUSCAR PRÓXIMA CLASE PROGRAMADA
        // ==========================================

        LocalDateTime ahora = LocalDateTime.now();

        Optional<Clase> proximaClase = clases.stream()
                .filter(c -> "PROGRAMADA".equals(c.getEstado()))
                .filter(c -> c.getFecha() != null)
                .filter(c -> c.getHoraInicio() != null)
                .filter(c -> {

                    LocalDateTime inicioClase =
                            LocalDateTime.of(
                                    c.getFecha(),
                                    c.getHoraInicio()
                            );

                    return inicioClase.isAfter(ahora);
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
        // 10. CARGAR DASHBOARD
        // ==========================================

        return "entrenador/dashboard";
    }
}