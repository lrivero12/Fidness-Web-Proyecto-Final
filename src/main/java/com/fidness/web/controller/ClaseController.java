package com.fidness.web.controller;

import com.fidness.web.domain.Clase;
import com.fidness.web.domain.Entrenador;

import com.fidness.web.service.ClaseService;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenador/clases")
public class ClaseController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final ClaseService claseService;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public ClaseController(
            ClaseService claseService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.claseService = claseService;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. LISTAR MIS CLASES
    // ==========================================

    @GetMapping
    public String listarClases(
            Authentication authentication,
            Model model) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        model.addAttribute(
                "clases",
                claseService.listarClases(idEntrenador)
        );

        model.addAttribute(
                "nombreEntrenador",
                entrenador.getUsuario().getNombre()
        );

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "titulo",
                "Mis clases"
        );

        return "entrenador/clases/listar";
    }

    // ==========================================
    // 4. FORMULARIO PARA NUEVA CLASE
    // ==========================================

    @GetMapping("/nueva")
    public String nuevaClase(
            Authentication authentication,
            Model model) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Clase clase = new Clase();

        clase.setEstado("PROGRAMADA");

        model.addAttribute(
                "clase",
                clase
        );

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "titulo",
                "Programar nueva clase"
        );

        return "entrenador/clases/formulario";
    }

    // ==========================================
    // 5. FORMULARIO PARA EDITAR CLASE
    // ==========================================

    @GetMapping("/editar/{id}")
    public String editarClase(
            @PathVariable("id") Integer id,
            Authentication authentication,
            Model model,
            RedirectAttributes ra) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        try {

            validarIdentificador(id);

            Clase clase = claseService.buscarClase(
                    id,
                    idEntrenador
            );

            // Verificar adicionalmente la propiedad
            // de la clase antes de mostrar sus datos.

            verificarPropiedad(
                    clase,
                    idEntrenador
            );

            // Solo se permite editar clases programadas.

            if (!"PROGRAMADA".equals(clase.getEstado())) {

                ra.addFlashAttribute(
                        "mensajeError",
                        "Solo se pueden editar clases programadas."
                );

                return "redirect:/entrenador/clases";
            }

            model.addAttribute(
                    "clase",
                    clase
            );

            model.addAttribute(
                    "entrenador",
                    entrenador
            );

            model.addAttribute(
                    "titulo",
                    "Editar clase"
            );

            return "entrenador/clases/formulario";

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "La clase solicitada no está disponible "
                    + "o no tienes autorización para consultarla."
            );

            return "redirect:/entrenador/clases";
        }
    }

    // ==========================================
    // 6. GUARDAR NUEVA CLASE
    // ==========================================

    @PostMapping("/guardar")
    public String guardarClase(

            Authentication authentication,

            @RequestParam String nombre,

            @RequestParam(required = false)
            String descripcion,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime horaInicio,

            @RequestParam Integer duracionMinutos,

            @RequestParam Integer capacidadMaxima,

            RedirectAttributes ra) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        try {

            // La clase se registra exclusivamente
            // a nombre del entrenador autenticado.

            claseService.registrarClase(
                    idEntrenador,
                    nombre,
                    descripcion,
                    fecha,
                    horaInicio,
                    duracionMinutos,
                    capacidadMaxima
            );

            ra.addFlashAttribute(
                    "mensaje",
                    "Clase programada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    ex.getMessage()
            );
        }

        return "redirect:/entrenador/clases";
    }

    // ==========================================
    // 7. ACTUALIZAR CLASE EXISTENTE
    // ==========================================

    @PostMapping("/actualizar/{id}")
    public String actualizarClase(

            @PathVariable("id") Integer id,

            Authentication authentication,

            @RequestParam String nombre,

            @RequestParam(required = false)
            String descripcion,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime horaInicio,

            @RequestParam Integer duracionMinutos,

            @RequestParam Integer capacidadMaxima,

            RedirectAttributes ra) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 7.1. VALIDAR IDENTIFICADOR Y PROPIEDAD
        // ==========================================

        try {

            validarIdentificador(id);

            Clase clase = claseService.buscarClase(
                    id,
                    idEntrenador
            );

            verificarPropiedad(
                    clase,
                    idEntrenador
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "La clase solicitada no está disponible "
                    + "o no tienes autorización para modificarla."
            );

            return "redirect:/entrenador/clases";
        }

        // ==========================================
        // 7.2. ACTUALIZAR CLASE AUTORIZADA
        // ==========================================

        try {

            claseService.actualizarClase(
                    id,
                    idEntrenador,
                    nombre,
                    descripcion,
                    fecha,
                    horaInicio,
                    duracionMinutos,
                    capacidadMaxima
            );

            ra.addFlashAttribute(
                    "mensaje",
                    "Clase actualizada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    ex.getMessage()
            );
        }

        return "redirect:/entrenador/clases";
    }

    // ==========================================
    // 8. CANCELAR CLASE
    // ==========================================

    @PostMapping("/cancelar/{id}")
    public String cancelarClase(
            @PathVariable("id") Integer id,
            Authentication authentication,
            RedirectAttributes ra) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 8.1. VALIDAR IDENTIFICADOR Y PROPIEDAD
        // ==========================================

        try {

            validarIdentificador(id);

            Clase clase = claseService.buscarClase(
                    id,
                    idEntrenador
            );

            verificarPropiedad(
                    clase,
                    idEntrenador
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    "La clase solicitada no está disponible "
                    + "o no tienes autorización para cancelarla."
            );

            return "redirect:/entrenador/clases";
        }

        // ==========================================
        // 8.2. CANCELAR CLASE AUTORIZADA
        // ==========================================

        try {

            claseService.cancelarClase(
                    id,
                    idEntrenador
            );

            ra.addFlashAttribute(
                    "mensaje",
                    "Clase cancelada correctamente."
            );

        } catch (IllegalArgumentException ex) {

            ra.addFlashAttribute(
                    "mensajeError",
                    ex.getMessage()
            );
        }

        return "redirect:/entrenador/clases";
    }

    // ==========================================
    // 9. CONSULTAR AGENDA SEMANAL
    // ==========================================

    @GetMapping("/agenda")
    public String consultarAgenda(

            Authentication authentication,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,

            Model model) {

        // ==========================================
        // 9.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 9.2. CALCULAR SEMANA SELECCIONADA
        // ==========================================

        LocalDate fechaReferencia =
                fecha == null ? LocalDate.now() : fecha;

        LocalDate inicioSemana =
                fechaReferencia.with(
                        TemporalAdjusters.previousOrSame(
                                DayOfWeek.MONDAY
                        )
                );

        LocalDate finSemana =
                inicioSemana.plusDays(6);

        // ==========================================
        // 9.3. CONSULTAR CLASES DEL ENTRENADOR
        // ==========================================

        model.addAttribute(
                "clases",
                claseService.consultarAgenda(
                        idEntrenador,
                        inicioSemana,
                        finSemana
                )
        );

        // ==========================================
        // 9.4. INFORMACION DE LA SEMANA
        // ==========================================

        model.addAttribute(
                "inicioSemana",
                inicioSemana
        );

        model.addAttribute(
                "finSemana",
                finSemana
        );

        model.addAttribute(
                "semanaAnterior",
                inicioSemana.minusWeeks(1)
        );

        model.addAttribute(
                "semanaSiguiente",
                inicioSemana.plusWeeks(1)
        );

        // ==========================================
        // 9.5. INFORMACION DEL ENTRENADOR
        // ==========================================

        model.addAttribute(
                "nombreEntrenador",
                entrenador.getUsuario().getNombre()
        );

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "titulo",
                "Agenda semanal"
        );

        return "entrenador/agenda";
    }

    // ==========================================
    // 10. VALIDAR IDENTIFICADOR DE CLASE
    // ==========================================

    private void validarIdentificador(Integer id) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la clase no es válido."
            );
        }
    }

    // ==========================================
    // 11. VERIFICAR PROPIEDAD DE LA CLASE
    // ==========================================

    private void verificarPropiedad(
            Clase clase,
            Integer idEntrenador) {

        if (clase == null
                || clase.getEntrenador() == null
                || idEntrenador == null
                || !idEntrenador.equals(
                        clase.getEntrenador().getIdEntrenador()
                )) {

            throw new IllegalArgumentException(
                    "Clase no disponible."
            );
        }
    }
}