package com.fidness.web.repository;

import com.fidness.web.domain.Ejercicio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EjercicioRepository extends JpaRepository<Ejercicio, Integer> {

    // ==========================================
    // 1. CONSULTAS GENERALES
    // ==========================================

    // Listar todos los ejercicios ordenados por nombre
    List<Ejercicio> findAllByOrderByNombreAsc();

    // Listar ejercicios activos
    List<Ejercicio> findByEstadoTrueOrderByNombreAsc();

    // Listar ejercicios inactivos
    List<Ejercicio> findByEstadoFalseOrderByNombreAsc();

    // Consultar ejercicios por estado
    List<Ejercicio> findByEstadoOrderByNombreAsc(Boolean estado);

    // ==========================================
    // 2. CONSULTAS POR CARACTERISTICAS
    // ==========================================

    // Consultar ejercicios por categoría
    List<Ejercicio> findByCategoriaIdCategoria(Integer idCategoria);

    // Consultar ejercicios por nivel
    List<Ejercicio> findByNivelIgnoreCase(String nivel);

    // Buscar ejercicios por nombre
    List<Ejercicio> findByNombreContainingIgnoreCase(String nombre);

    // ==========================================
    // 3. VALIDACION DE DUPLICADOS
    // ==========================================

    // Verificar si existe un ejercicio con el mismo nombre
    boolean existsByNombreIgnoreCase(String nombre);

    // Verificar duplicados excluyendo el ejercicio editado
    boolean existsByNombreIgnoreCaseAndIdEjercicioNot(
            String nombre,
            Integer idEjercicio
    );

    // ==========================================
    // 4. INDICADORES ESTADISTICOS
    // ==========================================

    // Contar ejercicios activos
    long countByEstadoTrue();

    // Contar ejercicios inactivos
    long countByEstadoFalse();

    // Contar ejercicios asociados a una categoría
    long countByCategoriaIdCategoria(Integer idCategoria);

    // Contar ejercicios por nivel
    long countByNivelIgnoreCase(String nivel);

    // ==========================================
    // 5. FILTROS COMBINADOS
    // ==========================================

    @Query("""
            SELECT e
            FROM Ejercicio e
            WHERE (
                :nombre IS NULL
                OR LOWER(e.nombre) LIKE
                    LOWER(CONCAT('%', :nombre, '%'))
            )
            AND (
                :idCategoria IS NULL
                OR e.categoria.idCategoria = :idCategoria
            )
            AND (
                :nivel IS NULL
                OR LOWER(e.nivel) = LOWER(:nivel)
            )
            AND (
                :estado IS NULL
                OR e.estado = :estado
            )
            ORDER BY e.nombre ASC
            """)
    List<Ejercicio> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("idCategoria") Integer idCategoria,
            @Param("nivel") String nivel,
            @Param("estado") Boolean estado
    );

    // ==========================================
    // 6. NIVELES DISPONIBLES
    // ==========================================

    @Query("""
            SELECT DISTINCT e.nivel
            FROM Ejercicio e
            WHERE e.nivel IS NOT NULL
            ORDER BY e.nivel ASC
            """)
    List<String> findNivelesDisponibles();
}