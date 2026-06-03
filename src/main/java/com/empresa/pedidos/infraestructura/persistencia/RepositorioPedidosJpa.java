package com.empresa.pedidos.infraestructura.persistencia;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.PedidoId;
import com.empresa.pedidos.dominio.puertos.RepositorioPedidos;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Adaptador de infraestructura: implementa el puerto RepositorioPedidos usando JPA. */
@Repository
public class RepositorioPedidosJpa implements RepositorioPedidos {

    private final PedidoJpaRepository jpaRepository;

    public RepositorioPedidosJpa(PedidoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        return jpaRepository.save(pedido);
    }

    @Override
    public Optional<Pedido> buscarPorId(PedidoId id) {
        return jpaRepository.findById(id.valor());
    }
}
