package com.fidness.web.controller;

import com.fidness.web.domain.Entrenador;
import com.fidness.web.domain.Rutina;

import com.fidness.web.service.RutinaService;
import com.fidness.web.service.RutinaEjercicioService;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenador/rutinas")
public class RutinaController {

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

    public RutinaController(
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
    // 3. PROTECCION CONTRA ASIGNACION MASIVA
    // ==========================================

    @InitBinder("rutina")
    public void configurarCamposPermitidos(
            WebDataBinder binder) {

        binder.setAllowedFields(
                "idRutina",
                "nombre",
                "descripcion",
                "objetivo",
                "nivel",
                "diasSemana",
                "duracionSemanas"
        );
    }

    // ==========================================
    // 4. LISTAR RUTINAS
    // ==========================================

    @GetMapping
    public String listar(

            @RequestParam(required = false)
            String nombre,

            @RequestParam(required = false)
            String objetivo,

            @RequestParam(required = false)
            String nivel,

            @RequestParam(required = false)
            Boolean estado,

            Authentication authentication,

            Model model) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        List<Rutina> rutinas = rutinaService.filtrar(
                idEntrenador,
                nombre,
                objetivo,
                nivel,
                estado
        );

        // ==========================================
        // 4.1. ESTADISTICAS POR RUTINA
        // ==========================================

        Map<Integer, Long> cantidadEjercicios =
                new LinkedHashMap<>();

        Map<Integer, Long> cantidadAsignaciones =
                new LinkedHashMap<>();

        Map<Integer, Long> diasConfigurados =
                new LinkedHashMap<>();

        Map<Integer, Boolean> rutinasCompletas =
                new LinkedHashMap<>();

        for (Rutina rutina : rutinas) {

            // Comprobacion adicional de propiedad.

            verificarPropiedad(
                    rutina,
                    idEntrenador
            );

            Integer id = rutina.getIdRutina();

            cantidadEjercicios.put(
                    id,
                    rutinaService.contarEjercicios(id)
            );

            cantidadAsignaciones.put(
                    id,
                    rutinaService.contarAsignaciones(id)
            );

            diasConfigurados.put(
                    id,
                    rutinaService.contarDiasConfigurados(id)
            );

            rutinasCompletas.put(
                    id,
                    rutinaEjercicioService.estaCompleta(
                            id,
                            idEntrenador
                    )
            );
        }

        // ==========================================
        // 4.2. INFORMACION DEL LISTADO
        // ==========================================

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "rutinas",
                rutinas
        );

        model.addAttribute("nombre", nombre);
        model.addAttribute("objetivo", objetivo);
        model.addAttribute("nivel", nivel);
        model.addAttribute("estado", estado);

        model.addAttribute(
                "cantidadEjercicios",
                cantidadEjercicios
        );

        model.addAttribute(
                "cantidadAsignaciones",
                cantidadAsignaciones
        );

        model.addAttribute(
                "diasConfigurados",
                diasConfigurados
        );

        model.addAttribute(
                "rutinasCompletas",
                rutinasCompletas
        );

        // ==========================================
        // 4.3. ESTADISTICAS GENERALES
        // ==========================================

        model.addAttribute(
                "totalRutinas",
                rutinaService.contarTodas(idEntrenador)
        );

        model.addAttribute(
                "totalActivas",
                rutinaService.contarActivas(idEntrenador)
        );

        model.addAttribute(
                "totalInactivas",
                rutinaService.contarInactivas(idEntrenador)
        );

        cargarOpciones(model);

        model.addAttribute(
                "titulo",
                "Mis rutinas"
        );

