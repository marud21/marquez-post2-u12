package com.empresa.pedidos.infraestructura.persistencia;

import com.empresa.pedidos.dominio.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio Spring Data JPA para la entidad Pedido. */
interface PedidoJpaRepository extends JpaRepository<Pedido, Long> {}
