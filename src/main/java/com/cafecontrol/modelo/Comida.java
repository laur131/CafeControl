
package com.cafecontrol.modelo;

import java.math.BigDecimal;

public class Comida extends Producto {

    private String categoria;

    public Comida(int id, String nombre, BigDecimal precio, String categoria) {
        super(id, nombre, precio);
        this.categoria = categoria;
    }

    public String getCategoria() {
        return categoria;
    }

    @Override
    public String getTipo() {
        return "Comida";
    }
}