        return "entrenador/rutinas/listar";
    }

    // ==========================================
    // 5. FORMULARIO NUEVA RUTINA
    // ==========================================

    @GetMapping("/nueva")
    public String nueva(
            Authentication authentication,
            Model model) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Rutina rutina = new Rutina();

        rutina.setDiasSemana(3);
        rutina.setDuracionSemanas(8);
        rutina.setEstado(true);

        model.addAttribute("rutina", rutina);
        model.addAttribute("entrenador", entrenador);
        model.addAttribute("titulo", "Nueva rutina");
        model.addAttribute("editando", false);

        cargarOpciones(model);

        return "entrenador/rutinas/formulario";
    }

    // ==========================================
    // 6. GUARDAR RUTINA
    // ==========================================

    @PostMapping("/guardar")
    public String guardar(

            @ModelAttribute("rutina")
            Rutina rutina,

            BindingResult resultado,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        // ==========================================
        // 6.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        boolean editando =
                rutina.getIdRutina() != null;

        // ==========================================
        // 6.2. VALIDAR PROPIEDAD SI ES EDICION
        // ==========================================

        if (editando) {

            try {

                obtenerRutinaAutorizada(
                        rutina.getIdRutina(),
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
        }

        // ==========================================
        // 6.3. VALIDAR ERRORES DEL FORMULARIO
        // ==========================================

        if (resultado.hasErrors()) {

            model.addAttribute(
                    "error",
                    "Revisa los datos ingresados."
            );

            prepararFormulario(
                    model,
                    entrenador,
                    editando
            );

            return "entrenador/rutinas/formulario";
        }

        // ==========================================
        // 6.4. GUARDAR RUTINA AUTORIZADA
        // ==========================================

        try {

            if (editando) {

                // Conservar la proteccion de rutinas
                // que ya poseen asignaciones.

                rutinaService.verificarEditable(
                        rutina.getIdRutina()
                );
            }

            Rutina guardada = rutinaService.guardar(
                    rutina,
                    idEntrenador
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    editando
                            ? "Rutina actualizada correctamente."
                            : "Rutina creada correctamente. "
                            + "Ahora puedes agregar los ejercicios."
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + guardada.getIdRutina();

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            prepararFormulario(
                    model,
                    entrenador,
                    editando
            );

            return "entrenador/rutinas/formulario";
        }
    }

    // ==========================================
    // 7. EDITAR RUTINA
    // ==========================================

    @GetMapping("/editar/{id}")
    public String editar(

            @PathVariable("id")
            Integer id,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        Rutina rutina;

        // ==========================================
        // 7.1. VALIDAR PROPIEDAD
        // ==========================================

        try {

            rutina = obtenerRutinaAutorizada(
                    id,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible "
                    + "o no tienes autorización para editarla."
            );

            return "redirect:/entrenador/rutinas";
        }

        // ==========================================
        // 7.2. VALIDAR QUE SEA EDITABLE
        // ==========================================

        try {

            rutinaService.verificarEditable(id);

            model.addAttribute(
                    "rutina",
                    rutina
            );

            prepararFormulario(
                    model,
                    entrenador,
                    true
            );

            return "entrenador/rutinas/formulario";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/entrenador/rutinas";
        }
    }

    // ==========================================
    // 8. CONSULTAR DETALLE DE RUTINA
    // ==========================================

    @GetMapping("/detalle/{id}")
    public String detalle(

            @PathVariable("id")
            Integer id,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        try {

            // ==========================================
            // 8.1. VALIDAR PROPIEDAD
            // ==========================================

            Rutina rutina = obtenerRutinaAutorizada(
                    id,
                    idEntrenador
            );

            // ==========================================
            // 8.2. INFORMACION GENERAL
            // ==========================================

            model.addAttribute(
                    "rutina",
                    rutina
            );

            model.addAttribute(
                    "entrenador",
                    entrenador
            );

            // ==========================================
            // 8.3. CONSULTAR EJERCICIOS
            // ==========================================

            model.addAttribute(
                    "ejercicios",
                    rutinaEjercicioService.listarPorRutina(
                            id,
                            idEntrenador
                    )
            );

            model.addAttribute(
                    "ejerciciosPorDia",
                    rutinaEjercicioService.agruparPorDia(
                            id,
                            idEntrenador
                    )
            );

            // ==========================================
            // 8.4. ESTADISTICAS DE LA RUTINA
            // ==========================================

            model.addAttribute(
                    "totalEjercicios",
                    rutinaService.contarEjercicios(id)
            );

            model.addAttribute(
                    "totalSeries",
                    rutinaService.contarSeriesTotales(id)
            );

            model.addAttribute(
                    "diasConfigurados",
                    rutinaService.contarDiasConfigurados(id)
            );

            model.addAttribute(
                    "totalAsignaciones",
                    rutinaService.contarAsignaciones(id)
            );

            model.addAttribute(
                    "tieneAsignaciones",
                    rutinaService.tieneAsignaciones(id)
            );

            model.addAttribute(
                    "rutinaCompleta",
                    rutinaEjercicioService.estaCompleta(
                            id,
                            idEntrenador
                    )
            );

            model.addAttribute(
                    "titulo",
                    "Detalle de rutina"
            );

            return "entrenador/rutinas/detalle";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible "
                    + "o no tienes autorización para consultarla."
            );

            return "redirect:/entrenador/rutinas";
        }
    }

    // ==========================================
    // 9. ACTIVAR O DESACTIVAR RUTINA
    // ==========================================

    @PostMapping("/estado/{id}")
    public String cambiarEstado(

            @PathVariable("id")
            Integer id,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 9.1. VALIDAR PROPIEDAD
        // ==========================================

        try {

            obtenerRutinaAutorizada(
                    id,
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
        // 9.2. CAMBIAR ESTADO
        // ==========================================

        try {

            Rutina rutina = rutinaService.cambiarEstado(
                    id,
                    idEntrenador
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    Boolean.TRUE.equals(rutina.getEstado())
                            ? "Rutina activada correctamente."
                            : "Rutina desactivada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/entrenador/rutinas";
    }

    // ==========================================
    // 10. DUPLICAR RUTINA
    // ==========================================

    @PostMapping("/duplicar/{id}")
    public String duplicar(

            @PathVariable("id")
            Integer id,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 10.1. VALIDAR PROPIEDAD
        // ==========================================

        try {

            obtenerRutinaAutorizada(
                    id,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La rutina solicitada no está disponible "
                    + "o no tienes autorización para duplicarla."
            );

            return "redirect:/entrenador/rutinas";
        }

        // ==========================================
        // 10.2. DUPLICAR RUTINA AUTORIZADA
        // ==========================================

        try {

            Rutina copia = rutinaService.duplicar(
                    id,
                    idEntrenador
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Rutina duplicada correctamente."
            );

            return "redirect:/entrenador/rutinas/detalle/"
                    + copia.getIdRutina();

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/entrenador/rutinas";
        }
    }

    // ==========================================
    // 11. OBTENER RUTINA AUTORIZADA
    // ==========================================

    private Rutina obtenerRutinaAutorizada(
            Integer idRutina,
            Integer idEntrenador) {

        if (idRutina == null || idRutina <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la rutina no es válido."
            );
        }

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        verificarPropiedad(
                rutina,
                idEntrenador
        );

        return rutina;
    }

    // ==========================================
    // 12. VERIFICAR PROPIEDAD DE LA RUTINA
    // ==========================================

    private void verificarPropiedad(
            Rutina rutina,
            Integer idEntrenador) {

        if (rutina == null
                || rutina.getEntrenador() == null
                || idEntrenador == null
                || !idEntrenador.equals(
                        rutina.getEntrenador()
                                .getIdEntrenador()
                )) {

            throw new IllegalArgumentException(
                    "Rutina no disponible."
            );
        }
    }

    // ==========================================
    // 13. PREPARAR FORMULARIO
    // ==========================================

    private void prepararFormulario(
            Model model,
            Entrenador entrenador,
            boolean editando) {

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "editando",
                editando
        );

        model.addAttribute(
                "titulo",
                editando
                        ? "Editar rutina"
                        : "Nueva rutina"
        );

        cargarOpciones(model);
    }

    // ==========================================
    // 14. OPCIONES DE LOS FORMULARIOS
    // ==========================================

    private void cargarOpciones(Model model) {

        model.addAttribute(
                "objetivos",
                List.of(
                        "HIPERTROFIA",
                        "FUERZA",
                        "RESISTENCIA",
                        "ACONDICIONAMIENTO FISICO",
                        "PERDIDA DE PESO",
                        "SALUD GENERAL"
                )
        );

        model.addAttribute(
                "niveles",
                List.of(
                        "PRINCIPIANTE",
                        "INTERMEDIO",
                        "AVANZADO"
                )
        );
    }
}