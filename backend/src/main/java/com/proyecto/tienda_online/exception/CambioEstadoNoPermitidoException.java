package com.proyecto.tienda_online.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CambioEstadoNoPermitidoException extends ResponseStatusException {
    public CambioEstadoNoPermitidoException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
