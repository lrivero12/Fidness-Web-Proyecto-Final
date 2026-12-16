package com.fidness.web.controller;

import com.fidness.web.domain.Cliente;

import com.fidness.web.service.ReservaService;
import com.fidness.web.service.UsuarioAutenticadoService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cliente/reservas")
public class ReservaClienteController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final ReservaService reservaService;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public ReservaClienteController(
            ReservaService reservaService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.reservaService = reservaService;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. MOSTRAR CLASES DISPONIBLES
    // ==========================================

    @GetMapping("/disponibles")
    public String clasesDisponibles(
            Authentication authentication,
            Model model) {

        // Validar identidad, rol y estado del cliente.

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        // Consultar clases disponibles.

        model.addAttribute(
                "clases",
                reservaService.listarClasesDisponibles()
        );

        model.addAttribute(
                "nombreCliente",
                cliente.getUsuario().getNombre()
        );

        model.addAttribute(
                "cliente",
                cliente
        );

        model.addAttribute(
                "titulo",
                "Clases disponibles"
        );

        return "cliente/reservas/disponibles";
    }

    // ==========================================
    // 4. REGISTRAR UNA RESERVA
    // ==========================================

    @PostMapping("/registrar/{idClase}")
    public String registrarReserva(
            @PathVariable("idClase") Integer idClase,
            Authentication authentication,
            RedirectAttributes ra) {

        // Obtener exclusivamente el cliente autenticado.

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Integer idCliente = cliente.getIdCliente();

        try {

            // Validar identificador de la clase.

            if (idClase == null || idClase <= 0) {

                throw new IllegalArgumentException(
                        "La clase seleccionada no es válida."
                );
            }

            // Registrar la reserva utilizando el
            // identificador del cliente autenticado.

            reservaService.registrarReserva(
                    idCliente,
                    idClase
            );

            ra.addFlashAttribute(
                    "mensaje",
                    "Reserva solicitada correctamente. "
                    + "Está pendiente de confirmación."
            );

            return "redirect:/cliente/reservas/mis-reservas";

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    ex.getMessage()
            );

            return "redirect:/cliente/reservas/disponibles";
        }
    }

    // ==========================================
    // 5. MOSTRAR MIS RESERVAS
    // ==========================================

    @GetMapping("/mis-reservas")
    public String misReservas(
            Authentication authentication,
            Model model) {

        // Validar cliente autenticado.

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Integer idCliente = cliente.getIdCliente();

        // Consultar exclusivamente las reservas
        // correspondientes al cliente autenticado.

        model.addAttribute(
                "reservas",
                reservaService.listarReservasCliente(
                        idCliente
                )
        );

        model.addAttribute(
                "nombreCliente",
                cliente.getUsuario().getNombre()
        );

        model.addAttribute(
                "cliente",
                cliente
        );

        model.addAttribute(
                "titulo",
                "Mis reservas"
        );

        return "cliente/reservas/mis-reservas";
    }

    // ==========================================
    // 6. CANCELAR UNA RESERVA
    // ==========================================

    @PostMapping("/cancelar/{idReserva}")
    public String cancelarReserva(
            @PathVariable("idReserva") Integer idReserva,
            Authentication authentication,
            RedirectAttributes ra) {

        // Validar identidad, rol y estado del cliente.

        Cliente cliente = usuarioAutenticadoService
                .obtenerCliente(authentication);

        Integer idCliente = cliente.getIdCliente();

        try {

            // Validar identificador de la reserva.

            if (idReserva == null || idReserva <= 0) {

                throw new IllegalArgumentException(
                        "La reserva seleccionada no es válida."
                );
            }

            // La capa de servicios debe verificar
            // que la reserva pertenezca al cliente
            // autenticado antes de cancelarla.

            reservaService.cancelarReservaCliente(
                    idReserva,
                    idCliente
            );

            ra.addFlashAttribute(
                    "mensaje",
                    "Reserva cancelada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "No fue posible cancelar la reserva. "
                    + "Verifica que esté disponible y que "
                    + "pertenezca a tu cuenta."
            );
        }

        return "redirect:/cliente/reservas/mis-reservas";
    }
}