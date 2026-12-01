
package com.cafecontrol.persistencia;

import com.cafecontrol.modelo.Producto;
import com.cafecontrol.modelo.Bebida;
import com.cafecontrol.modelo.Comida;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public void guardarProducto(Producto producto) throws SQLException {

        String sql = """
            INSERT INTO productos
            (nombre, tipo, caracteristica, precio, activo)
            VALUES (?, ?, ?, ?, 1);
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getTipo());
            sentencia.setString(3, obtenerCaracteristica(producto));
            sentencia.setString(4, producto.getPrecio().toPlainString());

            sentencia.executeUpdate();
        }
    }

    public List<Producto> listarProductos(boolean soloActivos)
            throws SQLException {

        String sql = """
            SELECT * FROM productos
            """ + (soloActivos ? "WHERE activo = 1 " : "")
                + "ORDER BY nombre;";

        List<Producto> productos = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                int id = resultado.getInt("id");
                String nombre = resultado.getString("nombre");
                String tipo = resultado.getString("tipo");
                String caracteristica =
                        resultado.getString("caracteristica");
                BigDecimal precio =
                        new BigDecimal(resultado.getString("precio"));

                if ("Bebida".equals(tipo)) {
                    productos.add(new Bebida(
                            id, nombre, precio, caracteristica
                    ));
                } else if ("Comida".equals(tipo)) {
                    productos.add(new Comida(
                            id, nombre, precio, caracteristica
                    ));
                }
            }
        }

        return productos;
    }

    public void actualizarProducto(Producto producto)
            throws SQLException {

        String sql = """
            UPDATE productos
            SET nombre = ?, tipo = ?, caracteristica = ?, precio = ?
            WHERE id = ?;
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getTipo());
            sentencia.setString(3, obtenerCaracteristica(producto));
            sentencia.setString(4, producto.getPrecio().toPlainString());
            sentencia.setInt(5, producto.getId());

            sentencia.executeUpdate();
        }
    }

    public void cambiarEstado(int id, boolean activo)
            throws SQLException {

        String sql = """
            UPDATE productos
            SET activo = ?
            WHERE id = ?;
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setBoolean(1, activo);
            sentencia.setInt(2, id);

            sentencia.executeUpdate();
        }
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
