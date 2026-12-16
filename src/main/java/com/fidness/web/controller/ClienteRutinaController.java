package com.fidness.web.controller;

import com.fidness.web.domain.Entrenador;
import com.fidness.web.domain.ClienteRutina;
import com.fidness.web.domain.Rutina;

import com.fidness.web.service.ClienteRutinaService;
import com.fidness.web.service.RutinaEjercicioService;
import com.fidness.web.service.RutinaService;
import com.fidness.web.service.UsuarioAutenticadoService;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/entrenador/rutinas/asignaciones")
public class ClienteRutinaController {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final ClienteRutinaService
            clienteRutinaService;

    private final RutinaEjercicioService
            rutinaEjercicioService;

    private final RutinaService rutinaService;

    private final UsuarioAutenticadoService
            usuarioAutenticadoService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public ClienteRutinaController(
            ClienteRutinaService clienteRutinaService,
            RutinaEjercicioService rutinaEjercicioService,
            RutinaService rutinaService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.clienteRutinaService =
                clienteRutinaService;

        this.rutinaEjercicioService =
                rutinaEjercicioService;

        this.rutinaService = rutinaService;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    // ==========================================
    // 3. LISTAR ASIGNACIONES
    // ==========================================

    @GetMapping
    public String listar(

            @RequestParam(required = false)
            String nombre,

            @RequestParam(required = false)
            String estado,

            Authentication authentication,

            Model model) {

        // ==========================================
        // 3.1. VALIDAR ENTRENADOR AUTENTICADO
        // ==========================================

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 3.2. CONSULTAR ASIGNACIONES PROPIAS
        // ==========================================

        List<ClienteRutina> asignaciones =
                clienteRutinaService.filtrar(
                        idEntrenador,
                        nombre,
                        estado
                );

        // Comprobacion adicional de propiedad.

        for (ClienteRutina asignacion : asignaciones) {

            verificarPropiedadAsignacion(
                    asignacion,
                    idEntrenador
            );
        }

        model.addAttribute(
                "entrenador",
                entrenador
        );

        model.addAttribute(
                "asignaciones",
                asignaciones
        );

        model.addAttribute("nombre", nombre);
        model.addAttribute("estado", estado);

        // ==========================================
        // 3.3. ESTADISTICAS GENERALES
        // ==========================================

        model.addAttribute(
                "totalAsignaciones",
                clienteRutinaService.contarTodas(
                        idEntrenador
                )
        );

        model.addAttribute(
                "totalVigentes",
                clienteRutinaService.contarVigentes(
                        idEntrenador
                )
        );

        model.addAttribute(
                "totalPendientes",
                clienteRutinaService.contarPendientes(
                        idEntrenador
                )
        );

        model.addAttribute(
                "totalFinalizadas",
                clienteRutinaService.contarFinalizadas(
                        idEntrenador
                )
        );

        model.addAttribute(
                "totalCanceladas",
                clienteRutinaService.contarCanceladas(
                        idEntrenador
                )
        );

        model.addAttribute(
                "totalProximasAFinalizar",
                clienteRutinaService.contarProximasAFinalizar(
                        idEntrenador
                )
        );

        model.addAttribute(
                "totalClientesConRutina",
                clienteRutinaService.contarClientesConRutinaVigente(
                        idEntrenador
                )
        );

        // ==========================================
        // 3.4. OPCIONES DE FILTRADO
        // ==========================================

        model.addAttribute(
                "estados",
                List.of(
                        "ACTIVA",
                        "PENDIENTE",
                        "PROXIMA A FINALIZAR",
                        "FINALIZADA",
                        "CANCELADA"
                )
        );

        model.addAttribute(
                "titulo",
                "Asignaciones de rutinas"
        );

        return "entrenador/rutinas/asignaciones";
    }

    // ==========================================
    // 4. FORMULARIO NUEVA ASIGNACION
    // ==========================================

    @GetMapping("/nueva")
    public String nueva(

            @RequestParam(required = false)
            Integer idCliente,

            @RequestParam(required = false)
            Integer idRutina,

            Authentication authentication,

            Model model,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        // ==========================================
        // 4.1. VALIDAR RUTINA PRESELECCIONADA
        // ==========================================

        if (idRutina != null) {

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

                return "redirect:/entrenador/rutinas/asignaciones";
            }
        }

        // ==========================================
        // 4.2. CARGAR FORMULARIO
        // ==========================================

        cargarFormulario(
                model,
                entrenador,
                idCliente,
                idRutina,
                LocalDate.now(),
                ""
        );

        return "entrenador/rutinas/asignar";
    }

