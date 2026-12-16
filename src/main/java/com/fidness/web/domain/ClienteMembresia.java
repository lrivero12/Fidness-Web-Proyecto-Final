package com.fidness.web.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "cliente_membresias")
public class ClienteMembresia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente_membresia")
    private Integer idClienteMembresia;

    @NotNull(message = "Debes seleccionar un cliente.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @NotNull(message = "Debes seleccionar una membresía.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_membresia", nullable = false)
    private Membresia membresia;

    @NotNull(message = "La fecha de inicio es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de vencimiento es obligatoria.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;

    @NotNull(message = "El estado es obligatorio.")
    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    public ClienteMembresia() {
    }

    public Integer getIdClienteMembresia() {
        return idClienteMembresia;
    }

    public void setIdClienteMembresia(Integer idClienteMembresia) {
        this.idClienteMembresia = idClienteMembresia;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Membresia getMembresia() {
        return membresia;
    }

    public void setMembresia(Membresia membresia) {
        this.membresia = membresia;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    // ==========================================
    // CALCULAR DIAS RESTANTES DE VIGENCIA
    // ==========================================

    @Transient
    public long getDiasRestantes() {

        if (fechaVencimiento == null
                || !Boolean.TRUE.equals(estado)) {
            return 0;
        }

        return Math.max(
                0,
                ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        fechaVencimiento
                )
        );
    }

    // ==========================================
    // CALCULAR ESTADO ACTUAL DE LA MEMBRESIA
    // ==========================================

    @Transient
    public String getEstadoActual() {

        if (!Boolean.TRUE.equals(estado)) {
            return "INACTIVA";
        }

        if (fechaInicio == null || fechaVencimiento == null) {
            return "SIN VIGENCIA";
        }

        LocalDate hoy = LocalDate.now();

        if (hoy.isBefore(fechaInicio)) {
            return "PENDIENTE";
        }

        if (hoy.isAfter(fechaVencimiento)) {
            return "VENCIDA";
        }

        if (getDiasRestantes() <= 7) {
            return "PROXIMA A VENCER";
        }

        return "ACTIVA";
    }

    // ==========================================
    // VERIFICAR SI LA MEMBRESIA ESTA VIGENTE
    // ==========================================

    @Transient
    public boolean isVigente() {

        LocalDate hoy = LocalDate.now();

        return Boolean.TRUE.equals(estado)
                && fechaInicio != null
                && fechaVencimiento != null
                && !hoy.isBefore(fechaInicio)
                && !hoy.isAfter(fechaVencimiento);
    }
}