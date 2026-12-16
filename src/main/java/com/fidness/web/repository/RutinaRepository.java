package com.fidness.web.repository;

import com.fidness.web.domain.Rutina;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RutinaRepository
        extends JpaRepository<Rutina, Integer> {

    // ==========================================
    // 1. LISTAR TODAS LAS RUTINAS
    // ==========================================

    List<Rutina> findAllByOrderByFechaCreacionDesc();

    // ==========================================
    // 2. LISTAR RUTINAS POR ENTRENADOR
    // ==========================================

    List<Rutina>
            findByEntrenadorIdEntrenadorOrderByFechaCreacionDesc(
                    Integer idEntrenador
            );

    // ==========================================
    // 3. BUSCAR RUTINA POR ID Y ENTRENADOR
    // ==========================================

    Optional<Rutina> findByIdRutinaAndEntrenadorIdEntrenador(
            Integer idRutina,
            Integer idEntrenador
    );

    // ==========================================
    // 4. LISTAR RUTINAS POR ESTADO
    // ==========================================

    List<Rutina>
            findByEntrenadorIdEntrenadorAndEstadoOrderByNombreAsc(
                    Integer idEntrenador,
                    Boolean estado
            );

    // ==========================================
    // 5. BUSCAR RUTINAS POR NOMBRE
    // ==========================================

    List<Rutina>
            findByEntrenadorIdEntrenadorAndNombreContainingIgnoreCaseOrderByNombreAsc(
                    Integer idEntrenador,
                    String nombre
            );

    // ==========================================
    // 6. FILTRAR POR OBJETIVO
    // ==========================================

    List<Rutina>
            findByEntrenadorIdEntrenadorAndObjetivoIgnoreCaseOrderByNombreAsc(
                    Integer idEntrenador,
                    String objetivo
            );

    // ==========================================
    // 7. FILTRAR POR NIVEL
    // ==========================================

    List<Rutina>
            findByEntrenadorIdEntrenadorAndNivelIgnoreCaseOrderByNombreAsc(
                    Integer idEntrenador,
                    String nivel
            );

    // ==========================================
    // 8. VALIDAR NOMBRE DUPLICADO
    // ==========================================

    boolean existsByEntrenadorIdEntrenadorAndNombreIgnoreCase(
            Integer idEntrenador,
            String nombre
    );

    // ==========================================
    // 9. VALIDAR DUPLICADO DURANTE EDICION
    // ==========================================

    boolean existsByEntrenadorIdEntrenadorAndNombreIgnoreCaseAndIdRutinaNot(
            Integer idEntrenador,
            String nombre,
            Integer idRutina
    );

    // ==========================================
    // 10. CONTAR RUTINAS DEL ENTRENADOR
    // ==========================================

    long countByEntrenadorIdEntrenador(
            Integer idEntrenador
    );

    // ==========================================
    // 11. CONTAR RUTINAS POR ESTADO
    // ==========================================

    long countByEntrenadorIdEntrenadorAndEstado(
            Integer idEntrenador,
            Boolean estado
    );
}