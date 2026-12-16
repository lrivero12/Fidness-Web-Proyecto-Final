package com.fidness.web.service;

import com.fidness.web.domain.Clase;
import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.Reserva;
import com.fidness.web.domain.Entrenador;

import com.fidness.web.repository.ClaseRepository;
import com.fidness.web.repository.ClienteRepository;
import com.fidness.web.repository.ReservaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService {

    // ==========================================
    // 1. CONSTANTES
    // ==========================================

    private static final String PROGRAMADA = "PROGRAMADA";

    private static final String PENDIENTE = "PENDIENTE";

    private static final String CONFIRMADA = "CONFIRMADA";

    private static final String RECHAZADA = "RECHAZADA";

    private static final String CANCELADA = "CANCELADA";

    private static final List<String> ESTADOS_ACTIVOS =
            List.of(PENDIENTE, CONFIRMADA);

    // ==========================================
    // 2. DEPENDENCIAS
    // ==========================================

    private final ReservaRepository reservaRepository;

    private final ClaseRepository claseRepository;

    private final ClienteRepository clienteRepository;

    // ==========================================
    // 3. CONSTRUCTOR
    // ==========================================

    public ReservaService(
            ReservaRepository reservaRepository,
            ClaseRepository claseRepository,
            ClienteRepository clienteRepository) {

        this.reservaRepository = reservaRepository;
        this.claseRepository = claseRepository;
        this.clienteRepository = clienteRepository;
    }

    // ==========================================
    // 4. CONSULTAR CLASES DISPONIBLES
    // ==========================================

    @Transactional(readOnly = true)
    public List<Clase> listarClasesDisponibles() {

        LocalDateTime ahora = LocalDateTime.now();

        return claseRepository
                .findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(
                        PROGRAMADA,
                        ahora.toLocalDate()
                )
                .stream()
                .filter(clase -> clase.getFecha() != null)
                .filter(clase -> clase.getHoraInicio() != null)
                .filter(clase -> entrenadorActivo(
                        clase.getEntrenador()
                ))
                .filter(clase -> LocalDateTime.of(
                        clase.getFecha(),
                        clase.getHoraInicio()
                ).isAfter(ahora))
                .toList();
    }

    // ==========================================
    // 5. CONSULTAR RESERVAS DE UN CLIENTE
    // ==========================================

    @Transactional(readOnly = true)
    public List<Reserva> listarReservasCliente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return reservaRepository
                .findByClienteIdClienteOrderByFechaReservaDesc(
                        idCliente
                );
    }

    // ==========================================
    // 6. CONSULTAR RESERVAS DE UNA CLASE
    // ==========================================

    @Transactional(readOnly = true)
    public List<Reserva> listarReservasClase(
            Integer idClase) {

        validarIdentificador(
                idClase,
                "clase"
        );

        return reservaRepository
                .findByClaseIdClaseOrderByFechaReservaAsc(
                        idClase
                );
    }

    // ==========================================
    // 7. CONSULTAR SOLICITUDES PENDIENTES
    // ==========================================

    @Transactional(readOnly = true)
    public List<Reserva> listarSolicitudesPendientes(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return reservaRepository
                .findByClaseEntrenadorIdEntrenadorAndEstadoOrderByFechaReservaAsc(
                        idEntrenador,
                        PENDIENTE
                );
    }

    // ==========================================
    // 8. CONSULTAR RESERVAS DEL ENTRENADOR
    // ==========================================

    @Transactional(readOnly = true)
    public List<Reserva> listarReservasEntrenador(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        return reservaRepository
                .findByClaseEntrenadorIdEntrenadorOrderByFechaReservaDesc(
                        idEntrenador
                );
    }

    // ==========================================
    // 9. CONTAR CUPOS OCUPADOS
    // ==========================================

    @Transactional(readOnly = true)
    public long contarCuposOcupados(
            Integer idClase) {

        validarIdentificador(
                idClase,
                "clase"
        );

        return reservaRepository
                .countByClaseIdClaseAndEstadoIn(
                        idClase,
                        ESTADOS_ACTIVOS
                );
    }

    // ==========================================
    // 10. CONSULTAR CUPOS DISPONIBLES
    // ==========================================

    @Transactional(readOnly = true)
    public long consultarCuposDisponibles(
            Integer idClase) {

        validarIdentificador(
                idClase,
                "clase"
        );

        Clase clase = claseRepository
                .findById(idClase)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La clase solicitada no existe."
                        )
                );

        if (clase.getCapacidadMaxima() == null
                || clase.getCapacidadMaxima() <= 0) {

            return 0;
        }

        long ocupados = contarCuposOcupados(idClase);

        return Math.max(
                0,
                clase.getCapacidadMaxima() - ocupados
        );
    }

    // ==========================================
    // 11. REGISTRAR RESERVA CON BLOQUEO
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Reserva registrarReserva(
            Integer idCliente,
            Integer idClase) {

        // ==========================================
        // 11.1. VALIDAR IDENTIFICADORES
        // ==========================================

        validarIdentificador(
                idCliente,
                "cliente"
        );

        validarIdentificador(
                idClase,
                "clase"
        );

        // ==========================================
        // 11.2. BLOQUEAR CLASE
        // ==========================================

        Clase clase = claseRepository
                .buscarPorIdConBloqueo(idClase)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La clase seleccionada no está disponible."
                        )
                );

        // El bloqueo se mantiene hasta finalizar
        // la transaccion.

        // ==========================================
        // 11.3. VALIDAR CLIENTE
        // ==========================================

        Cliente cliente = clienteRepository
                .findById(idCliente)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El cliente solicitado no está disponible."
                        )
                );

        verificarClienteActivo(cliente);

        // ==========================================
        // 11.4. VALIDAR ESTADO DE LA CLASE
        // ==========================================

        if (!PROGRAMADA.equals(clase.getEstado())) {

            throw new IllegalArgumentException(
                    "La clase no está disponible para reservas."
            );
        }

        // ==========================================
        // 11.5. VALIDAR ENTRENADOR ACTIVO
        // ==========================================

        if (!entrenadorActivo(
                clase.getEntrenador())) {

            throw new IllegalArgumentException(
                    "La clase no está disponible para reservas."
            );
        }

        // ==========================================
        // 11.6. VALIDAR FECHA Y HORA
        // ==========================================

        if (!obtenerInicioClase(clase)
                .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "No puedes reservar una clase que ya comenzó."
            );
        }

        // ==========================================
        // 11.7. VALIDAR CAPACIDAD
        // ==========================================

        if (clase.getCapacidadMaxima() == null
                || clase.getCapacidadMaxima() <= 0) {

            throw new IllegalArgumentException(
                    "La clase no tiene una capacidad válida."
            );
        }

        // ==========================================
        // 11.8. CONSULTAR RESERVAS ACTIVAS
        //       CON BLOQUEO
        // ==========================================

        List<Reserva> reservasActivas =
                reservaRepository
                        .buscarReservasActivasConBloqueo(
                                idClase,
                                ESTADOS_ACTIVOS
                        );

        // ==========================================
        // 11.9. PREVENIR RESERVAS DUPLICADAS
        // ==========================================

        boolean reservaExistente =
                reservasActivas.stream()
                        .anyMatch(reserva ->
                                reserva.getCliente() != null
                                && Objects.equals(
                                        reserva.getCliente()
                                                .getIdCliente(),
                                        idCliente
                                )
                        );

        if (reservaExistente) {

            throw new IllegalArgumentException(
                    "Ya tienes una reserva activa para esta clase."
            );
        }

        // ==========================================
        // 11.10. VERIFICAR CUPOS DISPONIBLES
        // ==========================================

        long cuposOcupados = reservasActivas.size();

        if (cuposOcupados
                >= clase.getCapacidadMaxima()) {

            throw new IllegalArgumentException(
                    "La clase ya alcanzó su capacidad máxima."
            );
        }

        // ==========================================
        // 11.11. REGISTRAR RESERVA
        // ==========================================

        Reserva reserva = new Reserva();

        reserva.setCliente(cliente);
        reserva.setClase(clase);
        reserva.setEstado(PENDIENTE);

        return reservaRepository.saveAndFlush(reserva);
    }

    // ==========================================
    // 12. CANCELAR RESERVA DEL CLIENTE
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelarReservaCliente(
            Integer idReserva,
            Integer idCliente) {

        // ==========================================
        // 12.1. VALIDAR Y BLOQUEAR REGISTROS
        // ==========================================

        Reserva reserva =
                buscarReservaClienteConBloqueo(
                        idReserva,
                        idCliente
                );

        verificarClienteActivo(
                reserva.getCliente()
        );

        // ==========================================
        // 12.2. VALIDAR ESTADO
        // ==========================================

        if (!ESTADOS_ACTIVOS.contains(
                reserva.getEstado())) {

            throw new IllegalArgumentException(
                    "Esta reserva ya no puede cancelarse."
            );
        }

        // ==========================================
        // 12.3. VALIDAR FECHA
        // ==========================================

        LocalDateTime inicioClase =
                obtenerInicioClase(
                        reserva.getClase()
                );

        if (!inicioClase.isAfter(
                LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "No puedes cancelar una reserva "
                    + "de una clase que ya comenzó."
            );
        }

        // ==========================================
        // 12.4. CANCELAR RESERVA
        // ==========================================

        reserva.setEstado(CANCELADA);

        reservaRepository.saveAndFlush(reserva);
    }

    // ==========================================
    // 13. CONFIRMAR RESERVA
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void confirmarReserva(
            Integer idReserva,
            Integer idEntrenador) {

        // ==========================================
        // 13.1. VALIDAR Y BLOQUEAR REGISTROS
        // ==========================================

        Reserva reserva =
                buscarReservaEntrenadorConBloqueo(
                        idReserva,
                        idEntrenador
                );

        // ==========================================
        // 13.2. VALIDAR ESTADO
        // ==========================================

        if (!PENDIENTE.equals(
                reserva.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden confirmar reservas pendientes."
            );
        }

        // ==========================================
        // 13.3. VALIDAR CLIENTE ACTIVO
        // ==========================================

        verificarClienteActivo(
                reserva.getCliente()
        );

        // ==========================================
        // 13.4. VALIDAR CLASE
        // ==========================================

        Clase clase = reserva.getClase();

        if (!PROGRAMADA.equals(
                clase.getEstado())) {

            throw new IllegalArgumentException(
                    "La clase ya no se encuentra programada."
            );
        }

        // ==========================================
        // 13.5. VALIDAR FECHA Y HORA
        // ==========================================

        if (!obtenerInicioClase(clase)
                .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "No se puede confirmar una clase que ya comenzó."
            );
        }

        // ==========================================
        // 13.6. VALIDAR CAPACIDAD ACTUAL
        // ==========================================

        if (clase.getCapacidadMaxima() == null
                || clase.getCapacidadMaxima() <= 0) {

            throw new IllegalArgumentException(
                    "La clase no tiene una capacidad válida."
            );
        }

        List<Reserva> reservasActivas =
                reservaRepository
                        .buscarReservasActivasConBloqueo(
                                clase.getIdClase(),
                                ESTADOS_ACTIVOS
                        );

        if (reservasActivas.size()
                > clase.getCapacidadMaxima()) {

            throw new IllegalArgumentException(
                    "La clase presenta una inconsistencia "
                    + "en su capacidad de reservas."
            );
        }

        // La reserva pendiente ya ocupa un cupo.
        // Confirmarla no incrementa la ocupacion.

        // ==========================================
        // 13.7. CONFIRMAR RESERVA
        // ==========================================

        reserva.setEstado(CONFIRMADA);

        reservaRepository.saveAndFlush(reserva);
    }

    // ==========================================
    // 14. RECHAZAR RESERVA
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void rechazarReserva(
            Integer idReserva,
            Integer idEntrenador) {

        Reserva reserva =
                buscarReservaEntrenadorConBloqueo(
                        idReserva,
                        idEntrenador
                );

        if (!PENDIENTE.equals(
                reserva.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden rechazar reservas pendientes."
            );
        }

        reserva.setEstado(RECHAZADA);

        reservaRepository.saveAndFlush(reserva);
    }

    // ==========================================
    // 15. BUSCAR RESERVA DEL CLIENTE
    //     CON BLOQUEO
    // ==========================================

    private Reserva buscarReservaClienteConBloqueo(
            Integer idReserva,
            Integer idCliente) {

        validarIdentificador(
                idReserva,
                "reserva"
        );

        validarIdentificador(
                idCliente,
                "cliente"
        );

        // ==========================================
        // 15.1. IDENTIFICAR CLASE
        // ==========================================

        Integer idClase =
                obtenerIdClaseReserva(idReserva);

        // ==========================================
        // 15.2. BLOQUEAR PRIMERO LA CLASE
        // ==========================================

        claseRepository
                .buscarPorIdConBloqueo(idClase)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La reserva solicitada no está disponible."
                        )
                );

        // ==========================================
        // 15.3. BLOQUEAR RESERVA AUTORIZADA
        // ==========================================

        Reserva reserva = reservaRepository
                .buscarPorIdYClienteConBloqueo(
                        idReserva,
                        idCliente
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La reserva solicitada no está disponible."
                        )
                );

        // ==========================================
        // 15.4. VERIFICAR INTEGRIDAD Y PROPIEDAD
        // ==========================================

        if (reserva.getClase() == null
                || reserva.getCliente() == null
                || !Objects.equals(
                        reserva.getClase().getIdClase(),
                        idClase
                )
                || !Objects.equals(
                        reserva.getCliente().getIdCliente(),
                        idCliente
                )) {

            throw new IllegalArgumentException(
                    "La reserva solicitada no está disponible."
            );
        }

        return reserva;
    }

    // ==========================================
    // 16. BUSCAR RESERVA DEL ENTRENADOR
    //     CON BLOQUEO
    // ==========================================

    private Reserva buscarReservaEntrenadorConBloqueo(
            Integer idReserva,
            Integer idEntrenador) {

        validarIdentificador(
                idReserva,
                "reserva"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        // ==========================================
        // 16.1. IDENTIFICAR CLASE
        // ==========================================

        Integer idClase =
                obtenerIdClaseReserva(idReserva);

        // ==========================================
        // 16.2. BLOQUEAR CLASE AUTORIZADA
        // ==========================================

        Clase clase = claseRepository
                .buscarPorIdYEntrenadorConBloqueo(
                        idClase,
                        idEntrenador
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La reserva solicitada no está disponible."
                        )
                );

        // ==========================================
        // 16.3. VALIDAR ENTRENADOR ACTIVO
        // ==========================================

        if (!entrenadorActivo(
                clase.getEntrenador())) {

            throw new IllegalArgumentException(
                    "La cuenta del entrenador no está disponible."
            );
        }

        // ==========================================
        // 16.4. BLOQUEAR RESERVA AUTORIZADA
        // ==========================================

        Reserva reserva = reservaRepository
                .buscarPorIdYEntrenadorConBloqueo(
                        idReserva,
                        idEntrenador
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La reserva solicitada no está disponible."
                        )
                );

        // ==========================================
        // 16.5. VERIFICAR INTEGRIDAD Y PROPIEDAD
        // ==========================================

        if (reserva.getClase() == null
                || reserva.getClase().getEntrenador() == null
                || !Objects.equals(
                        reserva.getClase().getIdClase(),
                        idClase
                )
                || !Objects.equals(
                        reserva.getClase()
                                .getEntrenador()
                                .getIdEntrenador(),
                        idEntrenador
                )) {

            throw new IllegalArgumentException(
                    "La reserva solicitada no está disponible."
            );
        }

        return reserva;
    }

    // ==========================================
    // 17. OBTENER ID DE CLASE DE UNA RESERVA
    // ==========================================

    private Integer obtenerIdClaseReserva(
            Integer idReserva) {

        return reservaRepository
                .buscarIdClasePorReserva(idReserva)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La reserva solicitada no está disponible."
                        )
                );
    }

    // ==========================================
    // 18. VALIDAR IDENTIFICADORES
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
    // 19. VALIDAR CLIENTE ACTIVO
    // ==========================================

    private void verificarClienteActivo(
            Cliente cliente) {

        if (cliente == null
                || cliente.getUsuario() == null
                || !Boolean.TRUE.equals(
                        cliente.getUsuario().getEstado()
                )) {

            throw new IllegalArgumentException(
                    "La cuenta del cliente no está disponible."
            );
        }
    }

    // ==========================================
    // 20. VALIDAR ENTRENADOR ACTIVO
    // ==========================================

    private boolean entrenadorActivo(
            Entrenador entrenador) {

        return entrenador != null
                && entrenador.getUsuario() != null
                && Boolean.TRUE.equals(
                        entrenador.getUsuario().getEstado()
                );
    }

    // ==========================================
    // 21. OBTENER FECHA Y HORA DE LA CLASE
    // ==========================================

    private LocalDateTime obtenerInicioClase(
            Clase clase) {

        if (clase == null
                || clase.getFecha() == null
                || clase.getHoraInicio() == null) {

            throw new IllegalArgumentException(
                    "La clase no tiene una fecha y hora válidas."
            );
        }

        return LocalDateTime.of(
                clase.getFecha(),
                clase.getHoraInicio()
        );
    }
}