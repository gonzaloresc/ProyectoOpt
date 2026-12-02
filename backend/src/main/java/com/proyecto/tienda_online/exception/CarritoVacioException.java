package com.proyecto.tienda_online.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class CarritoVacioException extends ResponseStatusException {
    public CarritoVacioException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
