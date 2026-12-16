package com.fidness.web.controller;

import com.fidness.web.domain.Membresia;
import com.fidness.web.service.MembresiaService;
import com.fidness.web.service.ClienteMembresiaService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/membresias")
public class MembresiaController {

    private final MembresiaService membresiaService;
    private final ClienteMembresiaService clienteMembresiaService;

    public MembresiaController(
            MembresiaService membresiaService,
            ClienteMembresiaService clienteMembresiaService) {

        this.membresiaService = membresiaService;
        this.clienteMembresiaService = clienteMembresiaService;
    }

    // ==========================================
    // 1. LISTAR Y FILTRAR MEMBRESIAS
    // ==========================================

    @GetMapping
    public String listarMembresias(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Boolean estado,
            Model model) {

        model.addAttribute(
                "membresias",
                membresiaService.buscar(nombre, estado)
        );

        model.addAttribute("nombre", nombre);
        model.addAttribute("estado", estado);

        model.addAttribute(
                "totalMembresias",
                membresiaService.contarTodas()
        );

        model.addAttribute(
                "membresiasActivas",
                membresiaService.contarActivas()
        );

        model.addAttribute(
                "membresiasInactivas",
                membresiaService.contarInactivas()
        );

        model.addAttribute(
                "clientesConMembresia",
                clienteMembresiaService.contarVigentes()
        );

        return "admin/membresias/listar";
    }

    // ==========================================
    // 2. MOSTRAR FORMULARIO DE NUEVA MEMBRESIA
    // ==========================================

    @GetMapping("/nueva")
    public String nuevaMembresia(Model model) {

        Membresia membresia = new Membresia();

        membresia.setEstado(true);
        membresia.setDuracionDias(30);

        model.addAttribute("membresia", membresia);
        model.addAttribute("titulo", "Nueva membresía");

        return "admin/membresias/formulario";
    }

    // ==========================================
    // 3. GUARDAR MEMBRESIA NUEVA O EDITADA
    // ==========================================

    @PostMapping("/guardar")
    public String guardarMembresia(
            @Valid @ModelAttribute("membresia")
            Membresia membresia,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        String titulo = membresia.getIdMembresia() == null
                ? "Nueva membresía"
                : "Editar membresía";

        if (resultado.hasErrors()) {

            model.addAttribute("titulo", titulo);

            return "admin/membresias/formulario";
        }

        if (membresiaService.existeNombre(
                membresia.getNombre(),
                membresia.getIdMembresia())) {

            resultado.rejectValue(
                    "nombre",
                    "duplicado",
                    "Ya existe una membresía con ese nombre."
            );

            model.addAttribute("titulo", titulo);

            return "admin/membresias/formulario";
        }

        try {

            membresiaService.guardar(membresia);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Membresía guardada correctamente."
            );

            return "redirect:/admin/membresias";

        } catch (IllegalArgumentException ex) {

            model.addAttribute("error", ex.getMessage());
            model.addAttribute("titulo", titulo);

            return "admin/membresias/formulario";
        }
    }

    // ==========================================
    // 4. MOSTRAR FORMULARIO DE EDICION
    // ==========================================

    @GetMapping("/editar/{id}")
    public String editarMembresia(
            @PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Membresia membresia = membresiaService
                .buscarPorId(id)
                .orElse(null);

        if (membresia == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La membresía solicitada no existe."
            );

            return "redirect:/admin/membresias";
        }

        model.addAttribute("membresia", membresia);
        model.addAttribute("titulo", "Editar membresía");

        return "admin/membresias/formulario";
    }

    // ==========================================
    // 5. ACTIVAR O DESACTIVAR MEMBRESIA
    // ==========================================

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Integer id,
            RedirectAttributes redirectAttributes) {

        try {

            Membresia membresia =
                    membresiaService.cambiarEstado(id);

            String mensaje = Boolean.TRUE.equals(
                    membresia.getEstado())
                    ? "Membresía activada correctamente."
                    : "Membresía desactivada correctamente.";

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensaje
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    ex.getMessage()
            );
        }

        return "redirect:/admin/membresias";
    }
}