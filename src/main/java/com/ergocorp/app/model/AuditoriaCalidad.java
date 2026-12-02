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
@Table(name = "auditorias_calidad")
public class AuditoriaCalidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudCotizacion solicitud;

    @Column(nullable = false, length = 30)
    private String resultado;

    @Column(nullable = false, length = 30)
    private String decision;

    @Column(length = 500)
    private String motivoCorreccion;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, length = 120)
    private String usuarioAuditor;

    public AuditoriaCalidad() {
    }

    public AuditoriaCalidad(SolicitudCotizacion solicitud, String resultado, String decision,
                            String motivoCorreccion, LocalDateTime fecha, String usuarioAuditor) {
        this.solicitud = solicitud;
        this.resultado = resultado;
        this.decision = decision;
        this.motivoCorreccion = motivoCorreccion;
        this.fecha = fecha;
        this.usuarioAuditor = usuarioAuditor;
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

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getMotivoCorreccion() {
        return motivoCorreccion;
    }

    public void setMotivoCorreccion(String motivoCorreccion) {
        this.motivoCorreccion = motivoCorreccion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getUsuarioAuditor() {
        return usuarioAuditor;
    }

    public void setUsuarioAuditor(String usuarioAuditor) {
        this.usuarioAuditor = usuarioAuditor;
    }

    public String getFechaFormateada() {
        return fecha == null ? "" : fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
