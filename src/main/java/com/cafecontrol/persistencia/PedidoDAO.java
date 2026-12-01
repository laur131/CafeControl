package com.cafecontrol.persistencia;

import com.cafecontrol.modelo.Pedido;
import com.cafecontrol.modelo.PedidoItem;
import com.cafecontrol.modelo.Producto;
import com.cafecontrol.modelo.Bebida;
import com.cafecontrol.modelo.Comida;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.cafecontrol.modelo.PedidoResumen;
import com.cafecontrol.modelo.PedidoDetalleResumen;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class PedidoDAO {

    public int guardarPedido(Pedido pedido, BigDecimal descuento)
            throws SQLException {

        String sqlPedido = """
            INSERT INTO pedidos
            (usuario_id, subtotal, descuento, total, estado)
            VALUES (?, ?, ?, ?, 'CONFIRMADO');
        """;

        String sqlDetalle = """
            INSERT INTO detalle_pedido
            (pedido_id, producto_id, nombre_producto, tipo_producto,
             caracteristica, cantidad, precio, precio_unitario, importe)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);
        """;

        BigDecimal subtotal = pedido.calcularSubtotal();
        BigDecimal total = subtotal.subtract(descuento);

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {
                int idPedido;

                try (PreparedStatement sentencia = conexion.prepareStatement(
                        sqlPedido, Statement.RETURN_GENERATED_KEYS)) {

                    sentencia.setInt(1, pedido.getUsuario().getId());
                    sentencia.setString(2, subtotal.toPlainString());
                    sentencia.setString(3, descuento.toPlainString());
                    sentencia.setString(4, total.toPlainString());

                    sentencia.executeUpdate();

                    try (ResultSet resultado = sentencia.getGeneratedKeys()) {

                        if (resultado.next()) {
                            idPedido = resultado.getInt(1);
                        } else {
                            throw new SQLException(
                                    "No se pudo obtener el ID del pedido."
                            );
                        }
                    }
                }

                try (PreparedStatement sentenciaDetalle =
                        conexion.prepareStatement(sqlDetalle)) {

                    for (PedidoItem detalle : pedido.getDetalles()) {

                        Producto producto = detalle.getProducto();

                        sentenciaDetalle.setInt(1, idPedido);
                        sentenciaDetalle.setInt(2, producto.getId());
                        sentenciaDetalle.setString(3, producto.getNombre());
                        sentenciaDetalle.setString(4, producto.getTipo());
                        sentenciaDetalle.setString(
                                5, obtenerCaracteristica(producto)
                        );
                        sentenciaDetalle.setInt(6, detalle.getCantidad());

                        // Compatibilidad con la columna anterior.
                        sentenciaDetalle.setDouble(
                                7, detalle.getPrecioUnitario().doubleValue()
                        );

                        sentenciaDetalle.setString(
                                8, detalle.getPrecioUnitario().toPlainString()
                        );

                        sentenciaDetalle.setString(
                                9, detalle.calcularImporte().toPlainString()
                        );

                        sentenciaDetalle.addBatch();
                    }

                    sentenciaDetalle.executeBatch();
                }

                conexion.commit();

                return idPedido;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

public List<PedidoResumen> listarPedidos() throws SQLException {

    List<PedidoResumen> pedidos = new ArrayList<>();

    String sql = """
        SELECT
            p.id,
            COALESCE(u.nombre, 'Usuario no disponible') AS operario,
            p.fecha,
            p.subtotal,
            p.descuento,
            p.total,
            p.estado
        FROM pedidos p
        LEFT JOIN usuarios u ON p.usuario_id = u.id
        ORDER BY p.id DESC;
    """;

    try (Connection conexion = ConexionBD.conectar();
         PreparedStatement sentencia = conexion.prepareStatement(sql);
         ResultSet resultado = sentencia.executeQuery()) {

        while (resultado.next()) {

            String fechaTexto = resultado.getString("fecha");

            LocalDateTime fecha = fechaTexto == null
                    ? null
                    : LocalDateTime.parse(
                            fechaTexto.replace(" ", "T")
                    );

            PedidoResumen pedido = new PedidoResumen(
                    resultado.getInt("id"),
                    resultado.getString("operario"),
                    fecha,
                    new BigDecimal(resultado.getString("subtotal")),
                    new BigDecimal(resultado.getString("descuento")),
                    new BigDecimal(resultado.getString("total")),
                    resultado.getString("estado")
            );

            pedidos.add(pedido);
        }
    }

    return pedidos;
}

public List<PedidoDetalleResumen> listarDetalles(
        int idPedido) throws SQLException {

    List<PedidoDetalleResumen> detalles = new ArrayList<>();

    String sql = """
        SELECT
            nombre_producto,
            tipo_producto,
            caracteristica,
            cantidad,
            precio,
            precio_unitario,
            importe
        FROM detalle_pedido
        WHERE pedido_id = ?
        ORDER BY id ASC;
    """;

    try (Connection conexion = ConexionBD.conectar();
         PreparedStatement sentencia = conexion.prepareStatement(sql)) {

        sentencia.setInt(1, idPedido);

        try (ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                String precioTexto =
                        resultado.getString("precio_unitario");

                BigDecimal precioUnitario;

                if (precioTexto != null) {
                    precioUnitario = new BigDecimal(precioTexto);
                } else {
                    precioUnitario = BigDecimal.valueOf(
                            resultado.getDouble("precio")
                    );
                }

                int cantidad = resultado.getInt("cantidad");

                String importeTexto = resultado.getString("importe");

                BigDecimal importe = importeTexto != null
                        ? new BigDecimal(importeTexto)
                        : precioUnitario.multiply(
                                BigDecimal.valueOf(cantidad)
                        );

                PedidoDetalleResumen detalle =
                        new PedidoDetalleResumen(
                                resultado.getString("nombre_producto"),
                                resultado.getString("tipo_producto"),
                                resultado.getString("caracteristica"),
                                cantidad,
                                precioUnitario,
                                importe
                        );

                detalles.add(detalle);
            }
        }
    }

    return detalles;
}

    private String obtenerCaracteristica(Producto producto) {

        if (producto instanceof Bebida bebida) {
            return bebida.getTamano();
        }

        if (producto instanceof Comida comida) {
            return comida.getCategoria();
        }

        return "";
    }
}
