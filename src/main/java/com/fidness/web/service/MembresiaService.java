package com.fidness.web.service;

import com.fidness.web.domain.Membresia;
import com.fidness.web.repository.MembresiaRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MembresiaService {

    private final MembresiaRepository membresiaRepository;

    public MembresiaService(
            MembresiaRepository membresiaRepository) {

        this.membresiaRepository = membresiaRepository;
    }

    // ==========================================
    // 1. LISTAR TODAS LAS MEMBRESIAS
    // ==========================================

    @Transactional(readOnly = true)
    public List<Membresia> listarTodas() {

        return membresiaRepository
                .findAllByOrderByNombreAsc();
    }

    // ==========================================
    // 2. LISTAR MEMBRESIAS ACTIVAS
    // ==========================================

    @Transactional(readOnly = true)
    public List<Membresia> listarActivas() {

        return membresiaRepository
                .findByEstadoOrderByNombreAsc(true);
    }

    // ==========================================
    // 3. BUSCAR Y FILTRAR MEMBRESIAS
    // ==========================================

    @Transactional(readOnly = true)
    public List<Membresia> buscar(
            String nombre,
            Boolean estado) {

        String texto = nombre == null
                ? ""
                : nombre.trim();

        if (texto.isEmpty() && estado == null) {

            return listarTodas();
        }

        if (texto.isEmpty()) {

            return membresiaRepository
                    .findByEstadoOrderByNombreAsc(estado);
        }

        if (estado == null) {

            return membresiaRepository
                    .findByNombreContainingIgnoreCaseOrderByNombreAsc(
                            texto
                    );
        }

        return membresiaRepository
                .findByNombreContainingIgnoreCaseAndEstadoOrderByNombreAsc(
                        texto,
                        estado
                );
    }

    // ==========================================
    // 4. BUSCAR MEMBRESIA POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public Optional<Membresia> buscarPorId(Integer id) {

        return membresiaRepository.findById(id);
    }

    // ==========================================
    // 5. VALIDAR NOMBRES DUPLICADOS
    // ==========================================

    @Transactional(readOnly = true)
    public boolean existeNombre(
            String nombre,
            Integer idMembresia) {

        if (nombre == null || nombre.isBlank()) {
            return false;
        }

        nombre = nombre.trim();

        if (idMembresia == null) {

            return membresiaRepository
                    .existsByNombreIgnoreCase(nombre);
        }

        return membresiaRepository
                .existsByNombreIgnoreCaseAndIdMembresiaNot(
                        nombre,
                        idMembresia
                );
    }

    // ==========================================
    // 6. GUARDAR MEMBRESIA
    // ==========================================

    @Transactional
    public Membresia guardar(Membresia formulario) {

        if (formulario.getNombre() == null
                || formulario.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre de la membresía es obligatorio."
            );
        }

        String nombre = formulario.getNombre().trim();

        if (existeNombre(
                nombre,
                formulario.getIdMembresia())) {

            throw new IllegalArgumentException(
                    "Ya existe una membresía con ese nombre."
            );
        }

        if (formulario.getPrecio() == null
                || formulario.getPrecio().signum() < 0) {

            throw new IllegalArgumentException(
                    "El precio debe ser válido y no negativo."
            );
        }

        if (formulario.getDuracionDias() == null
                || formulario.getDuracionDias() < 1
                || formulario.getDuracionDias() > 3650) {

            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y 3650 días."
            );
        }

        Membresia membresia;

        if (formulario.getIdMembresia() == null) {

            membresia = new Membresia();
            membresia.setEstado(true);

        } else {

            membresia = membresiaRepository
                    .findById(formulario.getIdMembresia())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "La membresía no existe."
                            )
                    );
        }

        membresia.setNombre(nombre);

        membresia.setDescripcion(
                formulario.getDescripcion()
        );

        membresia.setPrecio(
                formulario.getPrecio()
        );

        membresia.setDuracionDias(
                formulario.getDuracionDias()
        );

        membresia.setBeneficios(
                formulario.getBeneficios()
        );

        return membresiaRepository.save(membresia);
    }

    // ==========================================
    // 7. ACTIVAR O DESACTIVAR MEMBRESIA
    // ==========================================

    @Transactional
    public Membresia cambiarEstado(Integer id) {

        Membresia membresia = membresiaRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró la membresía."
                        )
                );

        membresia.setEstado(
                !Boolean.TRUE.equals(membresia.getEstado())
        );

        return membresiaRepository.save(membresia);
    }

    // ==========================================
    // 8. CONTAR TOTAL DE MEMBRESIAS
    // ==========================================

    @Transactional(readOnly = true)
    public long contarTodas() {

        return membresiaRepository.count();
    }

    // ==========================================
    // 9. CONTAR MEMBRESIAS ACTIVAS
    // ==========================================

    @Transactional(readOnly = true)
    public long contarActivas() {

        return membresiaRepository.countByEstado(true);
    }

    // ==========================================
    // 10. CONTAR MEMBRESIAS INACTIVAS
    // ==========================================

    @Transactional(readOnly = true)
    public long contarInactivas() {

        return membresiaRepository.countByEstado(false);
    }
}