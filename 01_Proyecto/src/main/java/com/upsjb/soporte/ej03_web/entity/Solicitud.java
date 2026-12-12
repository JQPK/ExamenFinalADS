package com.upsjb.soporte.ej03_web.entity;

import com.upsjb.soporte.ej01_calculo.DesgloseCosto;
import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes")
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id")
    private Tecnico tecnico;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_servicio", nullable = false, length = 20)
    private TipoServicio tipoServicio;

    @Column(name = "cantidad_equipos", nullable = false)
    private Integer cantidadEquipos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridad prioridad;

    @Column(name = "tarifa_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaBase;

    @Column(name = "descuento_volumen", nullable = false, precision = 10, scale = 2)
    private BigDecimal descuentoVolumen;

    @Column(name = "descuento_corporativo", nullable = false, precision = 10, scale = 2)
    private BigDecimal descuentoCorporativo;

    @Column(name = "recargo_urgencia", nullable = false, precision = 10, scale = 2)
    private BigDecimal recargoUrgencia;

    @Column(name = "costo_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado;

    @Column(length = 500)
    private String descripcion;

    @Column(length = 500)
    private String diagnostico;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Version
    @Column(nullable = false)
    private Long version;

    @PrePersist
    void alCrear() {
        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
        if (estado == null) {
            estado = EstadoSolicitud.REGISTRADA;
        }
    }

    public void aplicarDesglose(DesgloseCosto desglose) {
        this.tarifaBase = desglose.tarifaBase().setScale(2, RoundingMode.HALF_UP);
        this.descuentoVolumen = desglose.descuentoVolumen().setScale(2, RoundingMode.HALF_UP);
        this.descuentoCorporativo = desglose.descuentoCorporativo().setScale(2, RoundingMode.HALF_UP);
        this.recargoUrgencia = desglose.recargoUrgencia().setScale(2, RoundingMode.HALF_UP);
        this.costoTotal = desglose.totalFinal();
    }

    public boolean esTerminal() {
        return estado != null && estado.esTerminal();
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

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public Integer getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(Integer cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public BigDecimal getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(BigDecimal tarifaBase) {
        this.tarifaBase = tarifaBase;
    }

    public BigDecimal getDescuentoVolumen() {
        return descuentoVolumen;
    }

    public void setDescuentoVolumen(BigDecimal descuentoVolumen) {
        this.descuentoVolumen = descuentoVolumen;
    }

    public BigDecimal getDescuentoCorporativo() {
        return descuentoCorporativo;
    }

    public void setDescuentoCorporativo(BigDecimal descuentoCorporativo) {
        this.descuentoCorporativo = descuentoCorporativo;
    }

    public BigDecimal getRecargoUrgencia() {
        return recargoUrgencia;
    }

    public void setRecargoUrgencia(BigDecimal recargoUrgencia) {
        this.recargoUrgencia = recargoUrgencia;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(BigDecimal costoTotal) {
        this.costoTotal = costoTotal;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
