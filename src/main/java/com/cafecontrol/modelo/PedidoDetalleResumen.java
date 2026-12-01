
package com.cafecontrol.modelo;

import java.math.BigDecimal;

public class PedidoDetalleResumen {

    private final String nombreProducto;
    private final String tipoProducto;
    private final String caracteristica;
    private final int cantidad;
    private final BigDecimal precioUnitario;
    private final BigDecimal importe;

    public PedidoDetalleResumen(
            String nombreProducto,
            String tipoProducto,
            String caracteristica,
            int cantidad,
            BigDecimal precioUnitario,
            BigDecimal importe) {

        this.nombreProducto = nombreProducto;
        this.tipoProducto = tipoProducto;
        this.caracteristica = caracteristica;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.importe = importe;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public String getCaracteristica() {
        return caracteristica;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getImporte() {
        return importe;
    }
}
