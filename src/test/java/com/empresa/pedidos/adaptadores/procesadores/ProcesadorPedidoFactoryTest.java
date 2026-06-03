package com.empresa.pedidos.adaptadores.procesadores;

import com.empresa.pedidos.adaptadores.factory.ProcesadorPedidoFactory;
import com.empresa.pedidos.dominio.TipoPedido;
import com.empresa.pedidos.dominio.puertos.ProcesadorPedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Prueba unitaria — Factory: verifica que cada tipo retorna la implementación correcta. */
class ProcesadorPedidoFactoryTest {

    private ProcesadorPedidoFactory factory;

    @BeforeEach
    void setUp() {
        List<ProcesadorPedido> procesadores = List.of(
                new ProcesadorPedidoEstandar(),
                new ProcesadorPedidoExpress(),
                new ProcesadorPedidoInternacional()
        );
        factory = new ProcesadorPedidoFactory(procesadores);
    }

    @Test
    void obtener_conTipoEstandar_debeRetornarProcesadorEstandar() {
        ProcesadorPedido procesador = factory.obtener(TipoPedido.ESTANDAR);
        assertThat(procesador).isInstanceOf(ProcesadorPedidoEstandar.class);
    }

    @Test
    void obtener_conTipoExpress_debeRetornarProcesadorExpress() {
        ProcesadorPedido procesador = factory.obtener(TipoPedido.EXPRESS);
        assertThat(procesador).isInstanceOf(ProcesadorPedidoExpress.class);
    }

    @Test
    void obtener_conTipoInternacional_debeRetornarProcesadorInternacional() {
        ProcesadorPedido procesador = factory.obtener(TipoPedido.INTERNACIONAL);
        assertThat(procesador).isInstanceOf(ProcesadorPedidoInternacional.class);
    }

    @Test
    void obtener_conTipoNulo_debeLanzarExcepcion() {
        assertThatThrownBy(() -> factory.obtener(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
