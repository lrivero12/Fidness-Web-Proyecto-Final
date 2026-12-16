package com.fidness.web.controller;

import com.fidness.web.domain.ClienteMembresia;
import com.fidness.web.repository.ClienteRepository;
import com.fidness.web.service.MembresiaService;
import com.fidness.web.service.ClienteMembresiaService;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/membresias/asignaciones")
public class ClienteMembresiaController {

    private final ClienteMembresiaService clienteMembresiaService;
    private final MembresiaService membresiaService;
    private final ClienteRepository clienteRepository;

    public ClienteMembresiaController(
            ClienteMembresiaService clienteMembresiaService,
            MembresiaService membresiaService,
            ClienteRepository clienteRepository) {

        this.clienteMembresiaService = clienteMembresiaService;
        this.membresiaService = membresiaService;
        this.clienteRepository = clienteRepository;
    }

    // ==========================================
    // 1. LISTAR ASIGNACIONES DE MEMBRESIAS
    // ==========================================

    @GetMapping
    public String listarAsignaciones(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String nombre,
            Model model) {

        List<ClienteMembresia> asignaciones =
                clienteMembresiaService.listarTodas();

        // Filtrar por estado actual de la membresia

        if (estado != null && !estado.isBlank()) {

            asignaciones = asignaciones.stream()
                    .filter(a -> a.getEstadoActual()
                            .equalsIgnoreCase(estado))
                    .toList();
        }

        // Buscar por nombre o apellidos del cliente

        if (nombre != null && !nombre.isBlank()) {

            String texto = nombre.trim()
                    .toLowerCase(Locale.ROOT);

            asignaciones = asignaciones.stream()
                    .filter(a -> {

                        var usuario = a.getCliente()
                                .getUsuario();

                        String nombreCompleto =
                                usuario.getNombre()
                                + " "
                                + usuario.getApellidos();

                        return nombreCompleto
                                .toLowerCase(Locale.ROOT)
                                .contains(texto);
                    })
                    .toList();
        }

        model.addAttribute("asignaciones", asignaciones);
        model.addAttribute("estado", estado);
        model.addAttribute("nombre", nombre);

        model.addAttribute(
                "totalAsignaciones",
                clienteMembresiaService.contarTodas()
        );

        model.addAttribute(
                "totalVigentes",
                clienteMembresiaService.contarVigentes()
        );

        model.addAttribute(
                "totalProximasAVencer",
                clienteMembresiaService.contarProximasAVencer()
        );

        model.addAttribute(
                "totalVencidas",
                clienteMembresiaService.contarVencidas()
        );

        return "admin/membresias/asignaciones";
    }

    // ==========================================
    // 2. MOSTRAR FORMULARIO DE ASIGNACION
    // ==========================================

    @GetMapping("/nueva")
    public String nuevaAsignacion(
            @RequestParam(required = false) Integer idCliente,
            @RequestParam(required = false) Integer idMembresia,
            Model model) {

        cargarFormulario(
                model,
                idCliente,
                idMembresia,
                LocalDate.now()
        );

        return "admin/membresias/asignar";
    }

    // ==========================================
    // 3. GUARDAR ASIGNACION
    // ==========================================

    @PostMapping("/guardar")
    public String guardarAsignacion(
            @RequestParam(required = false) Integer idCliente,
            @RequestParam(required = false) Integer idMembresia,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            clienteMembresiaService.asignarMembresia(
                    idCliente,
                    idMembresia,
                    fechaInicio
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Membresía asignada correctamente al cliente."
            );

            return "redirect:/admin/membresias/asignaciones";

        } catch (IllegalArgumentException ex) {

            model.addAttribute(
                    "error",
                    ex.getMessage()
            );

            cargarFormulario(
                    model,
                    idCliente,
                    idMembresia,
                    fechaInicio
            );

            return "admin/membresias/asignar";
        }
    }

    // ==========================================
    // 4. CANCELAR MEMBRESIA ASIGNADA
    // ==========================================

    @PostMapping("/cancelar/{id}")
    public String cancelarAsignacion(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {

            clienteMembresiaService.cancelar(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La membresía fue cancelada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );
        }

        return "redirect:/admin/membresias/asignaciones";
    }

    // ==========================================
    // 5. CONSULTAR HISTORIAL DE UN CLIENTE
    // ==========================================

    @GetMapping("/cliente/{idCliente}")
    public String historialCliente(
            @PathVariable Integer idCliente,
            Model model,
            RedirectAttributes redirectAttributes) {

        var cliente = clienteRepository
                .findById(idCliente)
                .orElse(null);

        if (cliente == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El cliente solicitado no existe."
            );

            return "redirect:/admin/membresias/asignaciones";
        }

        model.addAttribute("cliente", cliente);

        model.addAttribute(
                "asignaciones",
                clienteMembresiaService.listarPorCliente(
                        idCliente
                )
        );

        model.addAttribute(
                "membresiaVigente",
                clienteMembresiaService.obtenerVigente(
                        idCliente
                ).orElse(null)
        );

        return "admin/membresias/historial";
    }

    // ==========================================
    // 6. CARGAR DATOS DEL FORMULARIO
    // ==========================================

    private void cargarFormulario(
            Model model,
            Integer idCliente,
            Integer idMembresia,
            LocalDate fechaInicio) {

        // Mostrar solamente clientes activos

        model.addAttribute(
                "clientes",
                clienteRepository.findAll()
                        .stream()
                        .filter(c -> c.getUsuario() != null)
                        .filter(c -> Boolean.TRUE.equals(
                                c.getUsuario().getEstado()
                        ))
                        .toList()
        );

        // Mostrar solamente planes activos

        model.addAttribute(
                "membresias",
                membresiaService.listarActivas()
        );

        model.addAttribute(
                "idCliente",
                idCliente
        );

        model.addAttribute(
                "idMembresia",
                idMembresia
        );

        model.addAttribute(
                "fechaInicio",
                fechaInicio
        );

        model.addAttribute(
                "titulo",
                "Asignar membresía"
        );
    }
}