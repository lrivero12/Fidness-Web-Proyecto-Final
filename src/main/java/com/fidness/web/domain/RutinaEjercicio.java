package com.fidness.web.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(
        name = "rutina_ejercicios",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uq_rutina_dia_orden",
                    columnNames = {
                        "id_rutina",
                        "dia",
                        "orden"
                    }
            )
        }
)
public class RutinaEjercicio {

    // ==========================================
    // 1. ATRIBUTOS
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rutina_ejercicio")
    private Integer idRutinaEjercicio;

    @NotNull(message = "La rutina es obligatoria.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rutina", nullable = false)
    private Rutina rutina;

    @NotNull(message = "El ejercicio es obligatorio.")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ejercicio", nullable = false)
    private Ejercicio ejercicio;

    @NotNull(message = "El día de entrenamiento es obligatorio.")
    @Min(
            value = 1,
            message = "El día debe ser mayor o igual a 1."
    )
    @Max(
            value = 7,
            message = "El día no puede superar el valor 7."
    )
    @Column(nullable = false)
    private Integer dia;

    @NotNull(message = "El orden es obligatorio.")
    @Min(
            value = 1,
            message = "El orden debe ser mayor o igual a 1."
    )
    @Column(nullable = false)
    private Integer orden = 1;

    @NotNull(message = "La cantidad de series es obligatoria.")
    @Min(
            value = 1,
            message = "Debe existir al menos una serie."
    )
    @Max(
            value = 30,
            message = "No se permiten más de 30 series."
    )
    @Column(nullable = false)
    private Integer series;

    @NotBlank(message = "Las repeticiones son obligatorias.")
    @Size(
            max = 30,
            message = "Las repeticiones no pueden superar los 30 caracteres."
    )
    @Column(nullable = false, length = 30)
    private String repeticiones;

    @NotNull(message = "El descanso es obligatorio.")
    @Min(
            value = 0,
            message = "El descanso no puede ser negativo."
    )
    @Max(
            value = 600,
            message = "El descanso máximo es de 600 segundos."
    )
    @Column(name = "descanso_segundos", nullable = false)
    private Integer descansoSegundos = 60;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    // ==========================================
    // 2. CONSTRUCTOR
    // ==========================================

    public RutinaEjercicio() {
    }

    // ==========================================
    // 3. GETTERS Y SETTERS
    // ==========================================

    public Integer getIdRutinaEjercicio() {
        return idRutinaEjercicio;
    }

    public void setIdRutinaEjercicio(Integer idRutinaEjercicio) {
        this.idRutinaEjercicio = idRutinaEjercicio;
    }

    public Rutina getRutina() {
        return rutina;
    }

    public void setRutina(Rutina rutina) {
        this.rutina = rutina;
    }

    public Ejercicio getEjercicio() {
        return ejercicio;
    }

    public void setEjercicio(Ejercicio ejercicio) {
        this.ejercicio = ejercicio;
    }

    public Integer getDia() {
        return dia;
    }

    public void setDia(Integer dia) {
        this.dia = dia;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Integer getSeries() {
        return series;
    }

    public void setSeries(Integer series) {
        this.series = series;
    }

    public String getRepeticiones() {
        return repeticiones;
    }

    public void setRepeticiones(String repeticiones) {
        this.repeticiones = repeticiones;
    }

    public Integer getDescansoSegundos() {
        return descansoSegundos;
    }

    public void setDescansoSegundos(Integer descansoSegundos) {
        this.descansoSegundos = descansoSegundos;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    // ==========================================
    // 4. METODOS AUXILIARES
    // ==========================================

    @Transient
    public String getDescansoFormateado() {

        if (descansoSegundos == null) {
            return "Sin especificar";
        }

        if (descansoSegundos == 0) {
            return "Sin descanso";
        }

        int minutos = descansoSegundos / 60;
        int segundos = descansoSegundos % 60;

        if (minutos == 0) {
            return segundos + " s";
        }

        if (segundos == 0) {
            return minutos + " min";
        }

        return minutos + " min " + segundos + " s";
    }

    @Transient
    public String getDiaTexto() {

        if (dia == null) {
            return "Sin especificar";
        }

        return "Día " + dia;
    }

    @Transient
    public String getResumenEntrenamiento() {

        if (series == null || repeticiones == null) {
            return "Sin especificar";
        }

        return series + " x " + repeticiones;
    }
}