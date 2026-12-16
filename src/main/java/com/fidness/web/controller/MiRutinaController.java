package com.fidness.web.controller;

import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.ClienteRutina;
import com.fidness.web.domain.RutinaEjercicio;

import com.fidness.web.service.ClienteRutinaService;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente/rutina")
public class MiRutinaController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    private final ClienteRutinaService
            clienteRutinaService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public MiRutinaController(
            UsuarioAutenticadoService usuarioAutenticadoService,
            ClienteRutinaService clienteRutinaService) {

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;

        this.clienteRutinaService =
                clienteRutinaService;
    }

    // ==========================================
    // 3. CONSULTAR MI RUTINA
    // ==========================================

    @GetMapping
    public String mostrarRutina(
            Authentication authentication,
            Model model) {

        // ==========================================
        // 3.1. VALIDAR CLIENTE AUTENTICADO
        // ==========================================

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Integer idCliente =
                cliente.getIdCliente();

        // ==========================================
        // 3.2. CONSULTAR RUTINA VIGENTE
        // ==========================================

        ClienteRutina rutinaVigente =
                clienteRutinaService.obtenerVigente(
                        idCliente
                ).orElse(null);

        // ==========================================
        // 3.3. CONSULTAR HISTORIAL Y PENDIENTES
        // ==========================================

        List<ClienteRutina> historial =
                clienteRutinaService.listarPorCliente(
                        idCliente
                );

        List<ClienteRutina> pendientes =
                clienteRutinaService.listarPendientes(
                        idCliente
                );

        // ==========================================
        // 3.4. ORGANIZAR EJERCICIOS
        // ==========================================

        Map<Integer, List<RutinaEjercicio>> ejerciciosPorDia =
                new LinkedHashMap<>();

        long totalEjercicios = 0;
        long totalSeries = 0;

        if (rutinaVigente != null) {

            List<RutinaEjercicio> ejercicios =
                    clienteRutinaService.listarEjerciciosCliente(
                            rutinaVigente.getIdClienteRutina(),
                            idCliente
                    );

            ejerciciosPorDia = agruparEjercicios(
                    rutinaVigente,
                    ejercicios
            );

            totalEjercicios = ejercicios.size();

            totalSeries = ejercicios.stream()
                    .mapToLong(RutinaEjercicio::getSeries)
                    .sum();
        }

        // ==========================================
        // 3.5. CALCULAR ESTADISTICAS
        // ==========================================

        long totalFinalizadas = historial.stream()
                .filter(a ->
                        "FINALIZADA".equals(
                                a.getEstadoActual()
                        )
                )
                .count();

        long totalCanceladas = historial.stream()
                .filter(a ->
                        "CANCELADA".equals(
                                a.getEstadoActual()
                        )
                )
                .count();

        String nombreCompleto =
                cliente.getUsuario().getNombre()
                + " "
                + cliente.getUsuario().getApellidos();

        // ==========================================
        // 3.6. ENVIAR INFORMACION A LA VISTA
        // ==========================================

        model.addAttribute(
                "cliente",
                cliente
        );

        model.addAttribute(
                "nombreCompleto",
                nombreCompleto
        );

        model.addAttribute(
                "rutinaVigente",
                rutinaVigente
        );

        model.addAttribute(
                "historial",
                historial
        );

        model.addAttribute(
                "pendientes",
                pendientes
        );

        model.addAttribute(
                "ejerciciosPorDia",
                ejerciciosPorDia
        );

        model.addAttribute(
                "totalEjercicios",
                totalEjercicios
        );

        model.addAttribute(
                "totalSeries",
                totalSeries
        );

        model.addAttribute(
                "totalRutinas",
                historial.size()
        );

        model.addAttribute(
                "totalPendientes",
                pendientes.size()
        );

        model.addAttribute(
                "totalFinalizadas",
                totalFinalizadas
        );

        model.addAttribute(
                "totalCanceladas",
                totalCanceladas
        );

        model.addAttribute(
                "diasRestantes",
                rutinaVigente == null
                        ? 0
                        : rutinaVigente.getDiasRestantes()
        );

        model.addAttribute(
                "porcentajeProgreso",
                rutinaVigente == null
                        ? 0
                        : rutinaVigente.getPorcentajeProgreso()
        );

        model.addAttribute(
                "semanaActual",
                rutinaVigente == null
                        ? 0
                        : rutinaVigente.getSemanaActual()
        );

        model.addAttribute(
                "proximaAFinalizar",
                rutinaVigente != null
                && rutinaVigente.getDiasRestantes() <= 7
        );

        model.addAttribute(
                "titulo",
                "Mi rutina"
        );

        return "cliente/rutina";
    }

    // ==========================================
    // 4. CONSULTAR DETALLE DE UNA ASIGNACION
    // ==========================================

    @GetMapping("/detalle/{id}")
    public String detalle(
            @PathVariable Integer id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        // ==========================================
        // 4.1. VALIDAR CLIENTE AUTENTICADO
        // ==========================================

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Integer idCliente =
                cliente.getIdCliente();

        try {

            // ==========================================
            // 4.2. CONSULTAR ASIGNACION DEL CLIENTE
            // ==========================================

            ClienteRutina asignacion =
                    clienteRutinaService.obtenerPorCliente(
                            id,
                            idCliente
                    );

            // ==========================================
            // 4.3. VERIFICAR PROPIEDAD DEL REGISTRO
            // ==========================================

            if (asignacion == null
                    || asignacion.getCliente() == null
                    || !idCliente.equals(
                            asignacion.getCliente().getIdCliente()
                    )) {

                throw new IllegalArgumentException(
                        "Asignación no disponible."
                );
            }

            // ==========================================
            // 4.4. CONSULTAR EJERCICIOS AUTORIZADOS
            // ==========================================

            List<RutinaEjercicio> ejercicios =
                    clienteRutinaService.listarEjerciciosCliente(
                            id,
                            idCliente
                    );

            // ==========================================
            // 4.5. ENVIAR INFORMACION A LA VISTA
            // ==========================================

            model.addAttribute(
                    "cliente",
                    cliente
            );

            model.addAttribute(
                    "asignacion",
                    asignacion
            );

            model.addAttribute(
                    "rutina",
                    asignacion.getRutina()
            );

            model.addAttribute(
                    "ejerciciosPorDia",
                    agruparEjercicios(
                            asignacion,
                            ejercicios
                    )
            );

            model.addAttribute(
                    "totalEjercicios",
                    ejercicios.size()
            );

            model.addAttribute(
                    "totalSeries",
                    ejercicios.stream()
                            .mapToLong(
                                    RutinaEjercicio::getSeries
                            )
                            .sum()
            );

            model.addAttribute(
                    "titulo",
                    "Detalle de mi rutina"
            );

            return "cliente/rutina-detalle";

        } catch (IllegalArgumentException e) {

            // Mensaje generico para evitar revelar
            // la existencia de asignaciones ajenas.

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La asignación solicitada no está disponible "
                    + "o no tienes autorización para consultarla."
            );

            return "redirect:/cliente/rutina";
        }
    }

    // ==========================================
    // 5. AGRUPAR EJERCICIOS POR DIA
    // ==========================================

    private Map<Integer, List<RutinaEjercicio>>
            agruparEjercicios(
                    ClienteRutina asignacion,
                    List<RutinaEjercicio> ejercicios) {

        Map<Integer, List<RutinaEjercicio>> resultado =
                new LinkedHashMap<>();

        for (int dia = 1;
                dia <= asignacion.getRutina().getDiasSemana();
                dia++) {

            resultado.put(
                    dia,
                    new ArrayList<>()
            );
        }

        for (RutinaEjercicio ejercicio : ejercicios) {

            resultado.computeIfAbsent(
                    ejercicio.getDia(),
                    clave -> new ArrayList<>()
            ).add(ejercicio);
        }

        return resultado;
    }
}