    // ==========================================
    // 5. GUARDAR ASIGNACION
    // ==========================================

    @PostMapping("/guardar")
    public String guardar(

            @RequestParam(required = false)
            Integer idCliente,

            @RequestParam(required = false)
            Integer idRutina,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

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

        // ==========================================
        // 5.2. VALIDAR PROPIEDAD DE LA RUTINA
        // ==========================================

        if (idRutina != null) {

            try {

                obtenerRutinaAutorizada(
                        idRutina,
                        idEntrenador
                );

            } catch (IllegalArgumentException e) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "La rutina solicitada no está disponible "
                        + "o no tienes autorización para asignarla."
                );

                return "redirect:/entrenador/rutinas/asignaciones";
            }
        }

        // ==========================================
        // 5.3. VALIDAR DATOS DEL FORMULARIO
        // ==========================================

        try {

            if (idCliente == null || idCliente <= 0) {

                throw new IllegalArgumentException(
                        "Debes seleccionar un cliente válido."
                );
            }

            if (idRutina == null || idRutina <= 0) {

                throw new IllegalArgumentException(
                        "Debes seleccionar una rutina válida."
                );
            }

            if (fechaInicio == null) {

                throw new IllegalArgumentException(
                        "Debes indicar la fecha de inicio."
                );
            }

            if (fechaInicio.isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "La fecha de inicio no puede ser anterior "
                        + "a la fecha actual."
                );
            }

            // ==========================================
            // 5.4. REGISTRAR ASIGNACION AUTORIZADA
            // ==========================================

            // El servicio debe validar:
            //
            // - Existencia y estado del cliente.
            // - Propiedad de la rutina.
            // - Estado activo de la rutina.
            // - Configuracion completa.
            // - Ausencia de periodos superpuestos.
            // - Calculo de la fecha de finalizacion.

            ClienteRutina asignacion =
                    clienteRutinaService.asignarRutina(
                            idEntrenador,
                            idCliente,
                            idRutina,
                            fechaInicio,
                            observaciones == null
                                    ? null
                                    : observaciones.trim()
                    );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Rutina asignada correctamente al cliente."
            );

            return "redirect:/entrenador/rutinas/asignaciones/detalle/"
                    + asignacion.getIdClienteRutina();

        } catch (IllegalArgumentException e) {

            // ==========================================
            // 5.5. CONSERVAR DATOS DEL FORMULARIO
            // ==========================================

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            cargarFormulario(
                    model,
                    entrenador,
                    idCliente,
                    idRutina,
                    fechaInicio,
                    observaciones
            );

            return "entrenador/rutinas/asignar";
        }
    }

    // ==========================================
    // 6. DETALLE DE ASIGNACION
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
            // 6.1. VALIDAR PROPIEDAD DE ASIGNACION
            // ==========================================

            ClienteRutina asignacion =
                    obtenerAsignacionAutorizada(
                            id,
                            idEntrenador
                    );

            Integer idRutina =
                    asignacion.getRutina().getIdRutina();

            // ==========================================
            // 6.2. INFORMACION GENERAL
            // ==========================================

            model.addAttribute(
                    "entrenador",
                    entrenador
            );

            model.addAttribute(
                    "asignacion",
                    asignacion
            );

            model.addAttribute(
                    "cliente",
                    asignacion.getCliente()
            );

            model.addAttribute(
                    "rutina",
                    asignacion.getRutina()
            );

            // ==========================================
            // 6.3. EJERCICIOS AGRUPADOS POR DIA
            // ==========================================

            model.addAttribute(
                    "ejerciciosPorDia",
                    rutinaEjercicioService.agruparPorDia(
                            idRutina,
                            idEntrenador
                    )
            );

            // ==========================================
            // 6.4. ESTADISTICAS DE ENTRENAMIENTO
            // ==========================================

            model.addAttribute(
                    "totalEjercicios",
                    rutinaEjercicioService.contarEjercicios(
                            idRutina,
                            idEntrenador
                    )
            );

            model.addAttribute(
                    "totalSeries",
                    rutinaEjercicioService.contarSeriesTotales(
                            idRutina,
                            idEntrenador
                    )
            );

            // ==========================================
            // 6.5. DISPONIBILIDAD DE CANCELACION
            // ==========================================

            boolean puedeCancelar =
                    Boolean.TRUE.equals(asignacion.getEstado())
                    && asignacion.getFechaFin() != null
                    && !asignacion.getFechaFin()
                            .isBefore(LocalDate.now());

            model.addAttribute(
                    "puedeCancelar",
                    puedeCancelar
            );

            model.addAttribute(
                    "titulo",
                    "Detalle de asignación"
            );

            return "entrenador/rutinas/asignacion-detalle";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La asignación solicitada no está disponible "
                    + "o no tienes autorización para consultarla."
            );

            return "redirect:/entrenador/rutinas/asignaciones";
        }
    }

    // ==========================================
    // 7. CANCELAR ASIGNACION
    // ==========================================

    @PostMapping("/cancelar/{id}")
    public String cancelar(

            @PathVariable("id")
            Integer id,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        Entrenador entrenador = usuarioAutenticadoService
                .obtenerEntrenador(authentication);

        Integer idEntrenador =
                entrenador.getIdEntrenador();

        ClienteRutina asignacion;

        // ==========================================
        // 7.1. VALIDAR PROPIEDAD
        // ==========================================

        try {

            asignacion = obtenerAsignacionAutorizada(
                    id,
                    idEntrenador
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La asignación solicitada no está disponible "
                    + "o no tienes autorización para cancelarla."
            );

            return "redirect:/entrenador/rutinas/asignaciones";
        }

        // ==========================================
        // 7.2. VALIDAR ESTADO Y VIGENCIA
        // ==========================================

        try {

            if (!Boolean.TRUE.equals(
                    asignacion.getEstado())) {

                throw new IllegalArgumentException(
                        "La asignación ya se encuentra cancelada."
                );
            }

            if (asignacion.getFechaFin() == null) {

                throw new IllegalArgumentException(
                        "La asignación no tiene un período válido."
                );
            }

            if (asignacion.getFechaFin()
                    .isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "No se puede cancelar una asignación finalizada."
                );
            }

            // ==========================================
            // 7.3. CANCELAR ASIGNACION AUTORIZADA
            // ==========================================

            clienteRutinaService.cancelar(
                    id,
                    idEntrenador
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Asignación cancelada correctamente. "
                    + "El historial se ha conservado."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/entrenador/rutinas/asignaciones";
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
    // 9. OBTENER ASIGNACION AUTORIZADA
    // ==========================================

    private ClienteRutina obtenerAsignacionAutorizada(
            Integer idAsignacion,
            Integer idEntrenador) {

        if (idAsignacion == null || idAsignacion <= 0
                || idEntrenador == null) {

            throw new IllegalArgumentException(
                    "Asignación no disponible."
            );
        }

        ClienteRutina asignacion;

        try {

            asignacion =
                    clienteRutinaService.obtenerPorEntrenador(
                            idAsignacion,
                            idEntrenador
                    );

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Asignación no disponible."
            );
        }

        verificarPropiedadAsignacion(
                asignacion,
                idEntrenador
        );

        return asignacion;
    }

    // ==========================================
    // 10. VERIFICAR PROPIEDAD DE ASIGNACION
    // ==========================================

    private void verificarPropiedadAsignacion(
            ClienteRutina asignacion,
            Integer idEntrenador) {

        if (asignacion == null
                || asignacion.getCliente() == null
                || asignacion.getRutina() == null
                || asignacion.getRutina()
                        .getEntrenador() == null
                || idEntrenador == null
                || !idEntrenador.equals(
                        asignacion.getRutina()
                                .getEntrenador()
                                .getIdEntrenador()
                )) {

            throw new IllegalArgumentException(
                    "Asignación no disponible."
            );
        }
    }

    // ==========================================
    // 11. CARGAR FORMULARIO
    // ==========================================

    private void cargarFormulario(
            Model model,
            Entrenador entrenador,
            Integer idCliente,
            Integer idRutina,
            LocalDate fechaInicio,
            String observaciones) {

        model.addAttribute(
                "entrenador",
                entrenador
        );

        // ==========================================
        // 11.1. CLIENTES ACTIVOS
        // ==========================================

        model.addAttribute(
                "clientes",
                clienteRutinaService.listarClientesActivos()
        );

        // ==========================================
        // 11.2. RUTINAS DISPONIBLES DEL ENTRENADOR
        // ==========================================

        model.addAttribute(
                "rutinas",
                clienteRutinaService.listarRutinasDisponibles(
                        entrenador.getIdEntrenador()
                )
        );

        // ==========================================
        // 11.3. DATOS DEL FORMULARIO
        // ==========================================

        model.addAttribute(
                "idCliente",
                idCliente
        );

        model.addAttribute(
                "idRutina",
                idRutina
        );

        model.addAttribute(
                "fechaInicio",
                fechaInicio
        );

        model.addAttribute(
                "observaciones",
                observaciones
        );

        model.addAttribute(
                "fechaMinima",
                LocalDate.now()
        );

        model.addAttribute(
                "titulo",
                "Asignar rutina"
        );
    }
}