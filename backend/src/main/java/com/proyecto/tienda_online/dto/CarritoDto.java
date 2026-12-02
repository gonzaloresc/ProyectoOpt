package com.proyecto.tienda_online.dto;

import java.math.BigDecimal;
import java.util.ArrayList;

public class CarritoDto {

    // Aquí van las líneas que va a tener el carrito por dentro
    private ArrayList<LineaCarritoDto> lineas;
    private Integer numeroArticulos;
    private BigDecimal subtotal;
    private BigDecimal gastosEnvio;
    private BigDecimal total;
    private BigDecimal faltaEnvioGratis;
    private ArrayList<String> avisos;

    public CarritoDto() {}

    public CarritoDto(ArrayList<LineaCarritoDto> lineas, Integer numeroArticulos, BigDecimal subtotal, BigDecimal gastosEnvio, BigDecimal total, BigDecimal faltaEnvioGratis, ArrayList<String> avisos) {
        this.lineas = lineas;
        this.numeroArticulos = numeroArticulos;
        this.subtotal = subtotal;
        this.gastosEnvio = gastosEnvio;
        this.total = total;
        this.faltaEnvioGratis = faltaEnvioGratis;
        this.avisos = avisos;
    }

    public ArrayList<LineaCarritoDto> getLineas() {
        return lineas;
    }

    public void setLineas(ArrayList<LineaCarritoDto> lineas) {
        this.lineas = lineas;
    }

    public Integer getNumeroArticulos() {
        return numeroArticulos;
    }

    public void setNumeroArticulos(Integer numeroArticulos) {
        this.numeroArticulos = numeroArticulos;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getGastosEnvio() {
        return gastosEnvio;
    }

    public void setGastosEnvio(BigDecimal gastosEnvio) {
        this.gastosEnvio = gastosEnvio;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getFaltaEnvioGratis() {
        return faltaEnvioGratis;
    }

    public void setFaltaEnvioGratis(BigDecimal faltaEnvioGratis) {
        this.faltaEnvioGratis = faltaEnvioGratis;
    }

    public ArrayList<String> getAvisos() {
        return avisos;
    }

    public void setAvisos(ArrayList<String> avisos) {
        this.avisos = avisos;
    }
}
