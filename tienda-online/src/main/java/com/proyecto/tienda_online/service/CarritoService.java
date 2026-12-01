package com.proyecto.tienda_online.service;


import com.proyecto.tienda_online.dto.CarritoDto;
import com.proyecto.tienda_online.dto.LineaCarritoCrearDto;
import com.proyecto.tienda_online.dto.LineaCarritoDto;
import com.proyecto.tienda_online.exception.CarritoInvalidoException;
import com.proyecto.tienda_online.exception.LineaCarritoNoEncontradaException;
import com.proyecto.tienda_online.model.Carrito;
import com.proyecto.tienda_online.model.Componente;
import com.proyecto.tienda_online.model.LineaCarrito;
import com.proyecto.tienda_online.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
public class CarritoService {

    @Autowired
    private UsuarioActualService usuarioActualService;
    // Cojo el servicio de usuarios (lo usaré para quien está haciendo la petición)

    @Autowired
    private ComponenteService componenteService;
    // Conecto con el servicio de componentes para ver los precios, stock...

    // Coger valores del application.properties INVESTIGACIÓN
    @Value("${tienda.carrito.max-unidades-por-producto}")
    private int maxUnidadesPorProducto;

    @Value("${tienda.envio.coste}")
    private BigDecimal costeEnvio;

    @Value("${tienda.envio.gratis-desde}")
    private BigDecimal envioGratisDesde;

    // IMPORTANTE
    // IMPORTANTE
    // IMPORTANTE
    // Carritos de distintos usuarios
    private final ArrayList<Carrito> carritos = new ArrayList<>();


    // Metodos para el controller

    // Obtener carrito
    public CarritoDto obtenerCarritoActual() {
        Carrito carrito = obtCrearCarritoActual();
        return parsearADto(carrito);
    }

    // Añadiur una linea al carrito
    public CarritoDto agregarLinea(LineaCarritoCrearDto dto) {

        // Comprobaciones
        if (dto == null || dto.getProductoId() == null) {
            throw new CarritoInvalidoException("Tienes que seleccionar un producto");
        }
        if (dto.getCantidad() == null || dto.getCantidad() < 1) {
            throw new CarritoInvalidoException("La cantidad minima es 1");
        }

        // Coger carro
        Carrito carrito = obtCrearCarritoActual();

        // Coger el producto
        Componente componente = componenteService.obtenerComponenteOriginalPorId(dto.getProductoId());

        // Comprobar que el producto sigue activo
        if (componente.getActivo() == false) {
            throw new CarritoInvalidoException("No se puede añadir un producto retirado");
        }

        // Si ya tenia la linea, se añade a esta variable
        LineaCarrito lExiste = buscarLinea(carrito, dto.getProductoId());
        // Y si si tiene el producto se suma
        int cantidadTotal = dto.getCantidad();
        if (lExiste != null){
            cantidadTotal = lExiste.getCantidad() + dto.getCantidad();
        }

        // Uso este método para comprobar las cantidades
        validar(componente, cantidadTotal);

        if (lExiste != null) {
            // Ya existia la linea
            lExiste.setCantidad(cantidadTotal);
        } else {
            // Si no existia
            carrito.getLineas().add(new LineaCarrito(componente, cantidadTotal));
        }

        return parsearADto(carrito);

    }

    // Modificar una linea
    public CarritoDto modificarCantidadLinea(Long productoId, LineaCarritoCrearDto dto) {

        if (dto == null || dto.getCantidad() == null || dto.getCantidad() < 1) {
            throw new CarritoInvalidoException("La cantidad minima es 1");
        }

        Carrito carrito = obtCrearCarritoActual();
        LineaCarrito linea = buscarLinea(carrito, productoId);

        if (linea == null) {
            throw new LineaCarritoNoEncontradaException("El producto con id: "+productoId+" no está en el carrito");
        }

        // Comprobar producto activo
        Componente componente = linea.getComponente();
        if (componente.getActivo() == false) {
            throw new CarritoInvalidoException("Este producto no está disponible");
        }

        // Comprobar que la cantidad no se pasa de los limites
        validar(componente, dto.getCantidad());

        // Cambiar cantidad
        linea.setCantidad(dto.getCantidad());

        return parsearADto(carrito);

    }

    // Eliminar una linea
    public void eliminarLinea(Long productoId) {
        Carrito carrito = obtCrearCarritoActual();
        LineaCarrito linea = buscarLinea(carrito, productoId);

        // Si lo que quiere borrar no está en su carrito, error
        if (linea == null) {
            throw new LineaCarritoNoEncontradaException("El producto "+productoId+" no está en tu carrito");
        }

        // Eliminamos linea
        carrito.getLineas().remove(linea);
    }

