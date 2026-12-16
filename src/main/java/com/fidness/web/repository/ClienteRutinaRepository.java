package com.fidness.web.repository;

import com.fidness.web.domain.ClienteRutina;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRutinaRepository
        extends JpaRepository<ClienteRutina, Integer> {

    // ==========================================
    // 1. LISTAR TODAS LAS ASIGNACIONES
    // ==========================================

    List<ClienteRutina>
            findAllByOrderByFechaAsignacionDesc();

    // ==========================================
    // 2. LISTAR HISTORIAL DE UN CLIENTE
    // ==========================================

    List<ClienteRutina>
            findByClienteIdClienteOrderByFechaInicioDesc(
                    Integer idCliente
            );

    // ==========================================
    // 3. LISTAR ASIGNACIONES DEL ENTRENADOR
    // ==========================================

    List<ClienteRutina>
            findByRutinaEntrenadorIdEntrenadorOrderByFechaAsignacionDesc(
                    Integer idEntrenador
            );

    // ==========================================
    // 4. LISTAR ASIGNACIONES DE UNA RUTINA
    // ==========================================

    List<ClienteRutina>
            findByRutinaIdRutinaOrderByFechaAsignacionDesc(
                    Integer idRutina
            );

    // ==========================================
    // 5. BUSCAR ASIGNACION POR ENTRENADOR
    // ==========================================

    Optional<ClienteRutina>
            findByIdClienteRutinaAndRutinaEntrenadorIdEntrenador(
                    Integer idClienteRutina,
                    Integer idEntrenador
            );

    // ==========================================
    // 6. BUSCAR ASIGNACION POR CLIENTE
    // ==========================================

    Optional<ClienteRutina>
            findByIdClienteRutinaAndClienteIdCliente(
                    Integer idClienteRutina,
                    Integer idCliente
            );

    // ==========================================
    // 7. OBTENER ULTIMA RUTINA DEL CLIENTE
    // ==========================================

    Optional<ClienteRutina>
            findFirstByClienteIdClienteOrderByFechaInicioDescIdClienteRutinaDesc(
                    Integer idCliente
            );

    // ==========================================
    // 8. LISTAR RUTINAS VIGENTES DEL CLIENTE
    // ==========================================

    @Query("""
            SELECT cr
            FROM ClienteRutina cr
            WHERE cr.cliente.idCliente = :idCliente
            AND cr.estado = true
            AND cr.fechaInicio <= :fecha
            AND cr.fechaFin >= :fecha
            ORDER BY cr.fechaInicio DESC,
                     cr.idClienteRutina DESC
            """)
    List<ClienteRutina> findRutinasVigentesCliente(
            @Param("idCliente") Integer idCliente,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 9. LISTAR RUTINAS VIGENTES DEL ENTRENADOR
    // ==========================================

    @Query("""
            SELECT cr
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaInicio <= :fecha
            AND cr.fechaFin >= :fecha
            ORDER BY cr.fechaFin ASC
            """)
    List<ClienteRutina> findRutinasVigentesEntrenador(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 10. LISTAR RUTINAS PENDIENTES DEL CLIENTE
    // ==========================================

    @Query("""
            SELECT cr
            FROM ClienteRutina cr
            WHERE cr.cliente.idCliente = :idCliente
            AND cr.estado = true
            AND cr.fechaInicio > :fecha
            ORDER BY cr.fechaInicio ASC
            """)
    List<ClienteRutina> findRutinasPendientesCliente(
            @Param("idCliente") Integer idCliente,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 11. LISTAR RUTINAS PROXIMAS A FINALIZAR
    // ==========================================

    @Query("""
            SELECT cr
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaInicio <= :hoy
            AND cr.fechaFin BETWEEN :hoy AND :limite
            ORDER BY cr.fechaFin ASC
            """)
    List<ClienteRutina> findProximasAFinalizar(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("hoy") LocalDate hoy,
            @Param("limite") LocalDate limite
    );

    // ==========================================
    // 12. LISTAR RUTINAS FINALIZADAS
    // ==========================================

    @Query("""
            SELECT cr
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaFin < :fecha
            ORDER BY cr.fechaFin DESC
            """)
    List<ClienteRutina> findRutinasFinalizadas(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 13. VALIDAR PERIODOS SUPERPUESTOS
    // ==========================================

    @Query("""
            SELECT COUNT(cr)
            FROM ClienteRutina cr
            WHERE cr.cliente.idCliente = :idCliente
            AND cr.estado = true
            AND cr.fechaInicio <= :fechaFin
            AND cr.fechaFin >= :fechaInicio
            """)
    long contarRutinasSuperpuestas(
            @Param("idCliente") Integer idCliente,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin
    );

    // ==========================================
    // 14. CONTAR ASIGNACIONES DE UNA RUTINA
    // ==========================================

    long countByRutinaIdRutina(
            Integer idRutina
    );

    // ==========================================
    // 15. VERIFICAR SI UNA RUTINA FUE ASIGNADA
    // ==========================================

    boolean existsByRutinaIdRutina(
            Integer idRutina
    );

    // ==========================================
    // 16. CONTAR ASIGNACIONES DEL CLIENTE
    // ==========================================

    long countByClienteIdCliente(
            Integer idCliente
    );

    // ==========================================
    // 17. CONTAR ASIGNACIONES DEL ENTRENADOR
    // ==========================================

    long countByRutinaEntrenadorIdEntrenador(
            Integer idEntrenador
    );

    // ==========================================
    // 18. CONTAR ASIGNACIONES VIGENTES
    // ==========================================

    @Query("""
            SELECT COUNT(cr)
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaInicio <= :fecha
            AND cr.fechaFin >= :fecha
            """)
    long contarRutinasVigentes(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 19. CONTAR ASIGNACIONES PENDIENTES
    // ==========================================

    @Query("""
            SELECT COUNT(cr)
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaInicio > :fecha
            """)
    long contarRutinasPendientes(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 20. CONTAR ASIGNACIONES FINALIZADAS
    // ==========================================

    @Query("""
            SELECT COUNT(cr)
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaFin < :fecha
            """)
    long contarRutinasFinalizadas(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("fecha") LocalDate fecha
    );

    // ==========================================
    // 21. CONTAR ASIGNACIONES CANCELADAS
    // ==========================================

    long countByRutinaEntrenadorIdEntrenadorAndEstado(
            Integer idEntrenador,
            Boolean estado
    );

    // ==========================================
    // 22. CONTAR CLIENTES CON RUTINA VIGENTE
    // ==========================================

    @Query("""
            SELECT COUNT(DISTINCT cr.cliente.idCliente)
            FROM ClienteRutina cr
            WHERE cr.rutina.entrenador.idEntrenador = :idEntrenador
            AND cr.estado = true
            AND cr.fechaInicio <= :fecha
            AND cr.fechaFin >= :fecha
            """)
    long contarClientesConRutinaVigente(
            @Param("idEntrenador") Integer idEntrenador,
            @Param("fecha") LocalDate fecha
    );
}