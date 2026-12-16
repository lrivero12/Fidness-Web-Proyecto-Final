package com.fidness.web.repository;

import com.fidness.web.domain.Reserva;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository
        extends JpaRepository<Reserva, Integer> {

    // ==========================================
    // 1. LISTAR RESERVAS DE UN CLIENTE
    // ==========================================

    List<Reserva> findByClienteIdClienteOrderByFechaReservaDesc(
            Integer idCliente
    );

    // ==========================================
    // 2. LISTAR RESERVAS DE UNA CLASE
    // ==========================================

    List<Reserva> findByClaseIdClaseOrderByFechaReservaAsc(
            Integer idClase
    );

    // ==========================================
    // 3. VERIFICAR RESERVAS ACTIVAS DUPLICADAS
    // ==========================================

    boolean existsByClienteIdClienteAndClaseIdClaseAndEstadoIn(
            Integer idCliente,
            Integer idClase,
            List<String> estados
    );

    // ==========================================
    // 4. CONTAR RESERVAS CONFIRMADAS
    // ==========================================

    long countByClaseIdClaseAndEstado(
            Integer idClase,
            String estado
    );

    // ==========================================
    // 5. CONTAR RESERVAS PENDIENTES Y CONFIRMADAS
    // ==========================================

    long countByClaseIdClaseAndEstadoIn(
            Integer idClase,
            List<String> estados
    );

    // ==========================================
    // 6. CONSULTAR SOLICITUDES DE UN ENTRENADOR
    // ==========================================

    List<Reserva> findByClaseEntrenadorIdEntrenadorAndEstadoOrderByFechaReservaAsc(
            Integer idEntrenador,
            String estado
    );

    // ==========================================
    // 7. LISTAR TODAS LAS RESERVAS DEL ENTRENADOR
    // ==========================================

    List<Reserva> findByClaseEntrenadorIdEntrenadorOrderByFechaReservaDesc(
            Integer idEntrenador
    );

    // ==========================================
    // 8. LISTAR ASISTENTES CONFIRMADOS
    // ==========================================

    List<Reserva> findByClaseEntrenadorIdEntrenadorAndEstadoOrderByClaseFechaAscClaseHoraInicioAsc(
            Integer idEntrenador,
            String estado
    );

    // ==========================================
    // 9. CONSULTAR RESERVA PROPIA DEL CLIENTE
    // ==========================================

    Optional<Reserva> findByIdReservaAndClienteIdCliente(
            Integer idReserva,
            Integer idCliente
    );

    // ==========================================
    // 10. CONSULTAR RESERVA DEL ENTRENADOR
    // ==========================================

    Optional<Reserva> findByIdReservaAndClaseEntrenadorIdEntrenador(
            Integer idReserva,
            Integer idEntrenador
    );

    // ==========================================
    // 11. CONSULTAR ID DE CLASE DE UNA RESERVA
    // ==========================================

    @Query("""
            SELECT r.clase.idClase
            FROM Reserva r
            WHERE r.idReserva = :idReserva
            """)
    Optional<Integer> buscarIdClasePorReserva(
            @Param("idReserva") Integer idReserva
    );

    // ==========================================
    // 12. BLOQUEAR RESERVA PARA ESCRITURA
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM Reserva r
            WHERE r.idReserva = :idReserva
            """)
    Optional<Reserva> buscarPorIdConBloqueo(
            @Param("idReserva") Integer idReserva
    );

    // ==========================================
    // 13. BLOQUEAR RESERVA PROPIA DEL CLIENTE
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM Reserva r
            WHERE r.idReserva = :idReserva
            AND r.cliente.idCliente = :idCliente
            """)
    Optional<Reserva> buscarPorIdYClienteConBloqueo(
            @Param("idReserva") Integer idReserva,
            @Param("idCliente") Integer idCliente
    );

    // ==========================================
    // 14. BLOQUEAR RESERVA DEL ENTRENADOR
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM Reserva r
            WHERE r.idReserva = :idReserva
            AND r.clase.entrenador.idEntrenador = :idEntrenador
            """)
    Optional<Reserva> buscarPorIdYEntrenadorConBloqueo(
            @Param("idReserva") Integer idReserva,
            @Param("idEntrenador") Integer idEntrenador
    );

    // ==========================================
    // 15. BLOQUEAR RESERVAS ACTIVAS DE UNA CLASE
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT r
            FROM Reserva r
            WHERE r.clase.idClase = :idClase
            AND r.estado IN :estados
            ORDER BY r.idReserva ASC
            """)
    List<Reserva> buscarReservasActivasConBloqueo(
            @Param("idClase") Integer idClase,
            @Param("estados") List<String> estados
    );
}