    // Vaciar el carrito
    public void vaciarCarrito() {
        Carrito carrito = obtCrearCarritoActual();
        carrito.getLineas().clear();
    }


    // Herramientas

    // Método para obtener o crear un carrito
    public Carrito obtCrearCarritoActual(){
        Usuario usuarioActual = usuarioActualService.obtenerUsuarioActualOriginal();

        for (Carrito c : carritos){
            if (c.getUsuario().getId().equals(usuarioActual.getId())){
                return c;
            }
        }

        // Si no tenia carrito (no sale en el bucle)
        Carrito nuevoCarrito = new Carrito(usuarioActual, new ArrayList<>());
        carritos.add(nuevoCarrito);
        return nuevoCarrito;
    }

    // Método para buscar una linea especifica
    private LineaCarrito buscarLinea(Carrito carrito, Long productoId) {
        for (LineaCarrito l : carrito.getLineas()) {
            if (l.getComponente().getId().equals(productoId)){
                return l;
            }
        }
        return null;
    }

    // Método para ver que hay suficiente cantidad en la tienda y que no se supere la cantidad maxima permitida
    private void validar(Componente componente, int cantidad) {
        if (cantidad > componente.getStock()) {
            throw new CarritoInvalidoException("No hay stock suficiente, stock: "+componente.getStock());
        }
        if (cantidad > maxUnidadesPorProducto) {
            throw new CarritoInvalidoException("No se puede coger mas de "+maxUnidadesPorProducto+" unidades de este componente");
        }
    }

    // Convertir a Dto:
    public CarritoDto parsearADto(Carrito carrito){
        ArrayList<LineaCarritoDto> lineaCarritoDtos = new ArrayList<>();
        ArrayList<String> avisos = new ArrayList<>();

        int numeroArticulos = 0;
        BigDecimal subtotal = BigDecimal.ZERO; // Investigación, se crea con ZERO en vez de poner directamente 0

        // Hay que recorrer las líneas para ver los productos del carrito seleccionado
        for(LineaCarrito l : carrito.getLineas()){
            Componente c = l.getComponente();

            // Ahora hay que sacar lo que vale cada linea, osea el precio multiplicado por la cantidad
            BigDecimal subtotalLinea = c.getPrecio().multiply(BigDecimal.valueOf(l.getCantidad()));
            // Investigación, para multiplicar con bigDecimal hay que usar el método ".multiply"

            // Se suma cada resultado de las líneas al subtotal del carrito
            subtotal = subtotal.add(subtotalLinea);

            numeroArticulos += l.getCantidad();

            // Alomejor ya no hay unidades es un componente disponible, estos bloques son para revisarlo
            if (c.getActivo() == false){
                avisos.add("El componente "+c.getNombre()+" ha sido retirado.");
            } else if (c.getStock() <= 0){
                avisos.add("No quedan unidades de "+c.getNombre());
            } else if (l.getCantidad() > c.getStock()){
                avisos.add("No hay productos suficientes, quieres "+l.getCantidad()+" y quedan disponibles "+ c.getStock());
            }

            lineaCarritoDtos.add(new LineaCarritoDto(
                    c.getId(),
                    c.getSku(),
                    c.getNombre(),
                    c.getImagenUrl(),
                    c.getPrecio(),
                    l.getCantidad(),
                    subtotalLinea
            ));

        }

        // Gastos de envio

        BigDecimal gastosEnvio;
        BigDecimal faltaEnvioGratis;

        if (subtotal.compareTo(BigDecimal.ZERO)== 0){
            gastosEnvio = BigDecimal.ZERO; // Si está a 0 no tiene nada por eso no tiene gastos de envio pero le falta el dinero que especificamos antes (en este caso 50) para que el envio sea gratis
            faltaEnvioGratis = envioGratisDesde;
        } else if (subtotal.compareTo(envioGratisDesde) >= 0) {
            // Si es mayor o igual a (en este caso 50) si hay envio gratis
            gastosEnvio = BigDecimal.ZERO;
            faltaEnvioGratis = BigDecimal.ZERO;
        } else {
            // Si no llega hay que decir cuanto le falta para llegar (método subtract)
            gastosEnvio = costeEnvio;
            faltaEnvioGratis = envioGratisDesde.subtract(subtotal);
        }

        BigDecimal total = subtotal.add(gastosEnvio); // Se le añaden los gastos de envio

        return new CarritoDto(
                lineaCarritoDtos,
                numeroArticulos,
                subtotal,
                gastosEnvio,
                total,
                faltaEnvioGratis,
                avisos
        );

    }



}
