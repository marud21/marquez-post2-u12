package com.empresa.pedidos.dominio.puertos;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.PedidoId;

import java.util.Optional;

/** Puerto de salida: contrato de persistencia de pedidos (Hexagonal Architecture). */
public interface RepositorioPedidos {

    Pedido guardar(Pedido pedido);

    Optional<Pedido> buscarPorId(PedidoId id);
}
