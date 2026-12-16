package com.fidness.web.service;

import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.Rutina;
import com.fidness.web.domain.RutinaEjercicio;
import com.fidness.web.domain.ClienteRutina;

import com.fidness.web.repository.ClienteRepository;
import com.fidness.web.repository.ClienteRutinaRepository;
import com.fidness.web.repository.RutinaEjercicioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Objects;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClienteRutinaService {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final ClienteRepository clienteRepository;

    private final ClienteRutinaRepository
            clienteRutinaRepository;

    private final RutinaEjercicioRepository
            rutinaEjercicioRepository;

    private final RutinaService rutinaService;

    private final RutinaEjercicioService
            rutinaEjercicioService;

    private final EntityManager entityManager;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public ClienteRutinaService(
            ClienteRepository clienteRepository,
            ClienteRutinaRepository clienteRutinaRepository,
            RutinaEjercicioRepository rutinaEjercicioRepository,
            RutinaService rutinaService,
            RutinaEjercicioService rutinaEjercicioService,
            EntityManager entityManager) {

        this.clienteRepository =
                clienteRepository;

        this.clienteRutinaRepository =
                clienteRutinaRepository;

        this.rutinaEjercicioRepository =
                rutinaEjercicioRepository;

        this.rutinaService =
                rutinaService;

        this.rutinaEjercicioService =
                rutinaEjercicioService;

        this.entityManager =
                entityManager;
    }

    // ==========================================
    // 3. LISTAR ASIGNACIONES DEL ENTRENADOR
    // ==========================================

    public List<ClienteRutina> listarPorEntrenador(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .findByRutinaEntrenadorIdEntrenadorOrderByFechaAsignacionDesc(
                        idEntrenador
                );
    }

    // ==========================================
    // 4. LISTAR HISTORIAL DEL CLIENTE
    // ==========================================

    public List<ClienteRutina> listarPorCliente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return clienteRutinaRepository
                .findByClienteIdClienteOrderByFechaInicioDesc(
                        idCliente
                );
    }

    // ==========================================
    // 5. LISTAR CLIENTES ACTIVOS
    // ==========================================

    public List<Cliente> listarClientesActivos() {

        return clienteRepository
                .findAllByOrderByUsuarioNombreAsc()
                .stream()
                .filter(c -> c.getUsuario() != null)
                .filter(c ->
                        Boolean.TRUE.equals(
                                c.getUsuario().getEstado()
                        )
                )
                .toList();
    }

    // ==========================================
    // 6. LISTAR RUTINAS DISPONIBLES
    // ==========================================

    public List<Rutina> listarRutinasDisponibles(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return rutinaService
                .listarActivas(idEntrenador)
                .stream()
                .filter(r ->
                        rutinaEjercicioService.estaCompleta(
                                r.getIdRutina(),
                                idEntrenador
                        )
                )
                .toList();
    }

    // ==========================================
    // 7. ASIGNAR RUTINA A UN CLIENTE
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteRutina asignarRutina(
            Integer idEntrenador,
            Integer idCliente,
            Integer idRutina,
            LocalDate fechaInicio,
            String observaciones) {

        // ==========================================
        // 7.1. VALIDAR IDENTIFICADORES
        // ==========================================

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        validarIdentificador(
                idCliente,
                "cliente"
        );

        validarIdentificador(
                idRutina,
                "rutina"
        );

        // ==========================================
        // 7.2. VALIDAR FECHA DE INICIO
        // ==========================================

        validarFechaInicio(fechaInicio);

        // ==========================================
        // 7.3. BLOQUEAR CLIENTE
        // ==========================================

        Cliente cliente = bloquearCliente(
                idCliente
        );

        verificarClienteActivo(cliente);

        // ==========================================
        // 7.4. BLOQUEAR RUTINA AUTORIZADA
        // ==========================================

        Rutina rutina = rutinaService.bloquearRutina(
                idRutina,
                idEntrenador
        );

        verificarPropiedadRutina(
                rutina,
                idEntrenador
        );

        // ==========================================
        // 7.5. VALIDAR ESTADO DE LA RUTINA
        // ==========================================

        if (!Boolean.TRUE.equals(
                rutina.getEstado())) {

            throw new IllegalArgumentException(
                    "No se puede asignar una rutina inactiva."
            );
        }

        // ==========================================
        // 7.6. VALIDAR RUTINA COMPLETA
        // ==========================================

        if (!rutinaEjercicioService.estaCompleta(
                idRutina,
                idEntrenador)) {

            throw new IllegalArgumentException(
                    "La rutina debe tener ejercicios activos "
                    + "y configuraciones válidas en todos "
                    + "sus días de entrenamiento."
            );
        }

        // ==========================================
        // 7.7. VALIDAR DURACION
        // ==========================================

        Integer semanas =
                rutina.getDuracionSemanas();

        if (semanas == null
                || semanas < 1
                || semanas > 52) {

            throw new IllegalArgumentException(
                    "La duración de la rutina no es válida."
            );
        }

        // ==========================================
        // 7.8. CALCULAR FECHA FINAL
        // ==========================================

        // Volver a validar la fecha despues
        // de adquirir los bloqueos.

        validarFechaInicio(fechaInicio);

        LocalDate fechaFin;

        try {

            fechaFin = fechaInicio
                    .plusWeeks(semanas)
                    .minusDays(1);

        } catch (java.time.DateTimeException ex) {

            throw new IllegalArgumentException(
                    "El período de entrenamiento no es válido."
            );
        }

        // ==========================================
        // 7.9. VALIDAR PERIODOS SUPERPUESTOS
        // ==========================================

        long superpuestas =
                clienteRutinaRepository
                        .contarRutinasSuperpuestas(
                                idCliente,
                                fechaInicio,
                                fechaFin
                        );

        if (superpuestas > 0) {

            throw new IllegalArgumentException(
                    "El cliente ya tiene una rutina asignada "
                    + "durante ese período."
            );
        }

        // ==========================================
        // 7.10. CREAR ASIGNACION
        // ==========================================

        ClienteRutina asignacion =
                new ClienteRutina();

        asignacion.setCliente(cliente);

        asignacion.setRutina(rutina);

        asignacion.setFechaInicio(
                fechaInicio
        );

        asignacion.setFechaFin(
                fechaFin
        );

        asignacion.setObservaciones(
                normalizarObservaciones(
                        observaciones
                )
        );

        asignacion.setEstado(true);

        // ==========================================
        // 7.11. PERSISTIR ASIGNACION
        // ==========================================

        return clienteRutinaRepository
                .saveAndFlush(asignacion);
    }

    // ==========================================
    // 8. OBTENER ASIGNACION DEL ENTRENADOR
    // ==========================================

    public ClienteRutina obtenerPorEntrenador(
            Integer idClienteRutina,
            Integer idEntrenador) {

        validarIdentificador(
                idClienteRutina,
                "asignación"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        ClienteRutina asignacion =
                clienteRutinaRepository
                        .findByIdClienteRutinaAndRutinaEntrenadorIdEntrenador(
                                idClienteRutina,
                                idEntrenador
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "La asignación no existe "
                                        + "o no tienes permiso."
                                )
                        );

        verificarPropiedadEntrenador(
                asignacion,
                idEntrenador
        );

        return asignacion;
    }

    // ==========================================
    // 9. OBTENER ASIGNACION DEL CLIENTE
    // ==========================================

    public ClienteRutina obtenerPorCliente(
            Integer idClienteRutina,
            Integer idCliente) {

        validarIdentificador(
                idClienteRutina,
                "asignación"
        );

        validarIdentificador(
                idCliente,
                "cliente"
        );

        ClienteRutina asignacion =
                clienteRutinaRepository
                        .findByIdClienteRutinaAndClienteIdCliente(
                                idClienteRutina,
                                idCliente
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "La asignación no existe "
                                        + "o no tienes permiso."
                                )
                        );

        verificarPropiedadCliente(
                asignacion,
                idCliente
        );

        return asignacion;
    }

    // ==========================================
    // 10. CANCELAR ASIGNACION
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteRutina cancelar(
            Integer idClienteRutina,
            Integer idEntrenador) {

        validarIdentificador(
                idClienteRutina,
                "asignación"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        // ==========================================
        // 10.1. VERIFICAR PROPIEDAD INICIAL
        // ==========================================

        ClienteRutina referencia =
                obtenerPorEntrenador(
                        idClienteRutina,
                        idEntrenador
                );

        if (referencia.getCliente() == null
                || referencia.getRutina() == null) {

            throw new IllegalArgumentException(
                    "La asignación no está disponible."
            );
        }

        Integer idCliente =
                referencia.getCliente().getIdCliente();

        Integer idRutina =
                referencia.getRutina().getIdRutina();

        // ==========================================
        // 10.2. BLOQUEAR CLIENTE
        // ==========================================

        bloquearCliente(idCliente);

        // ==========================================
        // 10.3. BLOQUEAR RUTINA
        // ==========================================

        rutinaService.bloquearRutina(
                idRutina,
                idEntrenador
        );

        // ==========================================
        // 10.4. BLOQUEAR ASIGNACION
        // ==========================================

        ClienteRutina asignacion =
                entityManager.find(
                        ClienteRutina.class,
                        idClienteRutina,
                        LockModeType.PESSIMISTIC_WRITE
                );

        if (asignacion == null) {

            throw new IllegalArgumentException(
                    "La asignación no existe "
                    + "o no tienes permiso."
            );
        }

        // ==========================================
        // 10.5. ACTUALIZAR ENTIDAD BLOQUEADA
        // ==========================================

        entityManager.refresh(
                asignacion,
                LockModeType.PESSIMISTIC_WRITE
        );

        // ==========================================
        // 10.6. REVALIDAR PROPIEDAD
        // ==========================================

        verificarPropiedadEntrenador(
                asignacion,
                idEntrenador
        );

        verificarPropiedadCliente(
                asignacion,
                idCliente
        );

        if (asignacion.getRutina() == null
                || !Objects.equals(
                        asignacion.getRutina().getIdRutina(),
                        idRutina
                )) {

            throw new IllegalArgumentException(
                    "La asignación no está disponible."
            );
        }

        // ==========================================
        // 10.7. VALIDAR ESTADO ACTUAL
        // ==========================================

        if (!Boolean.TRUE.equals(
                asignacion.getEstado())) {

            throw new IllegalArgumentException(
                    "La asignación ya está cancelada."
            );
        }

        // ==========================================
        // 10.8. VALIDAR PERIODO
        // ==========================================

        if (asignacion.getFechaInicio() == null
                || asignacion.getFechaFin() == null
                || asignacion.getFechaFin().isBefore(
                        asignacion.getFechaInicio()
                )) {

            throw new IllegalArgumentException(
                    "La asignación contiene un período inválido."
            );
        }

        if (asignacion.getFechaFin()
                .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "No se puede cancelar una rutina finalizada."
            );
        }

        // ==========================================
        // 10.9. CANCELAR SIN ELIMINAR HISTORIAL
        // ==========================================

        asignacion.setEstado(false);

        return clienteRutinaRepository
                .saveAndFlush(asignacion);
    }

    // ==========================================
    // 11. OBTENER RUTINA VIGENTE DEL CLIENTE
    // ==========================================

    public Optional<ClienteRutina> obtenerVigente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return clienteRutinaRepository
                .findRutinasVigentesCliente(
                        idCliente,
                        LocalDate.now()
                )
                .stream()
                .findFirst();
    }

    // ==========================================
    // 12. OBTENER RUTINAS PENDIENTES
    // ==========================================

    public List<ClienteRutina> listarPendientes(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return clienteRutinaRepository
                .findRutinasPendientesCliente(
                        idCliente,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 13. LISTAR ASIGNACIONES VIGENTES
    // ==========================================

    public List<ClienteRutina> listarVigentesEntrenador(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .findRutinasVigentesEntrenador(
                        idEntrenador,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 14. LISTAR PROXIMAS A FINALIZAR
    // ==========================================

    public List<ClienteRutina> listarProximasAFinalizar(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        LocalDate hoy = LocalDate.now();

        return clienteRutinaRepository
                .findProximasAFinalizar(
                        idEntrenador,
                        hoy,
                        hoy.plusDays(7)
                );
    }

    // ==========================================
    // 15. LISTAR RUTINAS FINALIZADAS
    // ==========================================

    public List<ClienteRutina> listarFinalizadas(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .findRutinasFinalizadas(
                        idEntrenador,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 16. CONSULTAR EJERCICIOS DEL CLIENTE
    // ==========================================

    public List<RutinaEjercicio> listarEjerciciosCliente(
            Integer idClienteRutina,
            Integer idCliente) {

        ClienteRutina asignacion =
                obtenerPorCliente(
                        idClienteRutina,
                        idCliente
                );

        if (asignacion.getRutina() == null) {

            throw new IllegalArgumentException(
                    "La rutina asignada no está disponible."
            );
        }

        return rutinaEjercicioRepository
                .findByRutinaIdRutinaOrderByDiaAscOrdenAsc(
                        asignacion.getRutina().getIdRutina()
                );
    }

    // ==========================================
    // 17. FILTRAR ASIGNACIONES
    // ==========================================

    public List<ClienteRutina> filtrar(
            Integer idEntrenador,
            String nombre,
            String estado) {

        String texto = nombre == null
                ? ""
                : nombre.trim()
                        .toLowerCase(Locale.ROOT);

        String estadoFiltro = estado == null
                ? ""
                : estado.trim();

        return listarPorEntrenador(idEntrenador)
                .stream()
                .filter(a -> {

                    if (a.getCliente() == null
                            || a.getCliente().getUsuario() == null) {

                        return false;
                    }

                    String nombreCompleto =
                            a.getCliente()
                                    .getUsuario()
                                    .getNombre()
                            + " "
                            + a.getCliente()
                                    .getUsuario()
                                    .getApellidos();

                    return nombreCompleto
                            .toLowerCase(Locale.ROOT)
                            .contains(texto);
                })
                .filter(a ->
                        estadoFiltro.isBlank()
                        || estadoFiltro.equalsIgnoreCase(
                                a.getEstadoActual()
                        )
                )
                .toList();
    }

    // ==========================================
    // 18. CONTAR TODAS LAS ASIGNACIONES
    // ==========================================

    public long contarTodas(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .countByRutinaEntrenadorIdEntrenador(
                        idEntrenador
                );
    }

    // ==========================================
    // 19. CONTAR ASIGNACIONES VIGENTES
    // ==========================================

    public long contarVigentes(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .contarRutinasVigentes(
                        idEntrenador,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 20. CONTAR ASIGNACIONES PENDIENTES
    // ==========================================

    public long contarPendientes(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .contarRutinasPendientes(
                        idEntrenador,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 21. CONTAR ASIGNACIONES FINALIZADAS
    // ==========================================

    public long contarFinalizadas(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .contarRutinasFinalizadas(
                        idEntrenador,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 22. CONTAR ASIGNACIONES CANCELADAS
    // ==========================================

    public long contarCanceladas(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .countByRutinaEntrenadorIdEntrenadorAndEstado(
                        idEntrenador,
                        false
                );
    }

    // ==========================================
    // 23. CONTAR CLIENTES CON RUTINA VIGENTE
    // ==========================================

    public long contarClientesConRutinaVigente(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return clienteRutinaRepository
                .contarClientesConRutinaVigente(
                        idEntrenador,
                        LocalDate.now()
                );
    }

    // ==========================================
    // 24. CONTAR PROXIMAS A FINALIZAR
    // ==========================================

    public long contarProximasAFinalizar(
            Integer idEntrenador) {

        return listarProximasAFinalizar(
                idEntrenador
        ).size();
    }

    // ==========================================
    // 25. BLOQUEAR CLIENTE
    // ==========================================

    private Cliente bloquearCliente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        Cliente cliente = entityManager.find(
                Cliente.class,
                idCliente,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "El cliente seleccionado no existe."
            );
        }

        entityManager.refresh(
                cliente,
                LockModeType.PESSIMISTIC_WRITE
        );

        return cliente;
    }

    // ==========================================
    // 26. VERIFICAR CLIENTE ACTIVO
    // ==========================================

    private void verificarClienteActivo(
            Cliente cliente) {

        if (cliente == null
                || cliente.getUsuario() == null
                || !Boolean.TRUE.equals(
                        cliente.getUsuario().getEstado()
                )) {

            throw new IllegalArgumentException(
                    "El cliente seleccionado está inactivo."
            );
        }
    }

    // ==========================================
    // 27. VERIFICAR PROPIEDAD DE LA RUTINA
    // ==========================================

    private void verificarPropiedadRutina(
            Rutina rutina,
            Integer idEntrenador) {

        if (rutina == null
                || rutina.getEntrenador() == null
                || !Objects.equals(
                        rutina.getEntrenador()
                                .getIdEntrenador(),
                        idEntrenador
                )) {

            throw new IllegalArgumentException(
                    "La rutina no existe "
                    + "o no tienes permiso."
            );
        }
    }

    // ==========================================
    // 28. VERIFICAR PROPIEDAD DEL ENTRENADOR
    // ==========================================

    private void verificarPropiedadEntrenador(
            ClienteRutina asignacion,
            Integer idEntrenador) {

        if (asignacion == null
                || asignacion.getRutina() == null
                || asignacion.getRutina()
                        .getEntrenador() == null
                || !Objects.equals(
                        asignacion.getRutina()
                                .getEntrenador()
                                .getIdEntrenador(),
                        idEntrenador
                )) {

            throw new IllegalArgumentException(
                    "La asignación no existe "
                    + "o no tienes permiso."
            );
        }
    }

    // ==========================================
    // 29. VERIFICAR PROPIEDAD DEL CLIENTE
    // ==========================================

    private void verificarPropiedadCliente(
            ClienteRutina asignacion,
            Integer idCliente) {

        if (asignacion == null
                || asignacion.getCliente() == null
                || !Objects.equals(
                        asignacion.getCliente()
                                .getIdCliente(),
                        idCliente
                )) {

            throw new IllegalArgumentException(
                    "La asignación no existe "
                    + "o no tienes permiso."
            );
        }
    }

    // ==========================================
    // 30. VALIDAR FECHA DE INICIO
    // ==========================================

    private void validarFechaInicio(
            LocalDate fechaInicio) {

        if (fechaInicio == null) {

            throw new IllegalArgumentException(
                    "La fecha de inicio es obligatoria."
            );
        }

        if (fechaInicio.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La fecha de inicio no puede "
                    + "ser anterior a hoy."
            );
        }
    }

    // ==========================================
    // 31. VALIDAR IDENTIFICADORES
    // ==========================================

    private void validarIdentificador(
            Integer id,
            String entidad) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de "
                    + entidad
                    + " no es válido."
            );
        }
    }

    // ==========================================
    // 32. NORMALIZAR OBSERVACIONES
    // ==========================================

    private String normalizarObservaciones(
            String observaciones) {

        if (observaciones == null
                || observaciones.isBlank()) {

            return null;
        }

        return observaciones.trim();
    }
}