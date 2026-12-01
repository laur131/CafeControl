package com.cafecontrol.modelo;

import java.math.BigDecimal;

public class PedidoItem {

    private Producto producto;
    private int cantidad;
    private BigDecimal precioUnitario;

    public PedidoItem(Producto producto, int cantidad) {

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

        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal calcularImporte() {
        return precioUnitario.multiply(
                BigDecimal.valueOf(cantidad)
        );
    }
}
