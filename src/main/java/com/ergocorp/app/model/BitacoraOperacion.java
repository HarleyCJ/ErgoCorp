package com.ergocorp.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "bitacora_operaciones")
public class BitacoraOperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, length = 120)
    private String usuarioEmail;

    @Column(nullable = false, length = 30)
    private String rol;

    @Column(nullable = false, length = 120)
    private String accion;

    @Column(length = 500)
    private String detalle;

    @Column(nullable = false, length = 20)
    private String estadoResultado;

    public BitacoraOperacion() {
    }

    public BitacoraOperacion(LocalDateTime fechaHora, String usuarioEmail, String rol, String accion,
                             String detalle, String estadoResultado) {
        this.fechaHora = fechaHora;
        this.usuarioEmail = usuarioEmail;
        this.rol = rol;
        this.accion = accion;
        this.detalle = detalle;
        this.estadoResultado = estadoResultado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public String getEstadoResultado() {
        return estadoResultado;
    }

    public void setEstadoResultado(String estadoResultado) {
        this.estadoResultado = estadoResultado;
    }

    public String getFechaFormateada() {
        return fechaHora == null ? "" : fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public boolean isExitoso() {
        return "EXITOSO".equals(estadoResultado);
    }
}
