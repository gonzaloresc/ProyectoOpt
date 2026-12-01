package com.proyecto.tienda_online.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PedidoNoEncontradoException extends ResponseStatusException {
    public PedidoNoEncontradoException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
