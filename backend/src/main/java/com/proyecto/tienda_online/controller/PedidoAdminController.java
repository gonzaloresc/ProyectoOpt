package com.proyecto.tienda_online.controller;

import com.proyecto.tienda_online.dto.PedidoCambiarEstadoDto;
import com.proyecto.tienda_online.dto.PedidoDto;
import com.proyecto.tienda_online.model.EstadoPedido;
import com.proyecto.tienda_online.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/admin/pedidos")
public class PedidoAdminController {

    @Autowired
    PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<ArrayList<PedidoDto>> mostrarTodosLosPedidos(@RequestParam(required = false) EstadoPedido estado,
                                                       @RequestParam(required = false)  LocalDate desde,  // YYYY-MM-DD
                                                       @RequestParam(required = false)  LocalDate hasta,  // YYYY-MM-DD
                                                       @RequestParam(required = false) String email) {
        ArrayList<PedidoDto> pedidos = pedidoService.mostrarPedidosAdmin(estado, desde, hasta, email);
        return ResponseEntity.ok(pedidos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDto> mostrarDetallesPedido(@PathVariable Long id){
        PedidoDto pedidoDto = pedidoService.mostrarDetallesPedidoAdmin(id);
        return ResponseEntity.ok(pedidoDto);
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<PedidoDto> cambiarEstadoPedido(@PathVariable Long id, @RequestBody PedidoCambiarEstadoDto pedidoCambiarEstadoDto){
        PedidoDto pedidoDto = pedidoService.cambiarEstadoPedidoAdmin(id, pedidoCambiarEstadoDto);
        return ResponseEntity.ok(pedidoDto);
    }
}
