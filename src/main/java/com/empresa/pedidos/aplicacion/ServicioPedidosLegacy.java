package com.empresa.pedidos.aplicacion;

import com.empresa.pedidos.dominio.EstadoPedido;
import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;
import com.empresa.pedidos.dominio.puertos.RepositorioPedidos;

/**
 * PASO 1 — Punto de partida ANTES de refactorizar.
 *
 * Code smells identificados:
 * - Cyclomatic Complexity = 4 (cadena if/else por tipo de pedido)
 * - Cognitive Complexity = 6
 * - Acoplamiento directo a RepositorioPedidos Y al servicio de correo
 * - Lógica de negocio, persistencia y notificación mezcladas en un solo método
 *
 * Esta clase NO es gestionada por Spring (@Service omitido) porque es únicamente
 * una referencia histórica. La implementación activa usa FachadaPedidos.
 *
 * @deprecated Reemplazado por FachadaPedidos + patrones Strategy/Factory/Observer
 */
@Deprecated(since = "1.0.0", forRemoval = true)
public class ServicioPedidosLegacy {

    private final RepositorioPedidos repo;

    public ServicioPedidosLegacy(RepositorioPedidos repo) {
        this.repo = repo;
    }

    public void procesarPedido(Pedido pedido) {
        // Lógica mezclada: tipo, cálculo, persistencia y notificación
        if (pedido.getTipo() == TipoPedido.ESTANDAR) {
            pedido.setCosto(pedido.getSubtotal() * 1.1);
        } else if (pedido.getTipo() == TipoPedido.EXPRESS) {
            pedido.setCosto(pedido.getSubtotal() * 1.3);
        } else if (pedido.getTipo() == TipoPedido.INTERNACIONAL) {
            pedido.setCosto(pedido.getSubtotal() * 1.5 + 25.0);
        }
        pedido.setEstado(EstadoPedido.PROCESADO);
        repo.guardar(pedido);
        // Notificación acoplada directamente (en producción sería JavaMailSender)
        System.out.println("LEGACY: Enviar email para pedido " + pedido.getId());
    }
}
