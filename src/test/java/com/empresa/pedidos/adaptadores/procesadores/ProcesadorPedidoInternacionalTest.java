package com.empresa.pedidos.adaptadores.procesadores;

import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Prueba unitaria — Strategy internacional. */
class ProcesadorPedidoInternacionalTest {

    private ProcesadorPedidoInternacional procesador;

    @BeforeEach
    void setUp() {
        procesador = new ProcesadorPedidoInternacional();
    }

    @Test
    void getTipo_debeRetornarInternacional() {
        assertThat(procesador.getTipo()).isEqualTo(TipoPedido.INTERNACIONAL);
    }

    @Test
    void procesar_debeAplicarRecargoDel50PorCientoMasTarifaFija() {
        Pedido pedido = new Pedido(TipoPedido.INTERNACIONAL, 100.0);

        procesador.procesar(pedido);

        assertThat(pedido.getCosto()).isCloseTo(175.0, within(0.001));
        assertThat(pedido.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
    }
}
