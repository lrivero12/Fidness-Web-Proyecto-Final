package com.fidness.web.controller;

import com.fidness.web.domain.Categoria;
import com.fidness.web.domain.Ejercicio;
import com.fidness.web.service.EjercicioService;

import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenador/ejercicios")
public class EntrenadorEjercicioController {

    private final EjercicioService ejercicioService;

    public EntrenadorEjercicioController(
            EjercicioService ejercicioService) {

        this.ejercicioService = ejercicioService;
    }

    // ==========================================
    // 1. LISTAR EJERCICIOS Y APLICAR FILTROS
    // ==========================================

    @GetMapping
    public String listarEjercicios(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String nivel,
            @RequestParam(required = false) Boolean estado,
            Model model) {

        List<Ejercicio> ejercicios =
                ejercicioService.buscarConFiltros(
                        nombre,
                        idCategoria,
                        nivel,
                        estado
                );

        model.addAttribute(
                "ejercicios",
                ejercicios
        );

        model.addAttribute(
                "categorias",
                ejercicioService.listarCategorias()
        );

        model.addAttribute(
                "niveles",
                obtenerNiveles()
        );

        // ======================================
        // INDICADORES ESTADISTICOS
        // ======================================

        model.addAttribute(
                "totalEjercicios",
                ejercicioService.contarTodos()
        );

        model.addAttribute(
                "totalActivos",
                ejercicioService.contarActivos()
        );

        model.addAttribute(
                "totalInactivos",
                ejercicioService.contarInactivos()
        );

        model.addAttribute(
                "totalCategoriasActivas",
                ejercicioService.contarCategoriasActivas()
        );

        model.addAttribute(
                "totalResultados",
                ejercicios.size()
        );

        // ======================================
        // CONSERVAR FILTROS SELECCIONADOS
        // ======================================

        model.addAttribute("nombre", nombre);
        model.addAttribute("idCategoria", idCategoria);
        model.addAttribute("nivel", nivel);
        model.addAttribute("estado", estado);

        model.addAttribute(
                "titulo",
                "Gestión de ejercicios"
        );

        return "entrenador/ejercicios/listar";
    }

    // ==========================================
    // 2. MOSTRAR FORMULARIO DE REGISTRO
    // ==========================================

    @GetMapping("/nuevo")
    public String nuevoEjercicio(Model model) {

        Ejercicio ejercicio = new Ejercicio();

        ejercicio.setCategoria(new Categoria());
        ejercicio.setEstado(true);

        model.addAttribute(
                "ejercicio",
                ejercicio
        );

        cargarFormulario(
                model,
                ejercicio,
                false
        );

        return "entrenador/ejercicios/formulario";
    }

    // ==========================================
    // 3. MOSTRAR FORMULARIO DE EDICION
    // ==========================================

    @GetMapping("/editar/{id}")
    public String editarEjercicio(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            Ejercicio ejercicio =
                    ejercicioService.obtenerPorId(id);

            model.addAttribute(
                    "ejercicio",
                    ejercicio
            );

            cargarFormulario(
                    model,
                    ejercicio,
                    true
            );

            return "entrenador/ejercicios/formulario";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );

            return "redirect:/entrenador/ejercicios";
        }
    }

    // ==========================================
    // 4. REGISTRAR O ACTUALIZAR EJERCICIO
    // ==========================================

    @PostMapping("/guardar")
    public String guardarEjercicio(
            @Valid
            @ModelAttribute("ejercicio") Ejercicio datos,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean editando =
                datos.getIdEjercicio() != null;

        // ======================================
        // VALIDAR FORMULARIO
        // ======================================

        if (bindingResult.hasErrors()) {

            cargarFormulario(
                    model,
                    datos,
                    editando
            );

            model.addAttribute(
                    "mensajeError",
                    "Revisa los campos del formulario."
            );

            return "entrenador/ejercicios/formulario";
        }

        try {

            // Reutilizar el servicio compartido

            ejercicioService.guardar(datos);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    editando
                            ? "Ejercicio actualizado correctamente."
                            : "Ejercicio registrado correctamente."
            );

            return "redirect:/entrenador/ejercicios";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "mensajeError",
                    e.getMessage()
            );

            cargarFormulario(
                    model,
                    datos,
                    editando
            );

            return "entrenador/ejercicios/formulario";
        }
    }

    // ==========================================
    // 5. ACTIVAR O DESACTIVAR EJERCICIO
    // ==========================================

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {

        try {

            Ejercicio ejercicio =
                    ejercicioService.cambiarEstado(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    Boolean.TRUE.equals(
                            ejercicio.getEstado()
                    )
                            ? "Ejercicio activado correctamente."
                            : "Ejercicio desactivado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/entrenador/ejercicios";
    }

    // ==========================================
    // 6. CARGAR DATOS DEL FORMULARIO
    // ==========================================

    private void cargarFormulario(
            Model model,
            Ejercicio ejercicio,
            boolean editando) {

        model.addAttribute(
                "titulo",
                editando
                        ? "Editar ejercicio"
                        : "Nuevo ejercicio"
        );

        model.addAttribute(
                "editando",
                editando
        );

        // Obtener la categoria original

        Integer idCategoriaActual = null;

        if (editando) {

            idCategoriaActual = ejercicioService
                    .buscarPorId(ejercicio.getIdEjercicio())
                    .map(Ejercicio::getCategoria)
                    .map(Categoria::getIdCategoria)
                    .orElse(null);
        }

        // ======================================
        // CATEGORIAS DISPONIBLES
        // ======================================

        List<Categoria> categorias;

        if (editando) {

            categorias = ejercicioService
                    .listarCategoriasParaEdicion(
                            idCategoriaActual
                    );

        } else {

            categorias = ejercicioService
                    .listarCategoriasActivas();
        }

        model.addAttribute(
                "categorias",
                categorias
        );

        model.addAttribute(
                "niveles",
                obtenerNiveles()
        );
    }

    // ==========================================
    // 7. OBTENER NIVELES DISPONIBLES
    // ==========================================

    private List<String> obtenerNiveles() {

        List<String> niveles = new ArrayList<>(
                List.of(
                        "PRINCIPIANTE",
                        "INTERMEDIO",
                        "AVANZADO"
                )
        );

        // Mantener compatibilidad con los niveles
        // existentes en la base de datos

        for (String nivel :
                ejercicioService.listarNivelesDisponibles()) {

            if (nivel != null
                    && !nivel.isBlank()
                    && !niveles.contains(nivel)) {

                niveles.add(nivel);
            }
        }

        return niveles;
    }
}