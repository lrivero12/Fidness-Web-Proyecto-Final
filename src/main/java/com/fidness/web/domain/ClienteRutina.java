package com.fidness.web.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "cliente_rutinas")
public class ClienteRutina {

    // ==========================================
    // 1. ATRIBUTOS
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente_rutina")
    private Integer idClienteRutina;

    @NotNull(message = "El cliente es obligatorio.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @NotNull(message = "La rutina es obligatoria.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rutina", nullable = false)
    private Rutina rutina;

    @Column(
            name = "fecha_asignacion",
            nullable = false,
            updatable = false
    )
    private LocalDateTime fechaAsignacion;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de finalización es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @NotNull
    @Column(nullable = false)
    private Boolean estado = true;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public ClienteRutina() {
    }

    // ==========================================
    // 3. REGISTRO AUTOMATICO
    // ==========================================

    @PrePersist
    public void prePersist() {

        if (fechaAsignacion == null) {
            fechaAsignacion = LocalDateTime.now();
        }

        if (estado == null) {
            estado = true;
        }
    }

    // ==========================================
    // 4. GETTERS Y SETTERS
    // ==========================================

    public Integer getIdClienteRutina() {
        return idClienteRutina;
    }

    public void setIdClienteRutina(Integer idClienteRutina) {
        this.idClienteRutina = idClienteRutina;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Rutina getRutina() {
        return rutina;
    }

    public void setRutina(Rutina rutina) {
        this.rutina = rutina;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    // ==========================================
    // 5. VALIDAR FECHAS
    // ==========================================

    @AssertTrue(
            message = "La fecha final no puede ser anterior a la fecha de inicio."
    )
    @Transient
    public boolean isPeriodoValido() {

        if (fechaInicio == null || fechaFin == null) {
            return true;
        }

        return !fechaFin.isBefore(fechaInicio);
    }

    // ==========================================
    // 6. VERIFICAR VIGENCIA
    // ==========================================

    @Transient
    public boolean isVigente() {

        if (!Boolean.TRUE.equals(estado)) {
            return false;
        }

        if (fechaInicio == null || fechaFin == null) {
            return false;
        }

        if (fechaFin.isBefore(fechaInicio)) {
            return false;
        }

        LocalDate hoy = LocalDate.now();

        return !hoy.isBefore(fechaInicio)
                && !hoy.isAfter(fechaFin);
    }

    // ==========================================
    // 7. OBTENER ESTADO ACTUAL
    // ==========================================

    @Transient
    public String getEstadoActual() {

        if (!Boolean.TRUE.equals(estado)) {
            return "CANCELADA";
        }

        if (fechaInicio == null || fechaFin == null
                || fechaFin.isBefore(fechaInicio)) {

            return "SIN VIGENCIA";
        }

        LocalDate hoy = LocalDate.now();

        if (hoy.isBefore(fechaInicio)) {
            return "PENDIENTE";
        }

        if (hoy.isAfter(fechaFin)) {
            return "FINALIZADA";
        }

        if (getDiasRestantes() <= 7) {
            return "PROXIMA A FINALIZAR";
        }

        return "ACTIVA";
    }

    // ==========================================
    // 8. CALCULAR DURACION TOTAL
    // ==========================================

    @Transient
    public long getDuracionDias() {

        if (fechaInicio == null || fechaFin == null) {
            return 0;
        }

        if (fechaFin.isBefore(fechaInicio)) {
            return 0;
        }

        return ChronoUnit.DAYS.between(
                fechaInicio,
                fechaFin
        ) + 1;
    }

    // ==========================================
    // 9. CALCULAR DIAS RESTANTES
    // ==========================================

    @Transient
    public long getDiasRestantes() {

        if (!Boolean.TRUE.equals(estado)
                || fechaInicio == null
                || fechaFin == null
                || fechaFin.isBefore(fechaInicio)) {

            return 0;
        }

        LocalDate hoy = LocalDate.now();

        if (hoy.isBefore(fechaInicio)) {
            return getDuracionDias();
        }

        return Math.max(
                0,
                ChronoUnit.DAYS.between(hoy, fechaFin)
        );
    }

    // ==========================================
    // 10. CALCULAR DIAS TRANSCURRIDOS
    // ==========================================

    @Transient
    public long getDiasTranscurridos() {

        long duracion = getDuracionDias();

        if (duracion == 0) {
            return 0;
        }

        LocalDate hoy = LocalDate.now();

        long transcurridos = ChronoUnit.DAYS.between(
                fechaInicio,
                hoy
        );

        return Math.max(
                0,
                Math.min(duracion, transcurridos)
        );
    }

    // ==========================================
    // 11. CALCULAR PORCENTAJE DE PROGRESO
    // ==========================================

    @Transient
    public int getPorcentajeProgreso() {

        long duracion = getDuracionDias();

        if (duracion == 0
                || !Boolean.TRUE.equals(estado)) {

            return 0;
        }

        long transcurridos = getDiasTranscurridos();

        double porcentaje =
                (transcurridos * 100.0) / duracion;

        return (int) Math.min(
                100,
                Math.max(
                        0,
                        Math.round(porcentaje)
                )
        );
    }

    // ==========================================
    // 12. CALCULAR SEMANA ACTUAL
    // ==========================================

    @Transient
    public int getSemanaActual() {

        if (!Boolean.TRUE.equals(estado)
                || fechaInicio == null
                || fechaFin == null
                || fechaFin.isBefore(fechaInicio)) {

            return 0;
        }

        LocalDate hoy = LocalDate.now();

        if (hoy.isBefore(fechaInicio)) {
            return 0;
        }

        long duracion = getDuracionDias();

        int totalSemanas =
                (int) Math.ceil(duracion / 7.0);

        long transcurridos = getDiasTranscurridos();

        int semana = (int) (transcurridos / 7) + 1;

        return Math.min(semana, totalSemanas);
    }
}