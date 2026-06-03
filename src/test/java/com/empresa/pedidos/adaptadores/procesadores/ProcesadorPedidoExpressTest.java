package com.empresa.pedidos.adaptadores.procesadores;

import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Prueba unitaria — Strategy express. */
class ProcesadorPedidoExpressTest {

    private ProcesadorPedidoExpress procesador;

    @BeforeEach
    void setUp() {
        procesador = new ProcesadorPedidoExpress();
    }

    @Test
    void getTipo_debeRetornarExpress() {
        assertThat(procesador.getTipo()).isEqualTo(TipoPedido.EXPRESS);
    }

    @Test
    void procesar_debeAplicarRecargoDel30PorCiento() {
        Pedido pedido = new Pedido(TipoPedido.EXPRESS, 100.0);

        procesador.procesar(pedido);

        assertThat(pedido.getCosto()).isCloseTo(130.0, within(0.001));
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }
}
