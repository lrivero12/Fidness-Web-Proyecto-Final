package com.fidness.web.service;

import com.fidness.web.domain.Clase;
import com.fidness.web.domain.Entrenador;
import com.fidness.web.domain.Reserva;

import com.fidness.web.repository.ClaseRepository;
import com.fidness.web.repository.EntrenadorRepository;
import com.fidness.web.repository.ReservaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaseService {

    // ==========================================
    // 1. CONSTANTES
    // ==========================================

    private static final String PROGRAMADA = "PROGRAMADA";

    private static final String CANCELADA = "CANCELADA";

    private static final String PENDIENTE = "PENDIENTE";

    private static final String CONFIRMADA = "CONFIRMADA";

    private static final List<String> ESTADOS_RESERVAS_ACTIVAS =
            List.of(PENDIENTE, CONFIRMADA);

    // ==========================================
    // 2. DEPENDENCIAS
    // ==========================================

    private final ClaseRepository claseRepository;

    private final EntrenadorRepository entrenadorRepository;

    private final ReservaRepository reservaRepository;

    // ==========================================
    // 3. CONSTRUCTOR
    // ==========================================

    public ClaseService(
            ClaseRepository claseRepository,
            EntrenadorRepository entrenadorRepository,
            ReservaRepository reservaRepository) {

        this.claseRepository = claseRepository;

        this.entrenadorRepository = entrenadorRepository;

        this.reservaRepository = reservaRepository;
    }

    // ==========================================
    // 4. LISTAR CLASES DEL ENTRENADOR
    // ==========================================

    @Transactional(readOnly = true)
    public List<Clase> listarClases(
            Integer idEntrenador) {

        obtenerEntrenadorActivo(idEntrenador);

        return claseRepository
                .findByEntrenadorIdEntrenadorOrderByFechaAscHoraInicioAsc(
                        idEntrenador
                );
    }

    // ==========================================
    // 5. BUSCAR CLASE DEL ENTRENADOR
    // ==========================================

    @Transactional(readOnly = true)
    public Clase buscarClase(
            Integer idClase,
            Integer idEntrenador) {

        validarIdentificador(
                idClase,
                "clase"
        );

        obtenerEntrenadorActivo(idEntrenador);

        return claseRepository
                .findByIdClaseAndEntrenadorIdEntrenador(
                        idClase,
                        idEntrenador
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La clase solicitada no está disponible."
                        )
                );
    }

    // ==========================================
    // 6. REGISTRAR UNA CLASE
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Clase registrarClase(
            Integer idEntrenador,
            String nombre,
            String descripcion,
            LocalDate fecha,
            LocalTime horaInicio,
            Integer duracionMinutos,
            Integer capacidadMaxima) {

        // ==========================================
        // 6.1. VALIDAR ENTRENADOR
        // ==========================================

        Entrenador entrenador =
                obtenerEntrenadorActivo(idEntrenador);

        // ==========================================
        // 6.2. VALIDAR DATOS
        // ==========================================

        validarDatos(
                nombre,
                fecha,
                horaInicio,
                duracionMinutos,
                capacidadMaxima
        );

        validarHorario(
                fecha,
                horaInicio,
                duracionMinutos
        );

        // ==========================================
        // 6.3. CREAR CLASE
        // ==========================================

        Clase clase = new Clase();

        clase.setNombre(nombre.trim());

        clase.setDescripcion(
                normalizarDescripcion(descripcion)
        );

        clase.setFecha(fecha);

        clase.setHoraInicio(horaInicio);

        clase.setDuracionMinutos(duracionMinutos);

        clase.setCapacidadMaxima(capacidadMaxima);

        clase.setEntrenador(entrenador);

        clase.setEstado(PROGRAMADA);

        // ==========================================
        // 6.4. GUARDAR CLASE
        // ==========================================

        return claseRepository.saveAndFlush(clase);
    }

    // ==========================================
    // 7. ACTUALIZAR UNA CLASE CON BLOQUEO
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Clase actualizarClase(
            Integer idClase,
            Integer idEntrenador,
            String nombre,
            String descripcion,
            LocalDate fecha,
            LocalTime horaInicio,
            Integer duracionMinutos,
            Integer capacidadMaxima) {

        // ==========================================
        // 7.1. BLOQUEAR CLASE AUTORIZADA
        // ==========================================

        Clase clase = buscarClaseConBloqueo(
                idClase,
                idEntrenador
        );

        // ==========================================
        // 7.2. VALIDAR ESTADO
        // ==========================================

        if (!PROGRAMADA.equals(clase.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden editar clases programadas."
            );
        }

        // ==========================================
        // 7.3. VALIDAR QUE NO HAYA COMENZADO
        // ==========================================

        verificarClaseFutura(clase);

        // ==========================================
        // 7.4. VALIDAR NUEVOS DATOS
        // ==========================================

        validarDatos(
                nombre,
                fecha,
                horaInicio,
                duracionMinutos,
                capacidadMaxima
        );

        validarHorario(
                fecha,
                horaInicio,
                duracionMinutos
        );

        // ==========================================
        // 7.5. BLOQUEAR RESERVAS ACTIVAS
        // ==========================================

        List<Reserva> reservasActivas =
                reservaRepository
                        .buscarReservasActivasConBloqueo(
                                idClase,
                                ESTADOS_RESERVAS_ACTIVAS
                        );

        long cuposOcupados = reservasActivas.size();

        // ==========================================
        // 7.6. VALIDAR NUEVA CAPACIDAD
        // ==========================================

        if (capacidadMaxima < cuposOcupados) {

            throw new IllegalArgumentException(
                    "No puedes reducir la capacidad máxima a "
                    + capacidadMaxima
                    + " porque la clase tiene "
                    + cuposOcupados
                    + " reservas activas."
            );
        }

        // ==========================================
        // 7.7. DETECTAR CAMBIOS DE HORARIO
        // ==========================================

        boolean cambioHorario =
                !Objects.equals(
                        clase.getFecha(),
                        fecha
                )
                || !Objects.equals(
                        clase.getHoraInicio(),
                        horaInicio
                )
                || !Objects.equals(
                        clase.getDuracionMinutos(),
                        duracionMinutos
                );

        // ==========================================
        // 7.8. PROTEGER RESERVAS EXISTENTES
        // ==========================================

        if (cambioHorario && !reservasActivas.isEmpty()) {

            throw new IllegalArgumentException(
                    "No puedes modificar la fecha, hora o duración "
                    + "de una clase que tiene reservas activas. "
                    + "Debes cancelar la clase y programar una nueva."
            );
        }

        // ==========================================
        // 7.9. ACTUALIZAR DATOS PERMITIDOS
        // ==========================================

        clase.setNombre(nombre.trim());

        clase.setDescripcion(
                normalizarDescripcion(descripcion)
        );

        clase.setFecha(fecha);

        clase.setHoraInicio(horaInicio);

        clase.setDuracionMinutos(duracionMinutos);

        clase.setCapacidadMaxima(capacidadMaxima);

        // ==========================================
        // 7.10. GUARDAR CAMBIOS
        // ==========================================

        return claseRepository.saveAndFlush(clase);
    }

    // ==========================================
    // 8. CANCELAR CLASE CON BLOQUEO
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancelarClase(
            Integer idClase,
            Integer idEntrenador) {

        // ==========================================
        // 8.1. BLOQUEAR CLASE AUTORIZADA
        // ==========================================

        Clase clase = buscarClaseConBloqueo(
                idClase,
                idEntrenador
        );

        // ==========================================
        // 8.2. VALIDAR ESTADO
        // ==========================================

        if (!PROGRAMADA.equals(clase.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden cancelar clases programadas."
            );
        }

        // ==========================================
        // 8.3. VALIDAR FECHA Y HORA
        // ==========================================

        verificarClaseFutura(clase);

        // ==========================================
        // 8.4. BLOQUEAR RESERVAS ACTIVAS
        // ==========================================

        List<Reserva> reservasActivas =
                reservaRepository
                        .buscarReservasActivasConBloqueo(
                                idClase,
                                ESTADOS_RESERVAS_ACTIVAS
                        );

        // ==========================================
        // 8.5. CANCELAR RESERVAS ASOCIADAS
        // ==========================================

        for (Reserva reserva : reservasActivas) {

            reserva.setEstado(CANCELADA);
        }

        if (!reservasActivas.isEmpty()) {

            reservaRepository.saveAll(reservasActivas);
        }

        // ==========================================
        // 8.6. CANCELAR CLASE
        // ==========================================

        clase.setEstado(CANCELADA);

        claseRepository.saveAndFlush(clase);

        // Tanto la clase como sus reservas se
        // modifican dentro de la misma transaccion.
        //
        // Si ocurre un error, se ejecuta rollback.
    }

    // ==========================================
    // 9. CONSULTAR AGENDA SEMANAL
    // ==========================================

    @Transactional(readOnly = true)
    public List<Clase> consultarAgenda(
            Integer idEntrenador,
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        obtenerEntrenadorActivo(idEntrenador);

        if (fechaInicio == null
                || fechaFin == null
                || fechaFin.isBefore(fechaInicio)) {

            throw new IllegalArgumentException(
                    "El rango de fechas no es válido."
            );
        }

        return claseRepository
                .findByEntrenadorIdEntrenadorAndFechaBetweenOrderByFechaAscHoraInicioAsc(
                        idEntrenador,
                        fechaInicio,
                        fechaFin
                );
    }

    // ==========================================
    // 10. BUSCAR CLASE AUTORIZADA CON BLOQUEO
    // ==========================================

    private Clase buscarClaseConBloqueo(
            Integer idClase,
            Integer idEntrenador) {

        validarIdentificador(
                idClase,
                "clase"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        // ==========================================
        // 10.1. BLOQUEAR CLASE
        // ==========================================

        Clase clase = claseRepository
                .buscarPorIdYEntrenadorConBloqueo(
                        idClase,
                        idEntrenador
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La clase solicitada no está disponible."
                        )
                );

        // ==========================================
        // 10.2. VALIDAR PROPIEDAD
        // ==========================================

        if (clase.getEntrenador() == null
                || !Objects.equals(
                        clase.getEntrenador()
                                .getIdEntrenador(),
                        idEntrenador
                )) {

            throw new IllegalArgumentException(
                    "La clase solicitada no está disponible."
            );
        }

        // ==========================================
        // 10.3. VALIDAR ENTRENADOR ACTIVO
        // ==========================================

        verificarEntrenadorActivo(
                clase.getEntrenador()
        );

        return clase;
    }

    // ==========================================
    // 11. OBTENER ENTRENADOR ACTIVO
    // ==========================================

    private Entrenador obtenerEntrenadorActivo(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        Entrenador entrenador = entrenadorRepository
                .findById(idEntrenador)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El entrenador no está disponible."
                        )
                );

        verificarEntrenadorActivo(entrenador);

        return entrenador;
    }

    // ==========================================
    // 12. VALIDAR ESTADO DEL ENTRENADOR
    // ==========================================

    private void verificarEntrenadorActivo(
            Entrenador entrenador) {

        if (entrenador == null
                || entrenador.getUsuario() == null
                || !Boolean.TRUE.equals(
                        entrenador.getUsuario().getEstado()
                )) {

            throw new IllegalArgumentException(
                    "La cuenta del entrenador no está disponible."
            );
        }
    }

    // ==========================================
    // 13. VALIDAR IDENTIFICADORES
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
    // 14. VALIDAR DATOS DE LA CLASE
    // ==========================================

    private void validarDatos(
            String nombre,
            LocalDate fecha,
            LocalTime horaInicio,
            Integer duracionMinutos,
            Integer capacidadMaxima) {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la clase es obligatorio."
            );
        }

        if (nombre.trim().length() > 100) {

            throw new IllegalArgumentException(
                    "El nombre no puede superar los 100 caracteres."
            );
        }

        if (fecha == null || horaInicio == null) {

            throw new IllegalArgumentException(
                    "Debes indicar la fecha y hora de la clase."
            );
        }

        if (duracionMinutos == null
                || duracionMinutos <= 0) {

            throw new IllegalArgumentException(
                    "La duración debe ser mayor que cero."
            );
        }

        if (capacidadMaxima == null
                || capacidadMaxima <= 0) {

            throw new IllegalArgumentException(
                    "La capacidad máxima debe ser mayor que cero."
            );
        }
    }

    // ==========================================
    // 15. VALIDAR FECHA Y HORARIO
    // ==========================================

    private void validarHorario(
            LocalDate fecha,
            LocalTime horaInicio,
            Integer duracionMinutos) {

        LocalDateTime inicio = LocalDateTime.of(
                fecha,
                horaInicio
        );

        if (!inicio.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "La clase debe programarse para una "
                    + "fecha y hora futuras."
            );
        }

        LocalDateTime fin =
                inicio.plusMinutes(duracionMinutos);

        if (!fin.toLocalDate().equals(fecha)) {

            throw new IllegalArgumentException(
                    "La clase debe comenzar y finalizar el mismo día."
            );
        }
    }

    // ==========================================
    // 16. VERIFICAR QUE LA CLASE SEA FUTURA
    // ==========================================

    private void verificarClaseFutura(
            Clase clase) {

        if (clase == null
                || clase.getFecha() == null
                || clase.getHoraInicio() == null) {

            throw new IllegalArgumentException(
                    "La clase no tiene una fecha y hora válidas."
            );
        }

        LocalDateTime inicio = LocalDateTime.of(
                clase.getFecha(),
                clase.getHoraInicio()
        );

        if (!inicio.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "No se puede modificar o cancelar "
                    + "una clase que ya comenzó."
            );
        }
    }

    // ==========================================
    // 17. NORMALIZAR DESCRIPCION
    // ==========================================

    private String normalizarDescripcion(
            String descripcion) {

        if (descripcion == null
                || descripcion.isBlank()) {

            return null;
        }

        return descripcion.trim();
    }
}