package com.fidness.web.repository;

import com.fidness.web.domain.RutinaEjercicio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RutinaEjercicioRepository
        extends JpaRepository<RutinaEjercicio, Integer> {

    // ==========================================
    // 1. LISTAR EJERCICIOS DE UNA RUTINA
    // ==========================================

    List<RutinaEjercicio>
            findByRutinaIdRutinaOrderByDiaAscOrdenAsc(
                    Integer idRutina
            );

    // ==========================================
    // 2. LISTAR EJERCICIOS POR DIA
    // ==========================================

    List<RutinaEjercicio>
            findByRutinaIdRutinaAndDiaOrderByOrdenAsc(
                    Integer idRutina,
                    Integer dia
            );

    // ==========================================
    // 3. BUSCAR EJERCICIO DENTRO DE UNA RUTINA
    // ==========================================

    Optional<RutinaEjercicio>
            findByIdRutinaEjercicioAndRutinaIdRutina(
                    Integer idRutinaEjercicio,
                    Integer idRutina
            );

    // ==========================================
    // 4. BUSCAR EJERCICIO POR ENTRENADOR
    // ==========================================

    Optional<RutinaEjercicio>
            findByIdRutinaEjercicioAndRutinaEntrenadorIdEntrenador(
                    Integer idRutinaEjercicio,
                    Integer idEntrenador
            );

    // ==========================================
    // 5. VALIDAR POSICION OCUPADA
    // ==========================================

    boolean existsByRutinaIdRutinaAndDiaAndOrden(
            Integer idRutina,
            Integer dia,
            Integer orden
    );

    // ==========================================
    // 6. VALIDAR POSICION DURANTE EDICION
    // ==========================================

    boolean existsByRutinaIdRutinaAndDiaAndOrdenAndIdRutinaEjercicioNot(
            Integer idRutina,
            Integer dia,
            Integer orden,
            Integer idRutinaEjercicio
    );

    // ==========================================
    // 7. CONTAR EJERCICIOS DE UNA RUTINA
    // ==========================================

    long countByRutinaIdRutina(
            Integer idRutina
    );

    // ==========================================
    // 8. CONTAR EJERCICIOS POR DIA
    // ==========================================

    long countByRutinaIdRutinaAndDia(
            Integer idRutina,
            Integer dia
    );

    // ==========================================
    // 9. CONTAR USOS DE UN EJERCICIO
    // ==========================================

    long countByEjercicioIdEjercicio(
            Integer idEjercicio
    );

    // ==========================================
    // 10. OBTENER ULTIMA POSICION DEL DIA
    // ==========================================

    @Query("""
            SELECT COALESCE(MAX(re.orden), 0)
            FROM RutinaEjercicio re
            WHERE re.rutina.idRutina = :idRutina
            AND re.dia = :dia
            """)
    Integer obtenerUltimoOrden(
            @Param("idRutina") Integer idRutina,
            @Param("dia") Integer dia
    );

    // ==========================================
    // 11. OBTENER DIAS CON EJERCICIOS
    // ==========================================

    @Query("""
            SELECT DISTINCT re.dia
            FROM RutinaEjercicio re
            WHERE re.rutina.idRutina = :idRutina
            ORDER BY re.dia ASC
            """)
    List<Integer> obtenerDiasConEjercicios(
            @Param("idRutina") Integer idRutina
    );

    // ==========================================
    // 12. CONTAR DIAS CONFIGURADOS
    // ==========================================

    @Query("""
            SELECT COUNT(DISTINCT re.dia)
            FROM RutinaEjercicio re
            WHERE re.rutina.idRutina = :idRutina
            """)
    long contarDiasConfigurados(
            @Param("idRutina") Integer idRutina
    );

    // ==========================================
    // 13. CONTAR SERIES TOTALES
    // ==========================================

    @Query("""
            SELECT COALESCE(SUM(re.series), 0)
            FROM RutinaEjercicio re
            WHERE re.rutina.idRutina = :idRutina
            """)
    Long contarSeriesTotales(
            @Param("idRutina") Integer idRutina
    );

    // ==========================================
    // 14. CONTAR SERIES POR DIA
    // ==========================================

    @Query("""
            SELECT COALESCE(SUM(re.series), 0)
            FROM RutinaEjercicio re
            WHERE re.rutina.idRutina = :idRutina
            AND re.dia = :dia
            """)
    Long contarSeriesPorDia(
            @Param("idRutina") Integer idRutina,
            @Param("dia") Integer dia
    );

    // ==========================================
    // 15. VALIDAR DIAS FUERA DEL LIMITE
    // ==========================================

    boolean existsByRutinaIdRutinaAndDiaGreaterThan(
            Integer idRutina,
            Integer dia
    );
}