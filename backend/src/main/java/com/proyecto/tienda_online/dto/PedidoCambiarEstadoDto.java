package com.proyecto.tienda_online.dto;

import com.proyecto.tienda_online.model.EstadoPedido;

public class PedidoCambiarEstadoDto {
    private EstadoPedido estadoPedido;

    public PedidoCambiarEstadoDto() {
    }

    public PedidoCambiarEstadoDto(EstadoPedido estadoPedido) {
        this.estadoPedido = estadoPedido;
    }

    public EstadoPedido getEstadoPedido() {
        return estadoPedido;
    }

    public void setEstadoPedido(EstadoPedido estadoPedido) {
        this.estadoPedido = estadoPedido;
    }
}
