package com.proyecto.tienda_online.dto;

public class PedidoConfirmarDto {
    private String direccionEnvio;

    public PedidoConfirmarDto() {
    }

    public PedidoConfirmarDto(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }
}
