package com.fidness.web.service;

import com.fidness.web.domain.Rutina;
import com.fidness.web.domain.RutinaEjercicio;
import com.fidness.web.domain.Ejercicio;

import com.fidness.web.repository.RutinaEjercicioRepository;
import com.fidness.web.repository.EjercicioRepository;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RutinaEjercicioService {

    // ==========================================
    // 1. DEPENDENCIAS
    // ==========================================

    private final RutinaEjercicioRepository
            rutinaEjercicioRepository;

    private final EjercicioRepository
            ejercicioRepository;

    private final RutinaService rutinaService;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public RutinaEjercicioService(
            RutinaEjercicioRepository rutinaEjercicioRepository,
            EjercicioRepository ejercicioRepository,
            RutinaService rutinaService) {

        this.rutinaEjercicioRepository =
                rutinaEjercicioRepository;

        this.ejercicioRepository =
                ejercicioRepository;

        this.rutinaService = rutinaService;
    }

    // ==========================================
    // 3. LISTAR EJERCICIOS DE UNA RUTINA
    // ==========================================

    public List<RutinaEjercicio> listarPorRutina(
            Integer idRutina,
            Integer idEntrenador) {

        rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        return rutinaEjercicioRepository
                .findByRutinaIdRutinaOrderByDiaAscOrdenAsc(
                        idRutina
                );
    }

    // ==========================================
    // 4. LISTAR EJERCICIOS POR DIA
    // ==========================================

    public List<RutinaEjercicio> listarPorDia(
            Integer idRutina,
            Integer idEntrenador,
            Integer dia) {

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        validarDia(rutina, dia);

        return rutinaEjercicioRepository
                .findByRutinaIdRutinaAndDiaOrderByOrdenAsc(
                        idRutina,
                        dia
                );
    }

    // ==========================================
    // 5. AGRUPAR EJERCICIOS POR DIA
    // ==========================================

    public Map<Integer, List<RutinaEjercicio>>
            agruparPorDia(
                    Integer idRutina,
                    Integer idEntrenador) {

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        Map<Integer, List<RutinaEjercicio>> resultado =
                new LinkedHashMap<>();

        for (int dia = 1;
                dia <= rutina.getDiasSemana();
                dia++) {

            resultado.put(
                    dia,
                    new ArrayList<>()
            );
        }

        List<RutinaEjercicio> ejercicios =
                rutinaEjercicioRepository
                        .findByRutinaIdRutinaOrderByDiaAscOrdenAsc(
                                idRutina
                        );

        for (RutinaEjercicio ejercicio : ejercicios) {

            if (ejercicio.getDia() == null
                    || !resultado.containsKey(
                            ejercicio.getDia()
                    )) {

                throw new IllegalStateException(
                        "La rutina contiene ejercicios "
                        + "fuera de los días configurados."
                );
            }

            resultado.get(
                    ejercicio.getDia()
            ).add(ejercicio);
        }

        return resultado;
    }

    // ==========================================
    // 6. OBTENER EJERCICIO DE UNA RUTINA
    // ==========================================

    public RutinaEjercicio obtenerPorId(
            Integer idRutinaEjercicio,
            Integer idEntrenador) {

        validarIdentificador(
                idRutinaEjercicio,
                "ejercicio de la rutina"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        RutinaEjercicio registro =
                rutinaEjercicioRepository
                        .findByIdRutinaEjercicioAndRutinaEntrenadorIdEntrenador(
                                idRutinaEjercicio,
                                idEntrenador
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El ejercicio no existe "
                                        + "o no tienes permiso."
                                )
                        );

        if (registro.getRutina() == null) {

            throw new IllegalArgumentException(
                    "El ejercicio no está disponible."
            );
        }

        rutinaService.obtenerPorId(
                registro.getRutina().getIdRutina(),
                idEntrenador
        );

        return registro;
    }

    // ==========================================
    // 7. LISTAR EJERCICIOS ACTIVOS DEL CATALOGO
    // ==========================================

    public List<Ejercicio> listarEjerciciosActivos() {

        return ejercicioRepository
                .findByEstadoTrueOrderByNombreAsc();
    }

    // ==========================================
    // 8. AGREGAR O EDITAR EJERCICIO
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public RutinaEjercicio guardar(
            Integer idRutina,
            Integer idEntrenador,
            Integer idRutinaEjercicio,
            Integer idEjercicio,
            Integer dia,
            Integer orden,
            Integer series,
            String repeticiones,
            Integer descansoSegundos,
            String observaciones) {

        // ==========================================
        // 8.1. VALIDAR IDENTIFICADORES
        // ==========================================

        validarIdentificador(
                idRutina,
                "rutina"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        validarIdentificador(
                idEjercicio,
                "ejercicio"
        );

        if (idRutinaEjercicio != null) {

            validarIdentificador(
                    idRutinaEjercicio,
                    "ejercicio de la rutina"
            );
        }

        // ==========================================
        // 8.2. BLOQUEAR RUTINA AUTORIZADA
        // ==========================================

        Rutina rutina = rutinaService.bloquearRutina(
                idRutina,
                idEntrenador
        );

        // ==========================================
        // 8.3. PROTEGER HISTORIAL
        // ==========================================

        rutinaService.verificarEditable(idRutina);

        // ==========================================
        // 8.4. VALIDAR CONFIGURACION
        // ==========================================

        validarDatos(
                rutina,
                dia,
                orden,
                series,
                repeticiones,
                descansoSegundos
        );

        // ==========================================
        // 8.5. CONSULTAR EJERCICIO DEL CATALOGO
        // ==========================================

        Ejercicio ejercicio = ejercicioRepository
                .findById(idEjercicio)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El ejercicio seleccionado no existe."
                        )
                );

        if (!Boolean.TRUE.equals(
                ejercicio.getEstado())) {

            throw new IllegalArgumentException(
                    "El ejercicio seleccionado está inactivo."
            );
        }

        RutinaEjercicio registro;

        // ==========================================
        // 8.6. AGREGAR NUEVO EJERCICIO
        // ==========================================

        if (idRutinaEjercicio == null) {

            registro = new RutinaEjercicio();

            registro.setRutina(rutina);

            if (orden == null) {

                orden = calcularSiguienteOrden(
                        idRutina,
                        dia
                );
            }

            if (rutinaEjercicioRepository
                    .existsByRutinaIdRutinaAndDiaAndOrden(
                            idRutina,
                            dia,
                            orden
                    )) {

                throw new IllegalArgumentException(
                        "La posición seleccionada ya está ocupada."
                );
            }

        } else {

            // ==========================================
            // 8.7. EDITAR EJERCICIO EXISTENTE
            // ==========================================

            registro = obtenerRegistroDeRutina(
                    idRutinaEjercicio,
                    idRutina
            );

            // Conservar la posicion si permanece
            // en el mismo dia.

            if (orden == null) {

                if (Objects.equals(
                        dia,
                        registro.getDia()
                )) {

                    orden = registro.getOrden();

                } else {

                    orden = calcularSiguienteOrden(
                            idRutina,
                            dia
                    );
                }
            }

            // Evitar posiciones duplicadas,
            // excluyendo el registro actual.

            if (rutinaEjercicioRepository
                    .existsByRutinaIdRutinaAndDiaAndOrdenAndIdRutinaEjercicioNot(
                            idRutina,
                            dia,
                            orden,
                            idRutinaEjercicio
                    )) {

                throw new IllegalArgumentException(
                        "La posición seleccionada ya está ocupada."
                );
            }
        }

        // ==========================================
        // 8.8. VALIDAR POSICION DEFINITIVA
        // ==========================================

        if (orden == null || orden < 1) {

            throw new IllegalArgumentException(
                    "La posición del ejercicio no es válida."
            );
        }

        // ==========================================
        // 8.9. ACTUALIZAR CAMPOS PERMITIDOS
        // ==========================================

        registro.setEjercicio(ejercicio);

        registro.setDia(dia);

        registro.setOrden(orden);

        registro.setSeries(series);

        registro.setRepeticiones(
                repeticiones.trim()
        );

        registro.setDescansoSegundos(
                descansoSegundos
        );

        registro.setObservaciones(
                normalizarObservaciones(
                        observaciones
                )
        );

        // ==========================================
        // 8.10. GUARDAR REGISTRO
        // ==========================================

        return rutinaEjercicioRepository
                .saveAndFlush(registro);
    }

    // ==========================================
    // 9. ELIMINAR EJERCICIO DE UNA RUTINA
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void eliminar(
            Integer idRutina,
            Integer idRutinaEjercicio,
            Integer idEntrenador) {

        validarIdentificador(
                idRutina,
                "rutina"
        );

        validarIdentificador(
                idRutinaEjercicio,
                "ejercicio de la rutina"
        );

        validarIdentificador(
                idEntrenador,
                "entrenador"
        );

        // Bloquear primero la rutina.

        rutinaService.bloquearRutina(
                idRutina,
                idEntrenador
        );

        // Impedir cambios en rutinas asignadas.

        rutinaService.verificarEditable(idRutina);

        // Comprobar que el registro pertenece
        // a la rutina autorizada.

        RutinaEjercicio registro =
                obtenerRegistroDeRutina(
                        idRutinaEjercicio,
                        idRutina
                );

        rutinaEjercicioRepository.delete(registro);

        rutinaEjercicioRepository.flush();
    }

    // ==========================================
    // 10. OBTENER SIGUIENTE POSICION
    // ==========================================

    public Integer obtenerSiguienteOrden(
            Integer idRutina,
            Integer idEntrenador,
            Integer dia) {

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        validarDia(rutina, dia);

        return calcularSiguienteOrden(
                idRutina,
                dia
        );
    }

    // ==========================================
    // 11. CONTAR EJERCICIOS
    // ==========================================

    public long contarEjercicios(
            Integer idRutina,
            Integer idEntrenador) {

        rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        return rutinaEjercicioRepository
                .countByRutinaIdRutina(idRutina);
    }

    // ==========================================
    // 12. CONTAR EJERCICIOS POR DIA
    // ==========================================

    public long contarEjerciciosPorDia(
            Integer idRutina,
            Integer idEntrenador,
            Integer dia) {

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        validarDia(rutina, dia);

        return rutinaEjercicioRepository
                .countByRutinaIdRutinaAndDia(
                        idRutina,
                        dia
                );
    }

    // ==========================================
    // 13. CONTAR SERIES POR DIA
    // ==========================================

    public Long contarSeriesPorDia(
            Integer idRutina,
            Integer idEntrenador,
            Integer dia) {

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        validarDia(rutina, dia);

        Long total = rutinaEjercicioRepository
                .contarSeriesPorDia(
                        idRutina,
                        dia
                );

        return total == null ? 0L : total;
    }

    // ==========================================
    // 14. CONTAR SERIES TOTALES
    // ==========================================

    public Long contarSeriesTotales(
            Integer idRutina,
            Integer idEntrenador) {

        rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        Long total = rutinaEjercicioRepository
                .contarSeriesTotales(idRutina);

        return total == null ? 0L : total;
    }

    // ==========================================
    // 15. VERIFICAR RUTINA COMPLETA
    // ==========================================

    public boolean estaCompleta(
            Integer idRutina,
            Integer idEntrenador) {

        Rutina rutina = rutinaService.obtenerPorId(
                idRutina,
                idEntrenador
        );

        if (rutina.getDiasSemana() == null
                || rutina.getDiasSemana() < 1
                || rutina.getDiasSemana() > 7) {

            return false;
        }

        List<RutinaEjercicio> ejercicios =
                rutinaEjercicioRepository
                        .findByRutinaIdRutinaOrderByDiaAscOrdenAsc(
                                idRutina
                        );

        if (ejercicios.isEmpty()) {

            return false;
        }

        // ==========================================
        // 15.1. VALIDAR TODOS LOS EJERCICIOS
        // ==========================================

        boolean ejerciciosValidos =
                ejercicios.stream()
                        .allMatch(e ->
                                configuracionValida(
                                        e,
                                        rutina
                                )
                        );

        if (!ejerciciosValidos) {

            return false;
        }

        // ==========================================
        // 15.2. VALIDAR POSICIONES UNICAS
        // ==========================================

        long posicionesUnicas = ejercicios.stream()
                .map(e ->
                        e.getDia()
                        + ":"
                        + e.getOrden()
                )
                .distinct()
                .count();

        if (posicionesUnicas != ejercicios.size()) {

            return false;
        }

        // ==========================================
        // 15.3. VALIDAR DIAS CONFIGURADOS
        // ==========================================

        long diasConfigurados = ejercicios.stream()
                .map(RutinaEjercicio::getDia)
                .distinct()
                .count();

        return diasConfigurados
                == rutina.getDiasSemana();
    }

    // ==========================================
    // 16. OBTENER REGISTRO DE UNA RUTINA
    // ==========================================

    private RutinaEjercicio obtenerRegistroDeRutina(
            Integer idRutinaEjercicio,
            Integer idRutina) {

        RutinaEjercicio registro =
                rutinaEjercicioRepository
                        .findByIdRutinaEjercicioAndRutinaIdRutina(
                                idRutinaEjercicio,
                                idRutina
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El ejercicio no pertenece "
                                        + "a esta rutina."
                                )
                        );

        if (registro.getRutina() == null
                || !Objects.equals(
                        registro.getRutina().getIdRutina(),
                        idRutina
                )) {

            throw new IllegalArgumentException(
                    "El ejercicio no pertenece a esta rutina."
            );
        }

        return registro;
    }

    // ==========================================
    // 17. CALCULAR SIGUIENTE POSICION
    // ==========================================

    private Integer calcularSiguienteOrden(
            Integer idRutina,
            Integer dia) {

        Integer ultimoOrden =
                rutinaEjercicioRepository
                        .obtenerUltimoOrden(
                                idRutina,
                                dia
                        );

        if (ultimoOrden == null) {

            return 1;
        }

        if (ultimoOrden < 0
                || ultimoOrden == Integer.MAX_VALUE) {

            throw new IllegalArgumentException(
                    "No se puede calcular la siguiente posición."
            );
        }

        return ultimoOrden + 1;
    }

    // ==========================================
    // 18. VALIDAR CONFIGURACION DEL EJERCICIO
    // ==========================================

    private void validarDatos(
            Rutina rutina,
            Integer dia,
            Integer orden,
            Integer series,
            String repeticiones,
            Integer descansoSegundos) {

        validarDia(rutina, dia);

        if (orden != null && orden < 1) {

            throw new IllegalArgumentException(
                    "El orden debe ser mayor o igual a 1."
            );
        }

        if (series == null
                || series < 1
                || series > 30) {

            throw new IllegalArgumentException(
                    "Las series deben estar entre 1 y 30."
            );
        }

        if (repeticiones == null
                || repeticiones.isBlank()
                || repeticiones.trim().length() > 30) {

            throw new IllegalArgumentException(
                    "Las repeticiones son obligatorias "
                    + "y no pueden superar los 30 caracteres."
            );
        }

        if (descansoSegundos == null
                || descansoSegundos < 0
                || descansoSegundos > 600) {

            throw new IllegalArgumentException(
                    "El descanso debe estar entre 0 y 600 segundos."
            );
        }
    }

    // ==========================================
    // 19. VALIDAR DIA DE ENTRENAMIENTO
    // ==========================================

    private void validarDia(
            Rutina rutina,
            Integer dia) {

        if (rutina == null
                || rutina.getDiasSemana() == null
                || rutina.getDiasSemana() < 1
                || rutina.getDiasSemana() > 7) {

            throw new IllegalArgumentException(
                    "La rutina no tiene una frecuencia válida."
            );
        }

        if (dia == null
                || dia < 1
                || dia > rutina.getDiasSemana()) {

            throw new IllegalArgumentException(
                    "El día debe estar entre 1 y "
                    + rutina.getDiasSemana()
                    + "."
            );
        }
    }

    // ==========================================
    // 20. VERIFICAR CONFIGURACION COMPLETA
    // ==========================================

    private boolean configuracionValida(
            RutinaEjercicio ejercicio,
            Rutina rutina) {

        if (ejercicio == null
                || ejercicio.getEjercicio() == null
                || !Boolean.TRUE.equals(
                        ejercicio.getEjercicio().getEstado()
                )) {

            return false;
        }

        return ejercicio.getDia() != null
                && ejercicio.getDia() >= 1
                && ejercicio.getDia()
                        <= rutina.getDiasSemana()

                && ejercicio.getOrden() != null
                && ejercicio.getOrden() >= 1

                && ejercicio.getSeries() != null
                && ejercicio.getSeries() >= 1
                && ejercicio.getSeries() <= 30

                && ejercicio.getRepeticiones() != null
                && !ejercicio.getRepeticiones().isBlank()
                && ejercicio.getRepeticiones()
                        .trim().length() <= 30

                && ejercicio.getDescansoSegundos() != null
                && ejercicio.getDescansoSegundos() >= 0
                && ejercicio.getDescansoSegundos() <= 600;
    }

    // ==========================================
    // 21. VALIDAR IDENTIFICADORES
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
    // 22. NORMALIZAR OBSERVACIONES
    // ==========================================

    private String normalizarObservaciones(
            String observaciones) {

        if (observaciones == null
                || observaciones.isBlank()) {

            return null;
        }

        return observaciones.trim();
    }
}