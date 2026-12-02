package com.proyecto.tienda_online.controller;

import com.proyecto.tienda_online.dto.CarritoDto;
import com.proyecto.tienda_online.dto.LineaCarritoCrearDto;
import com.proyecto.tienda_online.service.CarritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    // Metodo get para ver el carrito
    @GetMapping
    public ResponseEntity<CarritoDto> verCarrito() {
        return ResponseEntity.ok(carritoService.obtenerCarritoActual());
    }

    // Añadir producto
    @PostMapping("/lineas")
    public ResponseEntity<CarritoDto> agregarLinea(@RequestBody LineaCarritoCrearDto dto) {
        return ResponseEntity.ok(carritoService.agregarLinea(dto));
    }

    // Modificar
    @PutMapping("/lineas/{productoId}")
    public ResponseEntity<CarritoDto> modificarLinea(@PathVariable Long productoId, @RequestBody LineaCarritoCrearDto dto){
        return ResponseEntity.ok(carritoService.modificarCantidadLinea(productoId, dto));
    }

    // Eliminar producto
    @DeleteMapping("/lineas/{productoId}")
    public ResponseEntity<Void> eliminarLinea(@PathVariable Long productoId) {
        carritoService.eliminarLinea(productoId);
        return ResponseEntity.noContent().build();
    }

    // Eliminar
    @DeleteMapping
    public ResponseEntity<Void> vaciarCarrito() {
        carritoService.vaciarCarrito();
        return ResponseEntity.noContent().build();
    }

}
