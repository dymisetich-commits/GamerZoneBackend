package cl.gamerzone.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boletas", uniqueConstraints = {
        @UniqueConstraint(name = "uk_boletas_num_boleta", columnNames = "num_boleta")
})
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "num_boleta", nullable = false)
    private Long numBoleta;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDateTime fechaEmision;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoBoleta estado = EstadoBoleta.EMITIDA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "cliente_nombre", nullable = false, length = 120)
    private String clienteNombre;

    @Column(name = "cliente_email", nullable = false, length = 160)
    private String clienteEmail;

    @Column(name = "cliente_rut", nullable = false, length = 20)
    private String clienteRut;

    @Column(name = "direccion_entrega", length = 255)
    private String direccionEntrega;

    @Column(name = "region_entrega", length = 120)
    private String regionEntrega;

    @Column(name = "provincia_entrega", length = 120)
    private String provinciaEntrega;

    @Column(name = "comuna_entrega", length = 120)
    private String comunaEntrega;

    @Column(name = "monto_neto", nullable = false)
    private Integer montoNeto;

    @Column(name = "monto_iva", nullable = false)
    private Integer montoIva;

    @Column(nullable = false)
    private Integer total;

    @Column(name = "fecha_devolucion")
    private LocalDateTime fechaDevolucion;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleBoleta> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleBoleta detalle) {
        detalles.add(detalle);
        detalle.setBoleta(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getNumBoleta() {
        return numBoleta;
    }

    public void setNumBoleta(Long numBoleta) {
        this.numBoleta = numBoleta;
    }

    public LocalDateTime getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDateTime fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public EstadoBoleta getEstado() {
        return estado;
    }

    public void setEstado(EstadoBoleta estado) {
        this.estado = estado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public String getClienteRut() {
        return clienteRut;
    }

    public void setClienteRut(String clienteRut) {
        this.clienteRut = clienteRut;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public String getRegionEntrega() {
        return regionEntrega;
    }

    public void setRegionEntrega(String regionEntrega) {
        this.regionEntrega = regionEntrega;
    }

    public String getProvinciaEntrega() {
        return provinciaEntrega;
    }

    public void setProvinciaEntrega(String provinciaEntrega) {
        this.provinciaEntrega = provinciaEntrega;
    }

    public String getComunaEntrega() {
        return comunaEntrega;
    }

    public void setComunaEntrega(String comunaEntrega) {
        this.comunaEntrega = comunaEntrega;
    }

    public Integer getMontoNeto() {
        return montoNeto;
    }

    public void setMontoNeto(Integer montoNeto) {
        this.montoNeto = montoNeto;
    }

    public Integer getMontoIva() {
        return montoIva;
    }

    public void setMontoIva(Integer montoIva) {
        this.montoIva = montoIva;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public LocalDateTime getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDateTime fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public List<DetalleBoleta> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleBoleta> detalles) {
        this.detalles = detalles;
    }
}
