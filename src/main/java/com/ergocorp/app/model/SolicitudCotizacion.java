package com.ergocorp.app.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "solicitudes_cotizacion")
public class SolicitudCotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String empresaCliente;

    @Column(nullable = false, length = 40)
    private String nit;

    @Column(nullable = false, length = 150)
    private String contactoEmail;

    @Column(nullable = false, length = 150)
    private String piezaNombre;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalEstimado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_corporativo_id")
    private ClienteCorporativo clienteCorporativo;

    @OneToMany(mappedBy = "cotizacion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CotizacionDetalle> detalles = new ArrayList<>();

    @Column(nullable = false, length = 40)
    private String estado = "En revisión";

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    public SolicitudCotizacion() {
    }

    public SolicitudCotizacion(String codigo, String empresaCliente, String nit, String contactoEmail,
                               String piezaNombre, Integer cantidad, BigDecimal totalEstimado,
                               String estado, LocalDateTime fecha) {
        this.codigo = codigo;
        this.empresaCliente = empresaCliente;
        this.nit = nit;
        this.contactoEmail = contactoEmail;
        this.piezaNombre = piezaNombre;
        this.cantidad = cantidad;
        this.totalEstimado = totalEstimado;
        this.estado = estado;
        this.fecha = fecha;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getEmpresaCliente() {
        return empresaCliente;
    }

    public void setEmpresaCliente(String empresaCliente) {
        this.empresaCliente = empresaCliente;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getContactoEmail() {
        return contactoEmail;
    }

    public void setContactoEmail(String contactoEmail) {
        this.contactoEmail = contactoEmail;
    }

    public String getPiezaNombre() {
        return piezaNombre;
    }

    public void setPiezaNombre(String piezaNombre) {
        this.piezaNombre = piezaNombre;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getTotalEstimado() {
        return totalEstimado;
    }

    public void setTotalEstimado(BigDecimal totalEstimado) {
        this.totalEstimado = totalEstimado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public ClienteCorporativo getClienteCorporativo() {
        return clienteCorporativo;
    }

    public void setClienteCorporativo(ClienteCorporativo clienteCorporativo) {
        this.clienteCorporativo = clienteCorporativo;
    }

    public List<CotizacionDetalle> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<CotizacionDetalle> detalles) {
        this.detalles = detalles;
    }

    public boolean isPagada() {
        return "Pago Confirmado".equals(estado) || "Pagada".equals(estado);
    }

    public boolean isReservada() {
        return "Reservada".equals(estado);
    }

    public boolean isEnsamblada() {
        return "Ensamblado".equals(estado);
    }

    public boolean isEnCorreccion() {
        return "En Corrección".equals(estado);
    }

    public boolean isEntregada() {
        return "Entregada".equals(estado);
    }

    public boolean isConfigurando() {
        return "Configurando".equals(estado) || "En revisión".equals(estado);
    }

    public boolean isPendienteEnsamble() {
        return isReservada() || isEnCorreccion();
    }

    public boolean isBloqueada() {
        return isPagada() || isReservada() || isEnsamblada() || isEnCorreccion() || isEntregada();
    }

    public String getEstadoClase() {
        if (isPagada()) {
            return "bg-success";
        }
        if (isReservada()) {
            return "bg-info text-dark";
        }
        if (isEnsamblada()) {
            return "bg-primary";
        }
        if (isEnCorreccion()) {
            return "bg-danger";
        }
        if (isEntregada()) {
            return "bg-dark";
        }
        return "bg-warning text-dark";
    }

    public String getFechaFormateada() {
        return fecha == null ? "" : fecha.format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
    }
}
