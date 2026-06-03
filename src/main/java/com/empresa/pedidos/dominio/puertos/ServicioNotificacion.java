package com.empresa.pedidos.dominio.puertos;

import com.empresa.pedidos.dominio.eventos.PedidoProcesadoEvent;

/**
 * Puerto de notificación (Observer): los listeners implementan esta interfaz
 * para reaccionar al evento PedidoProcesadoEvent.
 */
public interface ServicioNotificacion {

    void notificar(PedidoProcesadoEvent evento);
}
