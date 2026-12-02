package com.ergocorp.app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes_corporativos")
public class ClienteCorporativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombreEmpresa;

    @Column(nullable = false, unique = true, length = 40)
    private String nit;

    @Column(nullable = false, length = 120)
    private String contacto;

    @Column(nullable = false, length = 150)
    private String correo;

    @Column(nullable = false, length = 40)
    private String telefono;

    public ClienteCorporativo() {
    }

    public ClienteCorporativo(String nombreEmpresa, String nit, String contacto, String correo, String telefono) {
        this.nombreEmpresa = nombreEmpresa;
        this.nit = nit;
        this.contacto = contacto;
        this.correo = correo;
        this.telefono = telefono;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
