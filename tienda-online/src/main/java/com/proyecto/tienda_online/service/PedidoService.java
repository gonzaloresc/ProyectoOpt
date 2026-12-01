package com.proyecto.tienda_online.service;

import com.proyecto.tienda_online.dto.LineaPedidoDto;
import com.proyecto.tienda_online.dto.PedidoConfirmarDto;
import com.proyecto.tienda_online.dto.PedidoDto;
import com.proyecto.tienda_online.exception.PedidoNoEncontradoException;
import com.proyecto.tienda_online.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

@Service
public class PedidoService {

    @Autowired
    ComponenteService componenteService;

    @Autowired
    UsuarioActualService usuarioActualService;

    private final ArrayList<Pedido> pedidos = new ArrayList<>();

    /* TODO
    public PedidoDto confirmarPedido(PedidoConfirmarDto pedidoConfirmarDto){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();

    }

     */

    public ArrayList<PedidoDto> mostrarPedidos(EstadoPedido estadoPedido){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();
        ArrayList<Pedido> pedidosUsuario = new ArrayList<>();
        for (Pedido pedido : pedidos){
            if (pedido.getUsuario().getId().equals(usuario.getId())){
                pedidosUsuario.add(pedido);
            }
        }
        return parsearListaADto(pedidosUsuario);

    }

    public PedidoDto mostrardetallesPedido(Long id){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();
        for (Pedido pedido : pedidos){
            if (pedido.getUsuario().getId().equals(id) && pedido.getUsuario().getId().equals(usuario.getId())){
                return parsearPedidoADto(pedido);
            }
        }
        throw new PedidoNoEncontradoException("No se ha encontrado un pedido con id " + id);
    }

    public PedidoDto cancelarPedido(Long id){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();
        Pedido pedidoACancelar = null;

        for (Pedido pedido : pedidos){
            if (pedido.getUsuario().getId().equals(id) && pedido.getUsuario().getId().equals(usuario.getId())){
                pedidoACancelar = pedido;
            }
        }
        if (pedidoACancelar.getEstado().puedeCambiarA(EstadoPedido.CANCELADO)){
            pedidoACancelar.setEstado(EstadoPedido.CANCELADO);
        }
        return parsearPedidoADto(pedidoACancelar);
    }

    public ArrayList<PedidoDto> mostrarPedidosAdmin(EstadoPedido estado, LocalDate desde, LocalDate hasta, String email){
        LocalDateTime fechaDesde = (desde != null) ? desde.atStartOfDay() : null;  // Usar la hora del principio del día (00:00)
        LocalDateTime fechaHasta = (hasta != null) ? hasta.atTime(LocalTime.MAX) : null; // Usar la hora del final del día (23:59)
        String emailNormalizado = (email != null && !email.isBlank())
                ? email.trim().toLowerCase() : null;

        ArrayList<PedidoDto> pedidoDtos = new ArrayList<>();

        for (Pedido pedido : pedidos) {
            if (estado != null && pedido.getEstado() != estado) {
                continue;
            }
            if (fechaDesde != null && (pedido.getFecha() == null || pedido.getFecha().isBefore(fechaDesde))) {
                continue;
            }
            if (fechaHasta != null && (pedido.getFecha() == null || pedido.getFecha().isAfter(fechaHasta))) {
                continue;
            }
            if (emailNormalizado != null) {
                if (!pedido.getUsuario().getEmail().contains(emailNormalizado)) {
                    continue;
                }
            }
            pedidoDtos.add(parsearPedidoADto(pedido));
        }
        return pedidoDtos;
    }

    public PedidoDto parsearPedidoADto(Pedido pedido){
        PedidoDto pedidoDto = new PedidoDto(
                pedido.getId(),
                pedido.getCodigo(),
                pedido.getUsuario().getId(),
                pedido.getUsuario().getEmail(),
                pedido.getFecha(),
                pedido.getEstado(),
                pedido.getDireccionEnvio(),
                pedido.getSubtotal(),
                pedido.getGastosEnvio(),
                pedido.getTotal(),
                parsearListaLineasADto(pedido.getLineas())
        );

        return pedidoDto;
    }

    public LineaPedidoDto parsearLineaPedidoADto(LineaPedido lineaPedido){
        LineaPedidoDto lineaPedidoDto = new LineaPedidoDto(
                lineaPedido.getComponente().getId(),
                lineaPedido.getNombreComponente(),
                lineaPedido.getPrecioUnitario(),
                lineaPedido.getCantidad(),
                lineaPedido.getSubtotal()
        );
        return lineaPedidoDto;
    }

    public ArrayList<PedidoDto> parsearListaADto(ArrayList<Pedido> listaPedidos){
        ArrayList<PedidoDto> pedidoDtos = new ArrayList<>();
        for (Pedido pedido : listaPedidos){
            pedidoDtos.add(parsearPedidoADto(pedido));
        }
        return pedidoDtos;
    }

    public ArrayList<LineaPedidoDto> parsearListaLineasADto(ArrayList<LineaPedido> listaPedidos){
        ArrayList<LineaPedidoDto> lineasPedidoDto = new ArrayList<>();
        for (LineaPedido lineaPedido : listaPedidos){
            lineasPedidoDto.add(parsearLineaPedidoADto(lineaPedido));
        }
        return lineasPedidoDto;
    }
}
