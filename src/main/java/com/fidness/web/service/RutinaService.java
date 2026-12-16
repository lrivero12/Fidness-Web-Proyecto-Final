package com.fidness.web.service;

import com.fidness.web.domain.Rutina;
import com.fidness.web.domain.RutinaEjercicio;
import com.fidness.web.domain.Entrenador;

import com.fidness.web.repository.RutinaRepository;
import com.fidness.web.repository.RutinaEjercicioRepository;
import com.fidness.web.repository.ClienteRutinaRepository;
import com.fidness.web.repository.EntrenadorRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RutinaService {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final RutinaRepository rutinaRepository;

    private final RutinaEjercicioRepository
            rutinaEjercicioRepository;

    private final ClienteRutinaRepository
            clienteRutinaRepository;

    private final EntrenadorRepository
            entrenadorRepository;

    private final EntityManager entityManager;

    // ==========================================
    // 2. CONSTANTES
    // ==========================================

    private static final Set<String> OBJETIVOS = Set.of(
            "HIPERTROFIA",
            "FUERZA",
            "RESISTENCIA",
            "ACONDICIONAMIENTO FISICO",
            "PERDIDA DE PESO",
            "SALUD GENERAL"
    );

    private static final Set<String> NIVELES = Set.of(
            "PRINCIPIANTE",
            "INTERMEDIO",
            "AVANZADO"
    );

    // ==========================================
    // 3. CONSTRUCTOR
    // ==========================================

    public RutinaService(
            RutinaRepository rutinaRepository,
            RutinaEjercicioRepository rutinaEjercicioRepository,
            ClienteRutinaRepository clienteRutinaRepository,
            EntrenadorRepository entrenadorRepository,
            EntityManager entityManager) {

        this.rutinaRepository = rutinaRepository;

        this.rutinaEjercicioRepository =
                rutinaEjercicioRepository;

        this.clienteRutinaRepository =
                clienteRutinaRepository;

        this.entrenadorRepository =
                entrenadorRepository;

        this.entityManager = entityManager;
    }

    // ==========================================
    // 4. LISTAR RUTINAS DEL ENTRENADOR
    // ==========================================

    public List<Rutina> listarPorEntrenador(
            Integer idEntrenador) {

        obtenerEntrenadorActivo(idEntrenador);

        return rutinaRepository
                .findByEntrenadorIdEntrenadorOrderByFechaCreacionDesc(
                        idEntrenador
                );
    }

    // ==========================================
    // 5. LISTAR RUTINAS ACTIVAS
    // ==========================================

    public List<Rutina> listarActivas(
            Integer idEntrenador) {

        obtenerEntrenadorActivo(idEntrenador);

        return rutinaRepository
                .findByEntrenadorIdEntrenadorAndEstadoOrderByNombreAsc(
                        idEntrenador,
                        true
                );
    }

    // ==========================================
    // 6. OBTENER RUTINA DEL ENTRENADOR
    // ==========================================

    public Rutina obtenerPorId(
            Integer idRutina,
            Integer idEntrenador) {

        validarIdentificador(idRutina, "rutina");

        obtenerEntrenadorActivo(idEntrenador);

        Rutina rutina = rutinaRepository
                .findByIdRutinaAndEntrenadorIdEntrenador(
                        idRutina,
                        idEntrenador
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La rutina no existe o no tienes permiso."
                        )
                );

        verificarPropiedad(
                rutina,
                idEntrenador
        );

        return rutina;
    }

    // ==========================================
    // 7. BLOQUEAR RUTINA PARA MODIFICACIONES
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Rutina bloquearRutina(
            Integer idRutina,
            Integer idEntrenador) {

        validarIdentificador(idRutina, "rutina");

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        // Comprobar propiedad antes de bloquear.

        obtenerPorId(
                idRutina,
                idEntrenador
        );

        Rutina rutina = entityManager.find(
                Rutina.class,
                idRutina,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (rutina == null) {

            throw new IllegalArgumentException(
                    "La rutina no existe o no tienes permiso."
            );
        }

        // Actualizar los datos de la entidad despues
        // de adquirir el bloqueo.

        entityManager.refresh(
                rutina,
                LockModeType.PESSIMISTIC_WRITE
        );

        verificarPropiedad(
                rutina,
                idEntrenador
        );

        verificarEntrenadorActivo(
                rutina.getEntrenador()
        );

        return rutina;
    }

    // ==========================================
    // 8. BUSCAR Y FILTRAR RUTINAS
    // ==========================================

    public List<Rutina> filtrar(
            Integer idEntrenador,
            String nombre,
            String objetivo,
            String nivel,
            Boolean estado) {

        String texto = nombre == null
                ? ""
                : nombre.trim()
                        .toLowerCase(Locale.ROOT);

        return listarPorEntrenador(idEntrenador)
                .stream()
                .filter(r ->
                        r.getNombre() != null
                        && r.getNombre()
                                .toLowerCase(Locale.ROOT)
                                .contains(texto)
                )
                .filter(r ->
                        objetivo == null
                        || objetivo.isBlank()
                        || objetivo.equalsIgnoreCase(
                                r.getObjetivo()
                        )
                )
                .filter(r ->
                        nivel == null
                        || nivel.isBlank()
                        || nivel.equalsIgnoreCase(
                                r.getNivel()
                        )
                )
                .filter(r ->
                        estado == null
                        || estado.equals(r.getEstado())
                )
                .toList();
    }

    // ==========================================
    // 9. CREAR O ACTUALIZAR RUTINA
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Rutina guardar(
            Rutina datos,
            Integer idEntrenador) {

        validarDatos(datos);

        // Serializar operaciones que crean o
        // modifican nombres del mismo entrenador.

        Entrenador entrenador =
                bloquearEntrenador(idEntrenador);

        Rutina rutina;

        String nombre = datos.getNombre().trim();

        // ==========================================
        // 9.1. CREAR NUEVA RUTINA
        // ==========================================

        if (datos.getIdRutina() == null) {

            if (rutinaRepository
                    .existsByEntrenadorIdEntrenadorAndNombreIgnoreCase(
                            idEntrenador,
                            nombre
                    )) {

                throw new IllegalArgumentException(
                        "Ya tienes una rutina con ese nombre."
                );
            }

            rutina = new Rutina();

            rutina.setEntrenador(entrenador);

            rutina.setEstado(true);

        } else {

            // ==========================================
            // 9.2. ACTUALIZAR RUTINA EXISTENTE
            // ==========================================

            rutina = bloquearRutina(
                    datos.getIdRutina(),
                    idEntrenador
            );

            verificarEditable(
                    rutina.getIdRutina()
            );

            // Validar nombres duplicados.

            if (rutinaRepository
                    .existsByEntrenadorIdEntrenadorAndNombreIgnoreCaseAndIdRutinaNot(
                            idEntrenador,
                            nombre,
                            rutina.getIdRutina()
                    )) {

                throw new IllegalArgumentException(
                        "Ya tienes otra rutina con ese nombre."
                );
            }

            // Evitar que existan ejercicios fuera
            // de los dias configurados.

            if (rutinaEjercicioRepository
                    .existsByRutinaIdRutinaAndDiaGreaterThan(
                            rutina.getIdRutina(),
                            datos.getDiasSemana()
                    )) {

                throw new IllegalArgumentException(
                        "Existen ejercicios en días que "
                        + "quedarían fuera de la rutina."
                );
            }
        }

        // ==========================================
        // 9.3. ACTUALIZAR CAMPOS PERMITIDOS
        // ==========================================

        rutina.setNombre(nombre);

        rutina.setDescripcion(
                normalizarDescripcion(
                        datos.getDescripcion()
                )
        );

        rutina.setObjetivo(
                normalizar(datos.getObjetivo())
        );

        rutina.setNivel(
                normalizar(datos.getNivel())
        );

        rutina.setDiasSemana(
                datos.getDiasSemana()
        );

        rutina.setDuracionSemanas(
                datos.getDuracionSemanas()
        );

        return rutinaRepository.saveAndFlush(rutina);
    }

    // ==========================================
    // 10. VALIDAR DATOS DE LA RUTINA
    // ==========================================

    private void validarDatos(Rutina rutina) {

        if (rutina == null) {

            throw new IllegalArgumentException(
                    "Los datos de la rutina son obligatorios."
            );
        }

        if (rutina.getIdRutina() != null) {

            validarIdentificador(
                    rutina.getIdRutina(),
                    "rutina"
            );
        }

        if (rutina.getNombre() == null
                || rutina.getNombre().isBlank()
                || rutina.getNombre().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "El nombre debe contener "
                    + "entre 1 y 100 caracteres."
            );
        }

        if (!OBJETIVOS.contains(
                normalizar(rutina.getObjetivo()))) {

            throw new IllegalArgumentException(
                    "Selecciona un objetivo válido."
            );
        }

        if (!NIVELES.contains(
                normalizar(rutina.getNivel()))) {

            throw new IllegalArgumentException(
                    "Selecciona un nivel válido."
            );
        }

        if (rutina.getDiasSemana() == null
                || rutina.getDiasSemana() < 1
                || rutina.getDiasSemana() > 7) {

            throw new IllegalArgumentException(
                    "La frecuencia debe estar entre 1 y 7 días."
            );
        }

        if (rutina.getDuracionSemanas() == null
                || rutina.getDuracionSemanas() < 1
                || rutina.getDuracionSemanas() > 52) {

            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y 52 semanas."
            );
        }
    }

    // ==========================================
    // 11. PROTEGER HISTORIAL
    // ==========================================

    public void verificarEditable(
            Integer idRutina) {

        validarIdentificador(
                idRutina,
                "rutina"
        );

        if (clienteRutinaRepository
                .existsByRutinaIdRutina(idRutina)) {

            throw new IllegalArgumentException(
                    "La rutina ya fue asignada a un cliente. "
                    + "Crea una copia para realizar modificaciones."
            );
        }
    }

    public boolean tieneAsignaciones(
            Integer idRutina) {

        validarIdentificador(
                idRutina,
                "rutina"
        );

        return clienteRutinaRepository
                .existsByRutinaIdRutina(idRutina);
    }

    // ==========================================
    // 12. ACTIVAR O DESACTIVAR RUTINA
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Rutina cambiarEstado(
            Integer idRutina,
            Integer idEntrenador) {

        Rutina rutina = bloquearRutina(
                idRutina,
                idEntrenador
        );

        rutina.setEstado(
                !Boolean.TRUE.equals(
                        rutina.getEstado()
                )
        );

        return rutinaRepository.saveAndFlush(rutina);
    }

    // ==========================================
    // 13. DUPLICAR RUTINA
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Rutina duplicar(
            Integer idRutina,
            Integer idEntrenador) {

        // Mantener el mismo orden de bloqueos
        // utilizado en guardar().

        Entrenador entrenador =
                bloquearEntrenador(idEntrenador);

        Rutina original = bloquearRutina(
                idRutina,
                idEntrenador
        );

        // ==========================================
        // 13.1. GENERAR NOMBRE UNICO
        // ==========================================

        String base = original.getNombre();

        if (base.length() > 80) {

            base = base.substring(0, 80);
        }

        String nombre = base + " - Copia";

        int numero = 2;

        while (rutinaRepository
                .existsByEntrenadorIdEntrenadorAndNombreIgnoreCase(
                        idEntrenador,
                        nombre
                )) {

            nombre = base + " - Copia " + numero++;
        }

        // ==========================================
        // 13.2. CREAR COPIA DE LA RUTINA
        // ==========================================

        Rutina copia = new Rutina();

        copia.setEntrenador(entrenador);

        copia.setNombre(nombre);

        copia.setDescripcion(
                original.getDescripcion()
        );

        copia.setObjetivo(
                original.getObjetivo()
        );

        copia.setNivel(
                original.getNivel()
        );

        copia.setDiasSemana(
                original.getDiasSemana()
        );

        copia.setDuracionSemanas(
                original.getDuracionSemanas()
        );

        copia.setEstado(true);

        copia = rutinaRepository.saveAndFlush(copia);

        // ==========================================
        // 13.3. CONSULTAR EJERCICIOS ORIGINALES
        // ==========================================

        List<RutinaEjercicio> ejercicios =
                rutinaEjercicioRepository
                        .findByRutinaIdRutinaOrderByDiaAscOrdenAsc(
                                idRutina
                        );

        // ==========================================
        // 13.4. DUPLICAR EJERCICIOS
        // ==========================================

        for (RutinaEjercicio originalEjercicio : ejercicios) {

            RutinaEjercicio nuevo =
                    new RutinaEjercicio();

            nuevo.setRutina(copia);

            nuevo.setEjercicio(
                    originalEjercicio.getEjercicio()
            );

            nuevo.setDia(
                    originalEjercicio.getDia()
            );

            nuevo.setOrden(
                    originalEjercicio.getOrden()
            );

            nuevo.setSeries(
                    originalEjercicio.getSeries()
            );

            nuevo.setRepeticiones(
                    originalEjercicio.getRepeticiones()
            );

            nuevo.setDescansoSegundos(
                    originalEjercicio.getDescansoSegundos()
            );

            nuevo.setObservaciones(
                    originalEjercicio.getObservaciones()
            );

            rutinaEjercicioRepository.save(nuevo);
        }

        rutinaEjercicioRepository.flush();

        return copia;
    }

    // ==========================================
    // 14. ESTADISTICAS DEL ENTRENADOR
    // ==========================================

    public long contarTodas(
            Integer idEntrenador) {

        obtenerEntrenadorActivo(idEntrenador);

        return rutinaRepository
                .countByEntrenadorIdEntrenador(
                        idEntrenador
                );
    }

    public long contarActivas(
            Integer idEntrenador) {

        obtenerEntrenadorActivo(idEntrenador);

        return rutinaRepository
                .countByEntrenadorIdEntrenadorAndEstado(
                        idEntrenador,
                        true
                );
    }

    public long contarInactivas(
            Integer idEntrenador) {

        obtenerEntrenadorActivo(idEntrenador);

        return rutinaRepository
                .countByEntrenadorIdEntrenadorAndEstado(
                        idEntrenador,
                        false
                );
    }

    // ==========================================
    // 15. ESTADISTICAS DE LA RUTINA
    // ==========================================

    public long contarEjercicios(
            Integer idRutina) {

        validarIdentificador(idRutina, "rutina");

        return rutinaEjercicioRepository
                .countByRutinaIdRutina(idRutina);
    }

    public long contarAsignaciones(
            Integer idRutina) {

        validarIdentificador(idRutina, "rutina");

        return clienteRutinaRepository
                .countByRutinaIdRutina(idRutina);
    }

    public long contarDiasConfigurados(
            Integer idRutina) {

        validarIdentificador(idRutina, "rutina");

        return rutinaEjercicioRepository
                .contarDiasConfigurados(idRutina);
    }

    public Long contarSeriesTotales(
            Integer idRutina) {

        validarIdentificador(idRutina, "rutina");

        Long total = rutinaEjercicioRepository
                .contarSeriesTotales(idRutina);

        return total == null ? 0L : total;
    }

    // ==========================================
    // 16. OBTENER ENTRENADOR ACTIVO
    // ==========================================

    private Entrenador obtenerEntrenadorActivo(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        Entrenador entrenador =
                entrenadorRepository
                        .findById(idEntrenador)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El entrenador no está disponible."
                                )
                        );

        verificarEntrenadorActivo(entrenador);

        return entrenador;
    }

    // ==========================================
    // 17. BLOQUEAR ENTRENADOR
    // ==========================================

    private Entrenador bloquearEntrenador(
            Integer idEntrenador) {

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        Entrenador entrenador = entityManager.find(
                Entrenador.class,
                idEntrenador,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (entrenador == null) {

            throw new IllegalArgumentException(
                    "El entrenador no está disponible."
            );
        }

        entityManager.refresh(
                entrenador,
                LockModeType.PESSIMISTIC_WRITE
        );

        verificarEntrenadorActivo(entrenador);

        return entrenador;
    }

    // ==========================================
    // 18. VERIFICAR ENTRENADOR ACTIVO
    // ==========================================

    private void verificarEntrenadorActivo(
            Entrenador entrenador) {

        if (entrenador == null
                || entrenador.getUsuario() == null
                || !Boolean.TRUE.equals(
                        entrenador.getUsuario().getEstado()
                )) {

            throw new IllegalArgumentException(
                    "La cuenta del entrenador no está disponible."
            );
        }
    }

    // ==========================================
    // 19. VERIFICAR PROPIEDAD
    // ==========================================

    private void verificarPropiedad(
            Rutina rutina,
            Integer idEntrenador) {

        if (rutina == null
                || rutina.getEntrenador() == null
                || !Objects.equals(
                        rutina.getEntrenador()
                                .getIdEntrenador(),
                        idEntrenador
                )) {

            throw new IllegalArgumentException(
                    "La rutina no existe o no tienes permiso."
            );
        }
    }

    // ==========================================
    // 20. VALIDAR IDENTIFICADORES
    // ==========================================

    private void validarIdentificador(
            Integer id,
            String entidad) {

        if (id == null || id <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de "
                    + entidad
                    + " no es válido."
            );
        }
    }

    // ==========================================
    // 21. NORMALIZAR VALORES
    // ==========================================

    private String normalizar(String valor) {

        return valor == null
                ? ""
                : valor.trim()
                        .toUpperCase(Locale.ROOT);
    }

    private String normalizarDescripcion(
            String descripcion) {

        if (descripcion == null
                || descripcion.isBlank()) {

            return null;
        }

        return descripcion.trim();
    }
}