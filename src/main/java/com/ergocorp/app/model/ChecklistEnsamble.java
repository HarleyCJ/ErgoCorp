package com.ergocorp.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "checklist_ensamble")
public class ChecklistEnsamble {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudCotizacion solicitud;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detalle_id")
    private CotizacionDetalle detalle;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(nullable = false)
    private boolean completado = false;

    @Column(length = 500)
    private String observacionNovedad;

    private LocalDateTime fechaActualizacion;

    @Column(length = 120)
    private String usuarioEnsamblador;

    public ChecklistEnsamble() {
    }

    public ChecklistEnsamble(SolicitudCotizacion solicitud, CotizacionDetalle detalle, String descripcion) {
        this.solicitud = solicitud;
        this.detalle = detalle;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SolicitudCotizacion getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudCotizacion solicitud) {
        this.solicitud = solicitud;
    }

    public CotizacionDetalle getDetalle() {
        return detalle;
    }

    public void setDetalle(CotizacionDetalle detalle) {
        this.detalle = detalle;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public boolean isCompletado() {
        return completado;
    }

    public void setCompletado(boolean completado) {
        this.completado = completado;
    }

    public String getObservacionNovedad() {
        return observacionNovedad;
    }

    public void setObservacionNovedad(String observacionNovedad) {
        this.observacionNovedad = observacionNovedad;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getUsuarioEnsamblador() {
        return usuarioEnsamblador;
    }

    public void setUsuarioEnsamblador(String usuarioEnsamblador) {
        this.usuarioEnsamblador = usuarioEnsamblador;
    }

    public boolean isConNovedad() {
        return observacionNovedad != null && !observacionNovedad.isBlank();
    }

    public String getFechaFormateada() {
        return fechaActualizacion == null ? "Sin registro"
                : fechaActualizacion.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
    }
}
