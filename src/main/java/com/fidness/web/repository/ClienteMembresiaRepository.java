package com.fidness.web.repository;

import com.fidness.web.domain.ClienteMembresia;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteMembresiaRepository
        extends JpaRepository<ClienteMembresia, Integer> {

    // ==========================================
    // 1. LISTAR TODAS LAS ASIGNACIONES
    // ==========================================

    List<ClienteMembresia> findAllByOrderByFechaInicioDesc();

    // ==========================================
    // 2. CONSULTAR HISTORIAL DE UN CLIENTE
    // ==========================================

    List<ClienteMembresia>
            findByClienteIdClienteOrderByFechaInicioDesc(
                    Integer idCliente
            );

    // ==========================================
    // 3. CONSULTAR ULTIMA MEMBRESIA DEL CLIENTE
    // ==========================================

    Optional<ClienteMembresia>
            findFirstByClienteIdClienteOrderByFechaInicioDescIdClienteMembresiaDesc(
                    Integer idCliente
            );

    // ==========================================
    // 4. CONSULTAR MEMBRESIAS POR ESTADO
    // ==========================================

    List<ClienteMembresia>
            findByEstadoOrderByFechaVencimientoAsc(
                    Boolean estado
            );

    // ==========================================
    // 5. CONSULTAR MEMBRESIAS VIGENTES
    // ==========================================

    @Query("""
        SELECT cm
        FROM ClienteMembresia cm
        WHERE cm.estado = true
        AND cm.fechaInicio <= :fecha
        AND cm.fechaVencimiento >= :fecha
        ORDER BY cm.fechaVencimiento ASC
        """)
    List<ClienteMembresia> findMembresiasVigentes(
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 6. CONSULTAR MEMBRESIA VIGENTE DE UN CLIENTE
    // ==========================================

    @Query("""
        SELECT cm
        FROM ClienteMembresia cm
        WHERE cm.cliente.idCliente = :idCliente
        AND cm.estado = true
        AND cm.fechaInicio <= :fecha
        AND cm.fechaVencimiento >= :fecha
        ORDER BY cm.fechaVencimiento DESC
        """)
    List<ClienteMembresia> findMembresiasVigentesCliente(
            @Param("idCliente") Integer idCliente,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 7. CONSULTAR MEMBRESIAS PROXIMAS A VENCER
    // ==========================================

    @Query("""
        SELECT cm
        FROM ClienteMembresia cm
        WHERE cm.estado = true
        AND cm.fechaInicio <= :hoy
        AND cm.fechaVencimiento BETWEEN :hoy AND :limite
        ORDER BY cm.fechaVencimiento ASC
        """)
    List<ClienteMembresia> findProximasAVencer(
            @Param("hoy") LocalDate hoy,
            @Param("limite") LocalDate limite
    );

    // ==========================================
    // 8. CONSULTAR MEMBRESIAS VENCIDAS
    // ==========================================

    @Query("""
        SELECT cm
        FROM ClienteMembresia cm
        WHERE cm.estado = true
        AND cm.fechaVencimiento < :fecha
        ORDER BY cm.fechaVencimiento DESC
        """)
    List<ClienteMembresia> findMembresiasVencidas(
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 9. VALIDAR SUPERPOSICION DE MEMBRESIAS
    // ==========================================

    @Query("""
        SELECT COUNT(cm)
        FROM ClienteMembresia cm
        WHERE cm.cliente.idCliente = :idCliente
        AND cm.estado = true
        AND cm.fechaInicio <= :fechaFin
        AND cm.fechaVencimiento >= :fechaInicio
        """)
    long contarMembresiasSuperpuestas(
            @Param("idCliente") Integer idCliente,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );

    // ==========================================
    // 10. CONTAR MEMBRESIAS VIGENTES
    // ==========================================

    @Query("""
        SELECT COUNT(cm)
        FROM ClienteMembresia cm
        WHERE cm.estado = true
        AND cm.fechaInicio <= :fecha
        AND cm.fechaVencimiento >= :fecha
        """)
    long contarMembresiasVigentes(
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 11. CONTAR ASIGNACIONES POR PLAN
    // ==========================================

    long countByMembresiaIdMembresia(
            Integer idMembresia
    );
}