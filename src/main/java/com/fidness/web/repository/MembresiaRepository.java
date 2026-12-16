package com.fidness.web.repository;

import com.fidness.web.domain.Membresia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembresiaRepository
        extends JpaRepository<Membresia, Integer> {

    // Listar todas las membresias ordenadas por nombre
    List<Membresia> findAllByOrderByNombreAsc();

    // Listar membresias segun su estado
    List<Membresia> findByEstadoOrderByNombreAsc(
            Boolean estado
    );

    // Buscar membresias por nombre
    List<Membresia> findByNombreContainingIgnoreCaseOrderByNombreAsc(
            String nombre
    );

    // Buscar membresias por nombre y estado
    List<Membresia> findByNombreContainingIgnoreCaseAndEstadoOrderByNombreAsc(
            String nombre,
            Boolean estado
    );

    // Verificar si existe una membresia con el mismo nombre
    boolean existsByNombreIgnoreCase(
            String nombre
    );

    // Verificar nombres duplicados durante la edicion
    boolean existsByNombreIgnoreCaseAndIdMembresiaNot(
            String nombre,
            Integer idMembresia
    );

    // Contar membresias segun su estado
    long countByEstado(
            Boolean estado
    );
}