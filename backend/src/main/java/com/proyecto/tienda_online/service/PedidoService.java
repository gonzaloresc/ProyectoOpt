package com.proyecto.tienda_online.service;

import com.proyecto.tienda_online.dto.*;
import com.proyecto.tienda_online.exception.CambioEstadoNoPermitidoException;
import com.proyecto.tienda_online.exception.CarritoVacioException;
import com.proyecto.tienda_online.exception.DireccionEnvioVaciaException;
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
    CarritoService carritoService;

    @Autowired
    UsuarioActualService usuarioActualService;

    @Autowired
    ComponenteService componenteService;

    private long siguienteId = 0;
    private final ArrayList<Pedido> pedidos = new ArrayList<>();


    public PedidoDto confirmarPedido(PedidoConfirmarDto pedidoConfirmarDto){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();
        String direccionEnvio = (pedidoConfirmarDto != null) ? pedidoConfirmarDto.getDireccionEnvio() : null;


        if (direccionEnvio == null) {
            direccionEnvio = usuario.getDireccionEnvio();
            if (direccionEnvio == null) {
                throw new DireccionEnvioVaciaException("No existe ninguna direccion de envio asociada a tu cuenta o al cuerpo");
            }
        }

        CarritoDto carritoDto = carritoService.obtenerCarritoActual();

        if (carritoDto.getNumeroArticulos() == 0){
            throw new CarritoVacioException("El carrito está vacío");
        }
        for (LineaCarritoDto lineaCarrito : carritoDto.getLineas()){
            if (lineaCarrito.getCantidad() <= 0){
                throw new CarritoVacioException("No hay stock en la linea carrito " + lineaCarrito.getNombre());
            }
        }

        if (direccionEnvio == null){
            direccionEnvio= usuario.getDireccionEnvio();
            if (direccionEnvio == null){
                throw new DireccionEnvioVaciaException("No existe ninguna direccion de envio asociada a tu cuenta o al cuerpo");
            }
        }

        Pedido pedido = new Pedido(
                ++siguienteId,
                generarCodigo(),
                usuario,
                LocalDateTime.now(),
                EstadoPedido.PENDIENTE,
                direccionEnvio,
                carritoDto.getSubtotal(),
                carritoDto.getGastosEnvio(),
                carritoDto.getTotal(),
                obtenerLineasPedido(carritoDto.getLineas())
        );

        pedidos.add(pedido);

        // Vaciamos el carrito al terminar
        carritoService.vaciarCarrito();

        // Restamos stock de los productos, multiplicamos por -1 para restar stock en vez de sumarlo
        for (LineaPedido lineaPedido : pedido.getLineas()) {
            componenteService.modificarStockPorCantidad(lineaPedido.getIdComponente(), lineaPedido.getCantidad() * -1);
        }

        return parsearPedidoADto(pedido);
    }

    public ArrayList<PedidoDto> mostrarPedidos(EstadoPedido estadoPedido){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();
        ArrayList<Pedido> pedidosUsuario = new ArrayList<>();
        for (Pedido pedido : pedidos){
            if (!pedido.getUsuario().getId().equals(usuario.getId())){
                continue;
            }
            if (estadoPedido != null && pedido.getEstado() != estadoPedido) {
                continue;
            }
            pedidosUsuario.add(pedido);
        }
        return parsearListaADto(pedidosUsuario);
    }

    public PedidoDto mostrarDetallesPedido(Long id){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();
        for (Pedido pedido : pedidos){
            if (pedido.getId().equals(id) && pedido.getUsuario().getId().equals(usuario.getId())){
                return parsearPedidoADto(pedido);
            }
        }
        throw new PedidoNoEncontradoException("No se ha encontrado un pedido con id " + id);
    }

    public PedidoDto cancelarPedido(Long id){
        Usuario usuario = usuarioActualService.obtenerUsuarioActualOriginal();

        Pedido pedidoACancelar = new Pedido();

        for (Pedido pedido : pedidos){
            if (pedido.getId().equals(id) && pedido.getUsuario().getId().equals(usuario.getId())){
                pedidoACancelar = pedido;
            }
        }
        if (pedidoACancelar.getEstado().puedeCambiarA(EstadoPedido.CANCELADO)){
            pedidoACancelar.setEstado(EstadoPedido.CANCELADO);

            // Reponemos el stock
            for (LineaPedido lineaPedido : pedidoACancelar.getLineas()) {
                componenteService.modificarStockPorCantidad(lineaPedido.getIdComponente(), lineaPedido.getCantidad());
            }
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

    public PedidoDto mostrarDetallesPedidoAdmin(Long id){
        for (Pedido pedido : pedidos){
            if (pedido.getId().equals(id)){
                return parsearPedidoADto(pedido);
            }
        }
        throw new PedidoNoEncontradoException("No se ha encontrado un pedido con id " + id);
    }

    public PedidoDto cambiarEstadoPedidoAdmin(Long id, PedidoCambiarEstadoDto pedidoCambiarEstadoDto){
        Pedido pedidoACambiarEstado = null;
        EstadoPedido estadoPedidoACambiar = pedidoCambiarEstadoDto.getEstadoPedido();

        for (Pedido pedido : pedidos){
            if (pedido.getId().equals(id)){
                pedidoACambiarEstado = pedido;
            }
        }

        EstadoPedido estadoPedido = pedidoACambiarEstado.getEstado();

        if (estadoPedido.puedeCambiarA(estadoPedidoACambiar)){
            pedidoACambiarEstado.setEstado(estadoPedidoACambiar);
        }
        else {
            throw new CambioEstadoNoPermitidoException("No se puede cambiar de estado " + estadoPedido + " a estado " + estadoPedidoACambiar);
        }
        return parsearPedidoADto(pedidoACambiarEstado);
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
                lineaPedido.getIdComponente(),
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

    public String generarCodigo(){
        String codigoNumero = String.format("%d04", siguienteId);
        int anioActual = LocalDate.now().getYear();
        return "PED-" + anioActual + "-" + codigoNumero;
    }

    public ArrayList<LineaPedido> obtenerLineasPedido(ArrayList<LineaCarritoDto> lineasCarritoDto){
        ArrayList<LineaPedido> lineasPedido = new ArrayList<>();
        for (LineaCarritoDto lineaCarrito : lineasCarritoDto){
            LineaPedido lineaPedido = new LineaPedido(
                    lineaCarrito.getProductoId(),
                    lineaCarrito.getNombre(),
                    lineaCarrito.getPrecioUnitario(),
                    lineaCarrito.getCantidad(),
                    lineaCarrito.getSubtotalLinea()
            );
            lineasPedido.add(lineaPedido);
        }
        return lineasPedido;
    }
}
