package com.empresa.pedidos.adaptadores.procesadores;

import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Prueba unitaria — Strategy estándar. */
class ProcesadorPedidoEstandarTest {

    private ProcesadorPedidoEstandar procesador;

    @BeforeEach
    void setUp() {
        procesador = new ProcesadorPedidoEstandar();
    }

    @Test
    void getTipo_debeRetornarEstandar() {
        assertThat(procesador.getTipo()).isEqualTo(TipoPedido.ESTANDAR);
    }

    @Test
    void procesar_debeAplicarRecargoDel10PorCiento() {
        Pedido pedido = new Pedido(TipoPedido.ESTANDAR, 100.0);

        procesador.procesar(pedido);

        assertThat(pedido.getCosto()).isCloseTo(110.0, within(0.001));
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }
}
