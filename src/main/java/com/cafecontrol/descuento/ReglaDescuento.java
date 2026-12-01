package com.cafecontrol.descuento;

import java.math.BigDecimal;

@FunctionalInterface
public interface ReglaDescuento {

    BigDecimal aplicar(BigDecimal subtotal);

}