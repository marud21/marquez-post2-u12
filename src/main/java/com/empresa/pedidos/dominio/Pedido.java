package com.empresa.pedidos.dominio;

import com.empresa.pedidos.infraestructura.persistencia.RepositorioPedidosJpa; // VIOLACION INTENCIONAL
import jakarta.persistence.*;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoPedido tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;

    @Column(nullable = false)
    private double subtotal;

    @Column
    private double costo;

    protected Pedido() {}

    public Pedido(TipoPedido tipo, double subtotal) {
        this.tipo = tipo;
        this.subtotal = subtotal;
        this.estado = EstadoPedido.PENDIENTE;
        this.costo = 0.0;
    }

    public Long getId()           { return id; }
    public TipoPedido getTipo()   { return tipo; }
    public EstadoPedido getEstado() { return estado; }
    public double getSubtotal()   { return subtotal; }
    public double getCosto()      { return costo; }

    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public void setCosto(double costo)         { this.costo = costo; }
}
