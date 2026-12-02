package com.proyecto.tienda_online.controller;

import com.proyecto.tienda_online.dto.PedidoConfirmarDto;
import com.proyecto.tienda_online.dto.PedidoDto;
import com.proyecto.tienda_online.model.EstadoPedido;
import com.proyecto.tienda_online.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoDto> confirmarCarrito(@RequestBody(required = false) PedidoConfirmarDto pedidoConfirmarDto){
        PedidoDto pedidoDto = pedidoService.confirmarPedido(pedidoConfirmarDto);
        return ResponseEntity.ok(pedidoDto);
    }

    @GetMapping
    public ResponseEntity<ArrayList<PedidoDto>> misPedidos(@RequestParam(name = "estado", required = false) EstadoPedido estadoPedido){
        ArrayList<PedidoDto> pedidosDto = pedidoService.mostrarPedidos(estadoPedido);
        return ResponseEntity.ok(pedidosDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDto> mostrarPedido(@PathVariable Long id){
        PedidoDto pedidoDto = pedidoService.mostrarDetallesPedido(id);
        return ResponseEntity.ok(pedidoDto);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<PedidoDto> cancelarPedido(@PathVariable Long id){
        PedidoDto pedidoDto = pedidoService.cancelarPedido(id);
        return ResponseEntity.ok(pedidoDto);
    }


}
