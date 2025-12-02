package com.fisioterapia.model;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asistencias")
public class Asistencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false)
    private boolean asistio;

    private String observaciones;

    // Constructor vacío
    public Asistencia() {
        this.fechaHora = LocalDateTime.now();
        this.asistio = true;
    }

    // Constructor con parámetros
    public Asistencia(Paciente paciente, boolean asistio, String observaciones) {
        this.paciente = paciente;
        this.fechaHora = LocalDateTime.now();
        this.asistio = asistio;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public boolean isAsistio() { return asistio; }
    public void setAsistio(boolean asistio) { this.asistio = asistio; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    @Override
    public String toString() {
        return "Asistencia{" +
                "id=" + id +
                ", paciente=" + paciente +
                ", fechaHora=" + fechaHora +
                ", asistio=" + asistio +
                ", observaciones='" + observaciones + '\'' +
                '}';
    }
}