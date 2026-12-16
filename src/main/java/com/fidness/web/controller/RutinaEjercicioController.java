package com.fidness.web.controller;

import com.fidness.web.domain.Entrenador;
import com.fidness.web.domain.Rutina;
import com.fidness.web.domain.RutinaEjercicio;

import com.fidness.web.service.RutinaService;
import com.fidness.web.service.RutinaEjercicioService;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.util.stream.IntStream;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenador/rutinas/{idRutina}/ejercicios")
public class RutinaEjercicioController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final RutinaService rutinaService;

    private final RutinaEjercicioService
            rutinaEjercicioService;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public RutinaEjercicioController(
            RutinaService rutinaService,
            RutinaEjercicioService rutinaEjercicioService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.rutinaService = rutinaService;

        this.rutinaEjercicioService =
                rutinaEjercicioService;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. LISTAR EJERCICIOS
    // ==========================================

    @GetMapping
    public String listar(

            @PathVariable("idRutina")
            Integer idRutina,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        try {

            obtenerRutinaAutorizada(
                    idRutina,
                    entrenador.getIdEntrenador()
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + idRutina;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible."
            );

            return "redirect:/entrenador/rutinas";
        }
    }

    // ==========================================
    // 4. FORMULARIO NUEVO EJERCICIO
    // ==========================================

    @GetMapping("/nuevo")
    public String nuevo(

            @PathVariable("idRutina")
            Integer idRutina,

            @RequestParam(defaultValue = "1")
            Integer dia,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        Rutina rutina;

        // ==========================================
        // 4.1. VALIDAR PROPIEDAD
        // ==========================================

        try {

            rutina = obtenerRutinaAutorizada(
                    idRutina,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible."
            );

            return "redirect:/entrenador/rutinas";
        }

        // ==========================================
        // 4.2. VALIDAR EDICION Y DIA
        // ==========================================

        try {

            rutinaService.verificarEditable(idRutina);

            verificarDia(
                    rutina,
                    dia
            );

            RutinaEjercicio registro =
                    new RutinaEjercicio();

            registro.setRutina(rutina);
            registro.setDia(dia);
            registro.setSeries(3);
            registro.setRepeticiones("10-12");
            registro.setDescansoSegundos(60);

            // Orden automatico.

            registro.setOrden(null);

            cargarFormulario(
                    model,
                    entrenador,
                    rutina,
                    registro,
                    null
            );

            return "entrenador/rutinas/ejercicio-formulario";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + idRutina;
        }
    }

    // ==========================================
    // 5. GUARDAR EJERCICIO
    // ==========================================

    @PostMapping("/guardar")
    public String guardar(

            @PathVariable("idRutina")
            Integer idRutina,

            @RequestParam(required = false)
            Integer idRutinaEjercicio,

            @RequestParam(required = false)
            Integer idEjercicio,

            @RequestParam(required = false)
            Integer dia,

            @RequestParam(required = false)
            Integer orden,

            @RequestParam(required = false)
            Integer series,

            @RequestParam(required = false)
            String repeticiones,

            @RequestParam(required = false)
            Integer descansoSegundos,

            @RequestParam(required = false)
            String observaciones,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        // ==========================================
        // 5.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        Rutina rutina;

        // ==========================================
        // 5.2. VALIDAR PROPIEDAD DE LA RUTINA
        // ==========================================

        try {

            rutina = obtenerRutinaAutorizada(
                    idRutina,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible "
                    + "o no tienes autorización para modificarla."
            );

            return "redirect:/entrenador/rutinas";
        }

        // ==========================================
        // 5.3. VALIDAR QUE SEA EDITABLE
        // ==========================================

        try {

            rutinaService.verificarEditable(idRutina);

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + idRutina;
        }

        // ==========================================
        // 5.4. VALIDAR EJERCICIO EXISTENTE
        // ==========================================

        if (idRutinaEjercicio != null) {

            try {

                obtenerEjercicioAutorizado(
                        idRutina,
                        idRutinaEjercicio,
                        idEntrenador
                );

            } catch (IllegalArgumentException e) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "El ejercicio solicitado no está disponible "
                        + "o no pertenece a esta rutina."
                );

                return "redirect:/entrenador/rutinas/detalle/"
                        + idRutina;
            }
        }

        // ==========================================
        // 5.5. VALIDAR Y GUARDAR
        // ==========================================

        try {

            verificarDia(
                    rutina,
                    dia
            );

            if (idEjercicio == null || idEjercicio <= 0) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un ejercicio válido."
                );
            }

            if (orden != null && orden <= 0) {

                throw new IllegalArgumentException(
                        "El orden debe ser mayor que cero."
                );
            }

            if (series == null || series <= 0) {

                throw new IllegalArgumentException(
                        "La cantidad de series debe ser mayor que cero."
                );
            }

            if (repeticiones == null
                    || repeticiones.isBlank()) {

                throw new IllegalArgumentException(
                        "Debes indicar las repeticiones."
                );
            }

            if (repeticiones.trim().length() > 30) {

                throw new IllegalArgumentException(
                        "Las repeticiones no pueden superar "
                        + "los 30 caracteres."
                );
            }

            if (descansoSegundos == null
                    || descansoSegundos < 0) {

                throw new IllegalArgumentException(
                        "El descanso no puede ser negativo."
                );
            }

            // La capa de servicios conserva las
            // validaciones adicionales de negocio.

            rutinaEjercicioService.guardar(
                    idRutina,
                    idEntrenador,
                    idRutinaEjercicio,
                    idEjercicio,
                    dia,
                    orden,
                    series,
                    repeticiones.trim(),
                    descansoSegundos,
                    observaciones == null
                            ? null
                            : observaciones.trim()
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    idRutinaEjercicio == null
                            ? "Ejercicio agregado correctamente."
                            : "Ejercicio actualizado correctamente."
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + idRutina;

        } catch (IllegalArgumentException e) {

            // ==========================================
            // 5.6. CONSERVAR DATOS DEL FORMULARIO
            // ==========================================

            RutinaEjercicio registro =
                    new RutinaEjercicio();

            registro.setIdRutinaEjercicio(
                    idRutinaEjercicio
            );

            registro.setRutina(rutina);
            registro.setDia(dia);
            registro.setOrden(orden);
            registro.setSeries(series);
            registro.setRepeticiones(repeticiones);

            registro.setDescansoSegundos(
                    descansoSegundos
            );

            registro.setObservaciones(
                    observaciones
            );

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            cargarFormulario(
                    model,
                    entrenador,
                    rutina,
                    registro,
                    idEjercicio
            );

            return "entrenador/rutinas/ejercicio-formulario";
        }
    }

    // ==========================================
    // 6. EDITAR EJERCICIO
    // ==========================================

    @GetMapping("/editar/{idRutinaEjercicio}")
    public String editar(

            @PathVariable("idRutina")
            Integer idRutina,

            @PathVariable("idRutinaEjercicio")
            Integer idRutinaEjercicio,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        Rutina rutina;

        // ==========================================
        // 6.1. VALIDAR RUTINA
        // ==========================================

        try {

            rutina = obtenerRutinaAutorizada(
                    idRutina,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible."
            );

            return "redirect:/entrenador/rutinas";
        }

        // ==========================================
        // 6.2. VALIDAR EJERCICIO Y EDICION
        // ==========================================

        try {

            rutinaService.verificarEditable(idRutina);

            RutinaEjercicio registro =
                    obtenerEjercicioAutorizado(
                            idRutina,
                            idRutinaEjercicio,
                            idEntrenador
                    );

            cargarFormulario(
                    model,
                    entrenador,
                    rutina,
                    registro,
                    registro.getEjercicio().getIdEjercicio()
            );

            return "entrenador/rutinas/ejercicio-formulario";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + idRutina;
        }
    }

    // ==========================================
    // 7. ELIMINAR EJERCICIO
    // ==========================================

    @PostMapping("/eliminar/{idRutinaEjercicio}")
    public String eliminar(

            @PathVariable("idRutina")
            Integer idRutina,

            @PathVariable("idRutinaEjercicio")
            Integer idRutinaEjercicio,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 7.1. VALIDAR PROPIEDAD DE LA RUTINA
        // ==========================================

        try {

            obtenerRutinaAutorizada(
                    idRutina,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible."
            );

            return "redirect:/entrenador/rutinas";
        }

        // ==========================================
        // 7.2. VALIDAR Y ELIMINAR
        // ==========================================

        try {

            rutinaService.verificarEditable(idRutina);

            obtenerEjercicioAutorizado(
                    idRutina,
                    idRutinaEjercicio,
                    idEntrenador
            );

            rutinaEjercicioService.eliminar(
                    idRutina,
                    idRutinaEjercicio,
                    idEntrenador
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Ejercicio eliminado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/entrenador/rutinas/detalle/"
                + idRutina;
    }

    // ==========================================
    // 8. OBTENER RUTINA AUTORIZADA
    // ==========================================

    private Rutina obtenerRutinaAutorizada(
            Integer idRutina,
            Integer idEntrenador) {

        if (idRutina == null || idRutina <= 0
                || idEntrenador == null) {

            throw new IllegalArgumentException(
                    "Rutina no disponible."
            );
        }

        Rutina rutina;

        try {

            rutina = rutinaService.obtenerPorId(
                    idRutina,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Rutina no disponible."
            );
        }

        if (rutina == null
                || rutina.getEntrenador() == null
                || !idEntrenador.equals(
                        rutina.getEntrenador()
                                .getIdEntrenador()
                )) {

            throw new IllegalArgumentException(
                    "Rutina no disponible."
            );
        }

        return rutina;
    }

    // ==========================================
    // 9. OBTENER EJERCICIO AUTORIZADO
    // ==========================================

    private RutinaEjercicio obtenerEjercicioAutorizado(
            Integer idRutina,
            Integer idRutinaEjercicio,
            Integer idEntrenador) {

        if (idRutina == null || idRutina <= 0
                || idRutinaEjercicio == null
                || idRutinaEjercicio <= 0
                || idEntrenador == null) {

            throw new IllegalArgumentException(
                    "Ejercicio no disponible."
            );
        }

        RutinaEjercicio registro;

        try {

            registro = rutinaEjercicioService.obtenerPorId(
                    idRutinaEjercicio,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Ejercicio no disponible."
            );
        }

        // ==========================================
        // 9.1. VALIDAR EXISTENCIA
        // ==========================================

        if (registro == null
                || registro.getRutina() == null
                || registro.getEjercicio() == null) {

            throw new IllegalArgumentException(
                    "Ejercicio no disponible."
            );
        }

        // ==========================================
        // 9.2. VALIDAR RUTINA DEL EJERCICIO
        // ==========================================

        if (!idRutina.equals(
                registro.getRutina().getIdRutina()
        )) {

            throw new IllegalArgumentException(
                    "El ejercicio no pertenece a esta rutina."
            );
        }

        // ==========================================
        // 9.3. VALIDAR PROPIETARIO
        // ==========================================

        if (registro.getRutina().getEntrenador() == null
                || !idEntrenador.equals(
                        registro.getRutina()
                                .getEntrenador()
                                .getIdEntrenador()
                )) {

            throw new IllegalArgumentException(
                    "Ejercicio no disponible."
            );
        }

        return registro;
    }

    // ==========================================
    // 10. VALIDAR DIA DE ENTRENAMIENTO
    // ==========================================

    private void verificarDia(
            Rutina rutina,
            Integer dia) {

        if (rutina == null
                || rutina.getDiasSemana() == null
                || dia == null
                || dia < 1
                || dia > rutina.getDiasSemana()) {

            throw new IllegalArgumentException(
                    "El día seleccionado no es válido."
            );
        }
    }

    // ==========================================
    // 11. CARGAR DATOS DEL FORMULARIO
    // ==========================================

    private void cargarFormulario(
            Model model,
            Entrenador entrenador,
            Rutina rutina,
            RutinaEjercicio registro,
            Integer idEjercicio) {

        boolean editando =
                registro.getIdRutinaEjercicio() != null;

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "rutina",
                rutina
        );

        model.addAttribute(
                "registro",
                registro
        );

        model.addAttribute(
                "idEjercicio",
                idEjercicio
        );

        model.addAttribute(
                "editando",
                editando
        );

        model.addAttribute(
                "ejerciciosDisponibles",
                rutinaEjercicioService.listarEjerciciosActivos()
        );

        model.addAttribute(
                "dias",
                IntStream.rangeClosed(
                        1,
                        rutina.getDiasSemana()
                ).boxed().toList()
        );

        model.addAttribute(
                "titulo",
                editando
                        ? "Editar ejercicio"
                        : "Agregar ejercicio"
        );
    }
}