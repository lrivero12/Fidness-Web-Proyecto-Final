package com.fidness.web.repository;

import com.fidness.web.domain.Clase;

import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClaseRepository
        extends JpaRepository<Clase, Integer> {

    // ==========================================
    // 1. LISTAR CLASES DE UN ENTRENADOR
    // ==========================================

    List<Clase> findByEntrenadorIdEntrenadorOrderByFechaAscHoraInicioAsc(
            Integer idEntrenador
    );

    // ==========================================
    // 2. CONSULTAR CLASES POR ESTADO
    // ==========================================

    List<Clase> findByEstadoOrderByFechaAscHoraInicioAsc(
            String estado
    );

    // ==========================================
    // 3. CONSULTAR CLASES POR FECHA
    // ==========================================

    List<Clase> findByFechaOrderByHoraInicioAsc(
            LocalDate fecha
    );

    // ==========================================
    // 4. CONSULTAR AGENDA SEMANAL
    // ==========================================

    List<Clase> findByEntrenadorIdEntrenadorAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            Integer idEntrenador,
            LocalDate fechaInicio,
            LocalDate fechaFin
    );

    // ==========================================
    // 5. CONSULTAR CLASES FUTURAS
    // ==========================================

    List<Clase> findByEntrenadorIdEntrenadorAndFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(
            Integer idEntrenador,
            LocalDate fecha
    );

    // ==========================================
    // 6. CONSULTAR CLASES DISPONIBLES
    // ==========================================

    List<Clase> findByEstadoAndFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(
            String estado,
            LocalDate fecha
    );

    // ==========================================
    // 7. CONTAR CLASES DE UN ENTRENADOR
    // ==========================================

    long countByEntrenadorIdEntrenador(
            Integer idEntrenador
    );

    // ==========================================
    // 8. BUSCAR CLASE POR PROPIETARIO
    // ==========================================

    Optional<Clase> findByIdClaseAndEntrenadorIdEntrenador(
            Integer idClase,
            Integer idEntrenador
    );

    // ==========================================
    // 9. BLOQUEAR CLASE PARA ESCRITURA
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM Clase c
            WHERE c.idClase = :idClase
            """)
    Optional<Clase> buscarPorIdConBloqueo(
            @Param("idClase") Integer idClase
    );

    // ==========================================
    // 10. BLOQUEAR CLASE DEL ENTRENADOR
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM Clase c
            WHERE c.idClase = :idClase
            AND c.entrenador.idEntrenador = :idEntrenador
            """)
    Optional<Clase> buscarPorIdYEntrenadorConBloqueo(
            @Param("idClase") Integer idClase,
            @Param("idEntrenador") Integer idEntrenador
    );
}