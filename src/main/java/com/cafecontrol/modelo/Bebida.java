
package com.cafecontrol.modelo;

import java.math.BigDecimal;

public class Bebida extends Producto {

    private String tamano;

    public Bebida(int id, String nombre, BigDecimal precio, String tamano) {
        super(id, nombre, precio);
        this.tamano = tamano;
    }

    public String getTamano() {
        return tamano;
    }

    @Override
    public String getTipo() {
        return "Bebida";
    }
}
