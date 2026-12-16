package com.fidness.web.service;

import com.fidness.web.domain.Cliente;
import com.fidness.web.domain.ClienteMembresia;
import com.fidness.web.domain.Membresia;

import com.fidness.web.repository.ClienteMembresiaRepository;
import com.fidness.web.repository.MembresiaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.time.DateTimeException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClienteMembresiaService {

    // ==========================================
    // 1. CONSTANTES
    // ==========================================

    private static final int DURACION_MINIMA = 1;

    private static final int DURACION_MAXIMA = 3650;

    private static final int DIAS_ALERTA_VENCIMIENTO = 7;

    // ==========================================
    // 2. DEPENDENCIAS
    // ==========================================

    private final ClienteMembresiaRepository
            clienteMembresiaRepository;

    private final MembresiaRepository
            membresiaRepository;

    private final EntityManager entityManager;

    // ==========================================
    // 3. CONSTRUCTOR
    // ==========================================

    public ClienteMembresiaService(
            ClienteMembresiaRepository clienteMembresiaRepository,
            MembresiaRepository membresiaRepository,
            EntityManager entityManager) {

        this.clienteMembresiaRepository =
                clienteMembresiaRepository;

        this.membresiaRepository =
                membresiaRepository;

        this.entityManager =
                entityManager;
    }

    // ==========================================
    // 4. LISTAR TODAS LAS ASIGNACIONES
    // ==========================================

    public List<ClienteMembresia> listarTodas() {

        return clienteMembresiaRepository
                .findAllByOrderByFechaInicioDesc();
    }

    // ==========================================
    // 5. CONSULTAR HISTORIAL DEL CLIENTE
    // ==========================================

    public List<ClienteMembresia> listarPorCliente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return clienteMembresiaRepository
                .findByClienteIdClienteOrderByFechaInicioDesc(
                        idCliente
                );
    }

    // ==========================================
    // 6. BUSCAR ASIGNACION POR ID
    // ==========================================

    public Optional<ClienteMembresia> buscarPorId(
            Integer id) {

        validarIdentificador(
                id,
                "asignación"
        );

        return clienteMembresiaRepository
                .findById(id);
    }

    // ==========================================
    // 7. ASIGNAR MEMBRESIA A UN CLIENTE
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteMembresia asignarMembresia(
            Integer idCliente,
            Integer idMembresia,
            LocalDate fechaInicio) {

        // ==========================================
        // 7.1. VALIDAR IDENTIFICADORES
        // ==========================================

        validarIdentificador(
                idCliente,
                "cliente"
        );

        validarIdentificador(
                idMembresia,
                "membresía"
        );

        // ==========================================
        // 7.2. VALIDAR FECHA DE INICIO
        // ==========================================

        validarFechaInicio(fechaInicio);

        // ==========================================
        // 7.3. BLOQUEAR CLIENTE
        // ==========================================

        Cliente cliente =
                bloquearCliente(idCliente);

        verificarClienteActivo(cliente);

        // ==========================================
        // 7.4. BLOQUEAR PLAN DE MEMBRESIA
        // ==========================================

        Membresia membresia =
                bloquearMembresia(idMembresia);

        // ==========================================
        // 7.5. VALIDAR CONFIGURACION DEL PLAN
        // ==========================================

        validarMembresia(membresia);

        // ==========================================
        // 7.6. CALCULAR FECHA DE VENCIMIENTO
        // ==========================================

        LocalDate fechaVencimiento =
                calcularFechaVencimiento(
                        fechaInicio,
                        membresia.getDuracionDias()
                );

        // ==========================================
        // 7.7. VALIDAR PERIODOS SUPERPUESTOS
        // ==========================================

        long superpuestas =
                clienteMembresiaRepository
                        .contarMembresiasSuperpuestas(
                                idCliente,
                                fechaInicio,
                                fechaVencimiento
                        );

        if (superpuestas > 0) {

            throw new IllegalArgumentException(
                    "El cliente ya tiene una membresía "
                    + "asignada durante ese período."
            );
        }

        // ==========================================
        // 7.8. CREAR ASIGNACION
        // ==========================================

        ClienteMembresia asignacion =
                new ClienteMembresia();

        asignacion.setCliente(cliente);

        asignacion.setMembresia(membresia);

        asignacion.setFechaInicio(
                fechaInicio
        );

        asignacion.setFechaVencimiento(
                fechaVencimiento
        );

        asignacion.setEstado(true);

        // ==========================================
        // 7.9. GUARDAR ASIGNACION
        // ==========================================

        return clienteMembresiaRepository
                .saveAndFlush(asignacion);
    }

    // ==========================================
    // 8. CONSULTAR MEMBRESIA VIGENTE DEL CLIENTE
    // ==========================================

    public Optional<ClienteMembresia> obtenerVigente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return clienteMembresiaRepository
                .findMembresiasVigentesCliente(
                        idCliente,
                        LocalDate.now()
                )
                .stream()
                .findFirst();
    }

    // ==========================================
    // 9. CONSULTAR ULTIMA MEMBRESIA REGISTRADA
    // ==========================================

    public Optional<ClienteMembresia> obtenerUltima(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        return clienteMembresiaRepository
                .findFirstByClienteIdClienteOrderByFechaInicioDescIdClienteMembresiaDesc(
                        idCliente
                );
    }

    // ==========================================
    // 10. LISTAR MEMBRESIAS VIGENTES
    // ==========================================

    public List<ClienteMembresia> listarVigentes() {

        return clienteMembresiaRepository
                .findMembresiasVigentes(
                        LocalDate.now()
                );
    }

    // ==========================================
    // 11. LISTAR MEMBRESIAS PROXIMAS A VENCER
    // ==========================================

    public List<ClienteMembresia>
            listarProximasAVencer() {

        LocalDate hoy = LocalDate.now();

        return clienteMembresiaRepository
                .findProximasAVencer(
                        hoy,
                        hoy.plusDays(
                                DIAS_ALERTA_VENCIMIENTO
                        )
                );
    }

    // ==========================================
    // 12. LISTAR MEMBRESIAS VENCIDAS
    // ==========================================

    public List<ClienteMembresia> listarVencidas() {

        return clienteMembresiaRepository
                .findMembresiasVencidas(
                        LocalDate.now()
                );
    }

    // ==========================================
    // 13. CANCELAR UNA ASIGNACION
    // ==========================================

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteMembresia cancelar(Integer id) {

        // ==========================================
        // 13.1. VALIDAR IDENTIFICADOR
        // ==========================================

        validarIdentificador(
                id,
                "asignación"
        );

        // ==========================================
        // 13.2. CONSULTAR REFERENCIA INICIAL
        // ==========================================

        ClienteMembresia referencia =
                clienteMembresiaRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "La asignación no existe."
                                )
                        );

        if (referencia.getCliente() == null) {

            throw new IllegalArgumentException(
                    "La asignación no tiene un cliente válido."
            );
        }

        Integer idCliente =
                referencia.getCliente().getIdCliente();

        // ==========================================
        // 13.3. BLOQUEAR CLIENTE
        // ==========================================

        bloquearCliente(idCliente);

        // ==========================================
        // 13.4. BLOQUEAR ASIGNACION
        // ==========================================

        ClienteMembresia asignacion =
                entityManager.find(
                        ClienteMembresia.class,
                        id,
                        LockModeType.PESSIMISTIC_WRITE
                );

        if (asignacion == null) {

            throw new IllegalArgumentException(
                    "La asignación no existe."
            );
        }

        // ==========================================
        // 13.5. ACTUALIZAR ENTIDAD BLOQUEADA
        // ==========================================

        entityManager.refresh(
                asignacion,
                LockModeType.PESSIMISTIC_WRITE
        );

        // ==========================================
        // 13.6. REVALIDAR RELACION CON CLIENTE
        // ==========================================

        if (asignacion.getCliente() == null
                || !Objects.equals(
                        asignacion.getCliente()
                                .getIdCliente(),
                        idCliente
                )) {

            throw new IllegalArgumentException(
                    "La asignación no está disponible."
            );
        }

        // ==========================================
        // 13.7. VALIDAR ESTADO ACTUAL
        // ==========================================

        if (!Boolean.TRUE.equals(
                asignacion.getEstado())) {

            throw new IllegalArgumentException(
                    "La membresía ya se encuentra inactiva."
            );
        }

        // ==========================================
        // 13.8. VALIDAR PERIODO
        // ==========================================

        if (asignacion.getFechaInicio() == null
                || asignacion.getFechaVencimiento() == null
                || asignacion.getFechaVencimiento()
                        .isBefore(
                                asignacion.getFechaInicio()
                        )) {

            throw new IllegalArgumentException(
                    "La membresía contiene un período inválido."
            );
        }

        // ==========================================
        // 13.9. IMPEDIR CANCELACION DE VENCIDAS
        // ==========================================

        if (asignacion.getFechaVencimiento()
                .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "No se puede cancelar una membresía vencida."
            );
        }

        // ==========================================
        // 13.10. CANCELAR SIN ELIMINAR HISTORIAL
        // ==========================================

        asignacion.setEstado(false);

        return clienteMembresiaRepository
                .saveAndFlush(asignacion);
    }

    // ==========================================
    // 14. CONTAR MEMBRESIAS VIGENTES
    // ==========================================

    public long contarVigentes() {

        return clienteMembresiaRepository
                .contarMembresiasVigentes(
                        LocalDate.now()
                );
    }

    // ==========================================
    // 15. CONTAR PROXIMAS A VENCER
    // ==========================================

    public long contarProximasAVencer() {

        return listarProximasAVencer()
                .size();
    }

    // ==========================================
    // 16. CONTAR MEMBRESIAS VENCIDAS
    // ==========================================

    public long contarVencidas() {

        return listarVencidas()
                .size();
    }

    // ==========================================
    // 17. CONTAR TODAS LAS ASIGNACIONES
    // ==========================================

    public long contarTodas() {

        return clienteMembresiaRepository
                .count();
    }

    // ==========================================
    // 18. CONTAR ASIGNACIONES POR PLAN
    // ==========================================

    public long contarPorPlan(
            Integer idMembresia) {

        validarIdentificador(
                idMembresia,
                "membresía"
        );

        return clienteMembresiaRepository
                .countByMembresiaIdMembresia(
                        idMembresia
                );
    }

    // ==========================================
    // 19. BLOQUEAR CLIENTE
    // ==========================================

    private Cliente bloquearCliente(
            Integer idCliente) {

        validarIdentificador(
                idCliente,
                "cliente"
        );

        Cliente cliente =
                entityManager.find(
                        Cliente.class,
                        idCliente,
                        LockModeType.PESSIMISTIC_WRITE
                );

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "El cliente seleccionado no existe."
            );
        }

        entityManager.refresh(
                cliente,
                LockModeType.PESSIMISTIC_WRITE
        );

        return cliente;
    }

    // ==========================================
    // 20. BLOQUEAR MEMBRESIA
    // ==========================================

    private Membresia bloquearMembresia(
            Integer idMembresia) {

        validarIdentificador(
                idMembresia,
                "membresía"
        );

        Membresia membresia =
                entityManager.find(
                        Membresia.class,
                        idMembresia,
                        LockModeType.PESSIMISTIC_READ
                );

        if (membresia == null) {

            throw new IllegalArgumentException(
                    "La membresía seleccionada no existe."
            );
        }

        entityManager.refresh(
                membresia,
                LockModeType.PESSIMISTIC_READ
        );

        return membresia;
    }

    // ==========================================
    // 21. VERIFICAR CLIENTE ACTIVO
    // ==========================================

    private void verificarClienteActivo(
            Cliente cliente) {

        if (cliente == null
                || cliente.getUsuario() == null
                || !Boolean.TRUE.equals(
                        cliente.getUsuario().getEstado()
                )) {

            throw new IllegalArgumentException(
                    "El cliente seleccionado está inactivo."
            );
        }
    }

    // ==========================================
    // 22. VALIDAR CONFIGURACION DE MEMBRESIA
    // ==========================================

    private void validarMembresia(
            Membresia membresia) {

        if (membresia == null) {

            throw new IllegalArgumentException(
                    "La membresía seleccionada no existe."
            );
        }

        if (!Boolean.TRUE.equals(
                membresia.getEstado())) {

            throw new IllegalArgumentException(
                    "No se puede asignar una membresía inactiva."
            );
        }

        Integer duracion =
                membresia.getDuracionDias();

        if (duracion == null
                || duracion < DURACION_MINIMA
                || duracion > DURACION_MAXIMA) {

            throw new IllegalArgumentException(
                    "La duración de la membresía "
                    + "debe estar entre 1 y 3650 días."
            );
        }

        if (membresia.getPrecio() == null
                || membresia.getPrecio()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "El precio de la membresía no es válido."
            );
        }
    }

    // ==========================================
    // 23. VALIDAR FECHA DE INICIO
    // ==========================================

    private void validarFechaInicio(
            LocalDate fechaInicio) {

        if (fechaInicio == null) {

            throw new IllegalArgumentException(
                    "Debes indicar la fecha de inicio."
            );
        }

        if (fechaInicio.getYear() < 1000
                || fechaInicio.getYear() > 9999) {

            throw new IllegalArgumentException(
                    "La fecha de inicio no es válida."
            );
        }
    }

    // ==========================================
    // 24. CALCULAR FECHA DE VENCIMIENTO
    // ==========================================

    private LocalDate calcularFechaVencimiento(
            LocalDate fechaInicio,
            Integer duracionDias) {

        validarFechaInicio(fechaInicio);

        if (duracionDias == null
                || duracionDias < DURACION_MINIMA
                || duracionDias > DURACION_MAXIMA) {

            throw new IllegalArgumentException(
                    "La duración de la membresía no es válida."
            );
        }

        LocalDate fechaVencimiento;

        try {

            fechaVencimiento =
                    fechaInicio.plusDays(
                            duracionDias - 1L
                    );

        } catch (DateTimeException ex) {

            throw new IllegalArgumentException(
                    "El período de la membresía no es válido."
            );
        }

        if (fechaVencimiento.getYear() > 9999
                || fechaVencimiento.isBefore(
                        fechaInicio
                )) {

            throw new IllegalArgumentException(
                    "La fecha de vencimiento no es válida."
            );
        }

        return fechaVencimiento;
    }

    // ==========================================
    // 25. VALIDAR IDENTIFICADORES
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
}