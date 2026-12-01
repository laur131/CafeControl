
package com.cafecontrol.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PedidoResumen {

    private final int id;
    private final String nombreOperario;
    private final LocalDateTime fecha;
    private final BigDecimal subtotal;
    private final BigDecimal descuento;
    private final BigDecimal total;
    private final String estado;

    public PedidoResumen(
            int id,
            String nombreOperario,
            LocalDateTime fecha,
            BigDecimal subtotal,
            BigDecimal descuento,
            BigDecimal total,
            String estado) {

        this.id = id;
        this.nombreOperario = nombreOperario;
        this.fecha = fecha;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.total = total;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public String getNombreOperario() {
        return nombreOperario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }
}
