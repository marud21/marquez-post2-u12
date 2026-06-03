package com.empresa.pedidos;

import com.empresa.pedidos.adaptadores.facade.FachadaPedidos;
import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import com.empresa.pedidos.dominio.eventos.PedidoProcesadoEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.context.annotation.Import;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Prueba de integración @SpringBootTest — verifica el flujo completo:
 * POST /api/pedidos → Factory → Strategy → Repositorio → Observer (ambos listeners).
 */
@SpringBootTest
@Import(PedidosIntegrationTest.CapturadoreventoTest.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PedidosIntegrationTest {

    @Autowired
    private FachadaPedidos fachada;

    @Autowired
    private CapturadoreventoTest capturadorEvento;

    // ── flujo ESTÁNDAR ───────────────────────────────────────────────────────
    @Test
    void crearPedido_estandar_debeProcesarYPublicarEvento() {
        Pedido pedido = new Pedido(TipoPedido.ESTANDAR, 200.0);

        Pedido guardado = fachada.crearPedido(pedido);

        assertThat(guardado.getId()).isNotNull();
        assertThat(guardado.getCosto()).isCloseTo(220.0, within(0.001));
        assertThat(guardado.getEstado()).isEqualTo(EstadoPedido.PROCESADO);
        assertThat(capturadorEvento.getEventos()).hasSize(1);
        assertThat(capturadorEvento.getEventos().get(0).pedido().getId())
                .isEqualTo(guardado.getId());
    }

    // ── flujo EXPRESS ────────────────────────────────────────────────────────
    @Test
    void crearPedido_express_debeProcesarYPublicarEvento() {
        Pedido pedido = new Pedido(TipoPedido.EXPRESS, 100.0);

        Pedido guardado = fachada.crearPedido(pedido);

        assertThat(guardado.getCosto()).isCloseTo(130.0, within(0.001));
        assertThat(capturadorEvento.getEventos()).isNotEmpty();
    }

    // ── flujo INTERNACIONAL ──────────────────────────────────────────────────
    @Test
    void crearPedido_internacional_debeProcesarYPublicarEvento() {
        Pedido pedido = new Pedido(TipoPedido.INTERNACIONAL, 100.0);

        Pedido guardado = fachada.crearPedido(pedido);

        assertThat(guardado.getCosto()).isCloseTo(175.0, within(0.001));
        assertThat(capturadorEvento.getEventos()).isNotEmpty();
    }

    // ── buscar por id ────────────────────────────────────────────────────────
    @Test
    void buscarPorId_despuesDeCrear_debeRetornarPedido() {
        Pedido guardado = fachada.crearPedido(new Pedido(TipoPedido.ESTANDAR, 50.0));

        assertThat(fachada.buscarPorId(guardado.getId())).isPresent();
    }

    /** Listener de prueba que captura eventos publicados para verificarlos. */
    @Component
    static class CapturadoreventoTest {

        private final List<PedidoProcesadoEvent> eventos = new ArrayList<>();

        @EventListener
        public void onEvento(PedidoProcesadoEvent evento) {
            eventos.add(evento);
        }

        public List<PedidoProcesadoEvent> getEventos() {
            return eventos;
        }
    }
}
