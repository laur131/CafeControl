package com.cafecontrol.servicio;

import com.cafecontrol.descuento.DescuentoFijo;
import com.cafecontrol.modelo.Pedido;
import com.cafecontrol.modelo.Rol;
import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.persistencia.PedidoDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import com.cafecontrol.modelo.PedidoResumen;
import com.cafecontrol.modelo.PedidoDetalleResumen;
import java.util.List;
public class PedidoServicio {

    private final PedidoDAO pedidoDAO;

    public PedidoServicio() {
        this.pedidoDAO = new PedidoDAO();
    }

    public int registrarPedido(Pedido pedido) throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede estar vacío."
            );
        }

        Usuario usuario = pedido.getUsuario();

        if (usuario == null || !usuario.isActivo()) {
            throw new SecurityException(
                    "El usuario no está autorizado."
            );
        }

        if (usuario.getRol() != Rol.OPERARIO) {
            throw new SecurityException(
                    "Solo los operarios pueden registrar pedidos."
            );
        }

        if (pedido.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener al menos un producto."
            );
        }

        BigDecimal subtotal = pedido.calcularSubtotal();

        BigDecimal descuento =
                DescuentoFijo.REGLA.aplicar(subtotal);

        return pedidoDAO.guardarPedido(pedido, descuento);
    }

    public BigDecimal calcularDescuento(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede estar vacío."
            );
        }

        return DescuentoFijo.REGLA.aplicar(
                pedido.calcularSubtotal()
        );
    }

    public BigDecimal calcularTotal(Pedido pedido) {

    if (pedido == null) {
        throw new IllegalArgumentException(
                "El pedido no puede estar vacío."
        );
    }

    BigDecimal subtotal = pedido.calcularSubtotal();

    BigDecimal descuento =
            DescuentoFijo.REGLA.aplicar(subtotal);

    return subtotal.subtract(descuento);
}

public List<PedidoResumen> consultarPedidos(Usuario administrador)
        throws SQLException {

    verificarAdministrador(administrador);

    return pedidoDAO.listarPedidos();
}

public List<PedidoDetalleResumen> consultarDetallesPedido(
        Usuario administrador,
        int idPedido) throws SQLException {

    verificarAdministrador(administrador);

    if (idPedido <= 0) {
        throw new IllegalArgumentException(
                "El identificador del pedido no es válido."
        );
    }

    return pedidoDAO.listarDetalles(idPedido);
}

private void verificarAdministrador(Usuario usuario) {

    if (usuario == null || !usuario.isActivo()
            || usuario.getRol() != Rol.ADMINISTRADOR) {

        throw new SecurityException(
                "No tiene permisos para consultar los pedidos."
        );
    }
}

}
