
package com.cafecontrol.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private int id;
    private Usuario usuario;
    private List<PedidoItem> detalles;

    public Pedido(int id, Usuario usuario) {

        if (usuario == null || !usuario.isActivo()) {
            throw new IllegalArgumentException(
                    "El pedido necesita un usuario activo."
            );
        }

        this.id = id;
        this.usuario = usuario;
        this.detalles = new ArrayList<>();
    }

    public void agregarProducto(Producto producto, int cantidad) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un producto."
            );
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        if (detalles.stream().anyMatch(
                detalle -> detalle.getProducto().getId()
                        == producto.getId())) {

            throw new IllegalArgumentException(
                    "Este producto ya está en el pedido. "
                    + "Modifique su cantidad en lugar de agregarlo otra vez."
            );
        }

        detalles.add(new PedidoItem(producto, cantidad));
    }

    public void modificarCantidad(int idProducto, int nuevaCantidad) {

        if (nuevaCantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }

        for (int i = 0; i < detalles.size(); i++) {

            PedidoItem detalle = detalles.get(i);

            if (detalle.getProducto().getId() == idProducto) {

                detalles.set(
                        i,
                        new PedidoItem(
                                detalle.getProducto(),
                                nuevaCantidad
                        )
                );

                return;
            }
        }

        throw new IllegalArgumentException(
                "El producto no se encuentra en el pedido."
        );
    }

    public void quitarProducto(int idProducto) {

        boolean eliminado = detalles.removeIf(
                detalle -> detalle.getProducto().getId() == idProducto
        );

        if (!eliminado) {
            throw new IllegalArgumentException(
                    "El producto no se encuentra en el pedido."
            );
        }
    }

    public BigDecimal calcularSubtotal() {

        BigDecimal subtotal = BigDecimal.ZERO;

        for (PedidoItem detalle : detalles) {
            subtotal = subtotal.add(detalle.calcularImporte());
        }

        return subtotal;
    }

    public int getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public List<PedidoItem> getDetalles() {
        return List.copyOf(detalles);
    }
}
