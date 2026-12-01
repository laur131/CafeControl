
package com.cafecontrol.descuento;

import java.math.BigDecimal;

public class DescuentoFijo {

    public static final BigDecimal PORCENTAJE =
            new BigDecimal("0.10");

    public static final ReglaDescuento REGLA =
            subtotal -> subtotal.multiply(PORCENTAJE);

}
