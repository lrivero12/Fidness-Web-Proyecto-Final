package com.fidness.web.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "rutinas",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uq_rutina_entrenador_nombre",
                    columnNames = {"id_entrenador", "nombre"}
            )
        }
)
public class Rutina {

    // ==========================================
    // 1. ATRIBUTOS
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rutina")
    private Integer idRutina;

    @NotNull(message = "El entrenador es obligatorio.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_entrenador", nullable = false)
    private Entrenador entrenador;

    @NotBlank(message = "El nombre de la rutina es obligatorio.")
    @Size(
            max = 100,
            message = "El nombre no puede superar los 100 caracteres."
    )
    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotBlank(message = "El objetivo es obligatorio.")
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String objetivo;

    @NotBlank(message = "El nivel es obligatorio.")
    @Size(max = 30)
    @Column(nullable = false, length = 30)
    private String nivel;

    @NotNull(message = "La cantidad de días es obligatoria.")
    @Min(
            value = 1,
            message = "La rutina debe tener al menos un día."
    )
    @Max(
            value = 7,
            message = "La rutina no puede superar los 7 días."
    )
    @Column(name = "dias_semana", nullable = false)
    private Integer diasSemana;

    @NotNull(message = "La duración es obligatoria.")
    @Min(
            value = 1,
            message = "La duración mínima es de una semana."
    )
    @Max(
            value = 52,
            message = "La duración máxima es de 52 semanas."
    )
    @Column(name = "duracion_semanas", nullable = false)
    private Integer duracionSemanas;

    @Column(
            name = "fecha_creacion",
            nullable = false,
            updatable = false
    )
    private LocalDateTime fechaCreacion;

    @NotNull
    @Column(nullable = false)
    private Boolean estado = true;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public Rutina() {
    }

    // ==========================================
    // 3. FECHA AUTOMATICA DE CREACION
    // ==========================================

    @PrePersist
    public void prePersist() {

        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }

        if (estado == null) {
            estado = true;
        }
    }

    // ==========================================
    // 4. GETTERS Y SETTERS
    // ==========================================

    public Integer getIdRutina() {
        return idRutina;
    }

    public void setIdRutina(Integer idRutina) {
        this.idRutina = idRutina;
    }

    public Entrenador getEntrenador() {
        return entrenador;
    }

    public void setEntrenador(Entrenador entrenador) {
        this.entrenador = entrenador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public Integer getDiasSemana() {
        return diasSemana;
    }

    public void setDiasSemana(Integer diasSemana) {
        this.diasSemana = diasSemana;
    }

    public Integer getDuracionSemanas() {
        return duracionSemanas;
    }

    public void setDuracionSemanas(Integer duracionSemanas) {
        this.duracionSemanas = duracionSemanas;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    // ==========================================
    // 5. METODOS AUXILIARES
    // ==========================================

    @Transient
    public String getEstadoTexto() {

        return Boolean.TRUE.equals(estado)
                ? "ACTIVA"
                : "INACTIVA";
    }

    @Transient
    public Integer getDuracionDias() {

        if (duracionSemanas == null) {
            return 0;
        }

        return duracionSemanas * 7;
    }
}