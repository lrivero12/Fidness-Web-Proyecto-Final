package com.fidness.web.service;

import com.fidness.web.domain.Categoria;
import com.fidness.web.domain.Ejercicio;
import com.fidness.web.repository.CategoriaRepository;
import com.fidness.web.repository.EjercicioRepository;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EjercicioService {

    private final EjercicioRepository ejercicioRepository;
    private final CategoriaRepository categoriaRepository;
    private final Validator validator;

    public EjercicioService(
            EjercicioRepository ejercicioRepository,
            CategoriaRepository categoriaRepository,
            Validator validator) {

        this.ejercicioRepository = ejercicioRepository;
        this.categoriaRepository = categoriaRepository;
        this.validator = validator;
    }

    // ==========================================
    // 1. CONSULTAS GENERALES
    // ==========================================

    public List<Ejercicio> listarTodos() {

        return ejercicioRepository
                .findAllByOrderByNombreAsc();
    }

    public List<Ejercicio> listarActivos() {

        return ejercicioRepository
                .findByEstadoTrueOrderByNombreAsc();
    }

    public List<Ejercicio> listarInactivos() {

        return ejercicioRepository
                .findByEstadoFalseOrderByNombreAsc();
    }

    public Optional<Ejercicio> buscarPorId(Integer id) {

        if (id == null) {
            return Optional.empty();
        }

        return ejercicioRepository.findById(id);
    }

    public Ejercicio obtenerPorId(Integer id) {

        return buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El ejercicio solicitado no existe."
                        )
                );
    }

    // ==========================================
    // 2. BUSQUEDA Y FILTROS
    // ==========================================

    public List<Ejercicio> buscarConFiltros(
            String nombre,
            Integer idCategoria,
            String nivel,
            Boolean estado) {

        return ejercicioRepository.buscarConFiltros(
                normalizarTexto(nombre),
                idCategoria,
                normalizarTexto(nivel),
                estado
        );
    }

    public List<Ejercicio> listarPorCategoria(
            Integer idCategoria) {

        return ejercicioRepository
                .findByCategoriaIdCategoria(idCategoria);
    }

    public List<String> listarNivelesDisponibles() {

        return ejercicioRepository
                .findNivelesDisponibles();
    }

    // ==========================================
    // 3. CONSULTAS DE CATEGORIAS
    // ==========================================

    public List<Categoria> listarCategorias() {

        return categoriaRepository.findAll()
                .stream()
                .sorted((a, b) ->
                        a.getNombre().compareToIgnoreCase(
                                b.getNombre()
                        )
                )
                .toList();
    }

    public List<Categoria> listarCategoriasActivas() {

        return listarCategorias()
                .stream()
                .filter(c ->
                        Boolean.TRUE.equals(c.getEstado())
                )
                .toList();
    }

    public List<Categoria> listarCategoriasParaEdicion(
            Integer idCategoriaActual) {

        return listarCategorias()
                .stream()
                .filter(c ->
                        Boolean.TRUE.equals(c.getEstado())
                        || Objects.equals(
                                c.getIdCategoria(),
                                idCategoriaActual
                        )
                )
                .toList();
    }

    // ==========================================
    // 4. REGISTRAR O ACTUALIZAR EJERCICIO
    // ==========================================

    @Transactional
    public Ejercicio guardar(Ejercicio datos) {

        if (datos == null) {

            throw new IllegalArgumentException(
                    "No se recibieron los datos del ejercicio."
            );
        }

        // Normalizar campos recibidos

        String nombre = normalizarTexto(
                datos.getNombre()
        );

        String descripcion = normalizarTexto(
                datos.getDescripcion()
        );

        String instrucciones = normalizarTexto(
                datos.getInstrucciones()
        );

        String nivel = normalizarTexto(
                datos.getNivel()
        );

        String imagen = normalizarTexto(
                datos.getImagen()
        );

        // Validar campos obligatorios

        if (nombre == null) {

            throw new IllegalArgumentException(
                    "El nombre del ejercicio es obligatorio."
            );
        }

        if (nivel == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar el nivel del ejercicio."
            );
        }

        // Identificar si es un registro nuevo
        // o una actualización

        boolean editando = datos.getIdEjercicio() != null;

        Ejercicio ejercicio;

        if (editando) {

            ejercicio = obtenerPorId(
                    datos.getIdEjercicio()
            );

        } else {

            ejercicio = new Ejercicio();
            ejercicio.setEstado(true);
        }

        // ======================================
        // VALIDAR NOMBRE DUPLICADO
        // ======================================

        boolean nombreDuplicado;

        if (editando) {

            nombreDuplicado = ejercicioRepository
                    .existsByNombreIgnoreCaseAndIdEjercicioNot(
                            nombre,
                            datos.getIdEjercicio()
                    );

        } else {

            nombreDuplicado = ejercicioRepository
                    .existsByNombreIgnoreCase(nombre);
        }

        if (nombreDuplicado) {

            throw new IllegalArgumentException(
                    "Ya existe un ejercicio con ese nombre."
            );
        }

        // ======================================
        // VALIDAR CATEGORIA
        // ======================================

        Integer idCategoria = datos.getCategoria() == null
                ? null
                : datos.getCategoria().getIdCategoria();

        if (idCategoria == null) {

            throw new IllegalArgumentException(
                    "Debes seleccionar una categoría."
            );
        }

        Categoria categoria = categoriaRepository
                .findById(idCategoria)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La categoría seleccionada no existe."
                        )
                );

        // Permitir conservar la categoría actual
        // aunque se encuentre inactiva

        boolean conservaCategoriaActual =
                editando
                && ejercicio.getCategoria() != null
                && Objects.equals(
                        ejercicio.getCategoria().getIdCategoria(),
                        idCategoria
                );

        if (!Boolean.TRUE.equals(categoria.getEstado())
                && !conservaCategoriaActual) {

            throw new IllegalArgumentException(
                    "No puedes asignar una categoría inactiva."
            );
        }

        // ======================================
        // ACTUALIZAR DATOS PERMITIDOS
        // ======================================

        ejercicio.setNombre(nombre);
        ejercicio.setDescripcion(descripcion);
        ejercicio.setInstrucciones(instrucciones);
        ejercicio.setNivel(nivel);
        ejercicio.setImagen(imagen);
        ejercicio.setCategoria(categoria);

        // Validar restricciones de la entidad

        validarEntidad(ejercicio);

        // Guardar en MySQL

        return ejercicioRepository.save(ejercicio);
    }

    // ==========================================
    // 5. ACTIVAR O DESACTIVAR EJERCICIO
    // ==========================================

    @Transactional
    public Ejercicio cambiarEstado(Integer id) {

        Ejercicio ejercicio = obtenerPorId(id);

        boolean nuevoEstado =
                !Boolean.TRUE.equals(
                        ejercicio.getEstado()
                );

        // No activar ejercicios cuya categoría
        // se encuentre inactiva

        if (nuevoEstado
                && (ejercicio.getCategoria() == null
                || !Boolean.TRUE.equals(
                        ejercicio.getCategoria().getEstado()
                ))) {

            throw new IllegalArgumentException(
                    "No puedes activar un ejercicio "
                    + "cuya categoría está inactiva."
            );
        }

        ejercicio.setEstado(nuevoEstado);

        return ejercicioRepository.save(ejercicio);
    }

    // ==========================================
    // 6. INDICADORES ESTADISTICOS
    // ==========================================

    public long contarTodos() {

        return ejercicioRepository.count();
    }

    public long contarActivos() {

        return ejercicioRepository.countByEstadoTrue();
    }

    public long contarInactivos() {

        return ejercicioRepository.countByEstadoFalse();
    }

    public long contarPorCategoria(Integer idCategoria) {

        return ejercicioRepository
                .countByCategoriaIdCategoria(idCategoria);
    }

    public long contarPorNivel(String nivel) {

        return ejercicioRepository
                .countByNivelIgnoreCase(nivel);
    }

    public long contarCategoriasActivas() {

        return listarCategoriasActivas().size();
    }

    // ==========================================
    // 7. VALIDACION DE ENTIDADES
    // ==========================================

    private void validarEntidad(Ejercicio ejercicio) {

        Set<ConstraintViolation<Ejercicio>> errores =
                validator.validate(ejercicio);

        if (!errores.isEmpty()) {

            String mensaje = errores.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .findFirst()
                    .orElse(
                            "Los datos del ejercicio no son válidos."
                    );

            throw new IllegalArgumentException(mensaje);
        }
    }

    // ==========================================
    // 8. NORMALIZACION DE TEXTO
    // ==========================================

    private String normalizarTexto(String texto) {

        if (texto == null) {
            return null;
        }

        String resultado = texto.trim();

        return resultado.isEmpty()
                ? null
                : resultado;
    }
}