package com.empresa.pedidos.infraestructura.notificaciones;

import com.empresa.pedidos.dominio.eventos.PedidoProcesadoEvent;
import com.empresa.pedidos.dominio.puertos.ServicioNotificacion;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Observer — listener de email: reacciona al evento PedidoProcesadoEvent. */
@Component
public class NotificacionEmail implements ServicioNotificacion {

    @EventListener
    @Override
    public void notificar(PedidoProcesadoEvent evento) {
        System.out.println("Email enviado para pedido: " + evento.pedido().getId());
    }
}
