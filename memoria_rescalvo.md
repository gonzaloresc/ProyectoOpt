# Memoria Gonzalo Rescalvo
A continuación voy a explicar las decisiones tomadas en este proyecto

## Creación de modelos
### Componente
Este es el modelo principal ya que es en el que lo basamos todo, creo los campos que pide la actividad:
id, sku, nombre, descripcion, precio, stock, imagenUrl, activo, destacado, fechaAlta y uso SeccionHardware para crear categoria.
### SeccionHardware
Este modelo es muy simple pero muy importante por que son las categorías, los campos creados son:
id, nombre y descripcion.
### Usuario
Este modelo está pensado para los datos de cualquier usuario, estos son los campos:
id, uid, email, nombre, direcciónEnvio, rol, fechaAlta.
### LineaCarrito
Este modelo es parte de lo que aparecerá en Carrito, en este caso es para cada línea que incluye el carrito, campos:
componente y cantidad.
### Carrito
Carrito, guarda un nombre de usuario y una lista de lineaCarrito, aquí puedes ver los campos:
usuario y lineas. (lineas es una lista)
### LineaPedido
Al igual que la linea del carrito guarda informacion de cada artículo campos:
componente, nombreComponente, precioUnitario, cantidad, subTotal.
### Pedido
A parte de todos sus métodos tambien tiene una lista en la que almacena varias LineaPedido
id, codigo, usuario, fecha, estado, direccionEnvio, subtotal, gastosEnvio, total y lines (que es una lista).

## Tipos enumerados
### La actividad en varias partes pedia el uso de distintos tipos enumerados:
Para los primeros apartados se necesitaban los tipos enumerados "EstadoPedido"(Este tiene un método para cambiar el estado que se pide más adelante) y "Rol".
Para el apartado 5 se necesita crear dos Enum más que son "Orden" y "Dirección".





