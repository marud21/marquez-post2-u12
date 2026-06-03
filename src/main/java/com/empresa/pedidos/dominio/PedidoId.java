package com.empresa.pedidos.dominio;

/** Value Object que envuelve el identificador de un Pedido. */
public record PedidoId(Long valor) {

    public PedidoId {
        if (valor == null || valor <= 0) {
            throw new IllegalArgumentException("El id del pedido debe ser un valor positivo");
        }
    }
}
