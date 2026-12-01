
package com.cafecontrol.modelo;

import java.math.BigDecimal;

public abstract class Producto {

    private int id;
    private String nombre;
    private BigDecimal precio;

    public Producto(int id, String nombre, BigDecimal precio) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }

        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }

        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public abstract String getTipo();

    @Override
    public String toString() {
        return nombre + " - $" + precio.toPlainString();
    }
}
