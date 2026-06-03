package com.empresa.pedidos.dominio.puertos;

import com.empresa.pedidos.dominio.Pedido;
import com.empresa.pedidos.dominio.TipoPedido;

/**
 * Puerto / Strategy: define el algoritmo de cálculo y procesamiento
 * para cada tipo de pedido.
 */
public interface ProcesadorPedido {

    TipoPedido getTipo();

    void procesar(Pedido pedido);
}
