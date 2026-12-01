
package com.cafecontrol.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:cafecontrol.db";

    public static Connection conectar() throws SQLException {

        Connection conexion = DriverManager.getConnection(URL);

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON;");
        }

        return conexion;
    }

    public static void crearTablas() throws SQLException {

        try (Connection conexion = conectar();
             Statement sentencia = conexion.createStatement()) {

            String sqlUsuarios = """
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    nombre_usuario TEXT NOT NULL UNIQUE,
                    contrasena_hash TEXT NOT NULL,
                    salt TEXT NOT NULL,
                    rol TEXT NOT NULL CHECK (
                        rol IN ('ADMINISTRADOR', 'OPERARIO')
                    ),
                    activo INTEGER NOT NULL DEFAULT 1,
                    debe_cambiar_contrasena INTEGER NOT NULL DEFAULT 0
                );
            """;

            String sqlProductos = """
                CREATE TABLE IF NOT EXISTS productos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    caracteristica TEXT,
                    precio TEXT NOT NULL,
                    activo INTEGER NOT NULL DEFAULT 1
                );
            """;

            String sqlPedidos = """
                CREATE TABLE IF NOT EXISTS pedidos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    usuario_id INTEGER,
                    subtotal TEXT NOT NULL,
                    descuento TEXT NOT NULL,
                    total TEXT NOT NULL,
                    estado TEXT NOT NULL DEFAULT 'CONFIRMADO',
                    fecha DATETIME DEFAULT CURRENT_TIMESTAMP
                );
            """;

            String sqlDetalles = """
                CREATE TABLE IF NOT EXISTS detalle_pedido (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    pedido_id INTEGER NOT NULL,
                    producto_id INTEGER,
                    nombre_producto TEXT NOT NULL,
                    tipo_producto TEXT NOT NULL,
                    caracteristica TEXT,
                    cantidad INTEGER NOT NULL DEFAULT 1,
                    precio REAL,
                    precio_unitario TEXT,
                    importe TEXT,
                    FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
                );
            """;

            sentencia.execute(sqlUsuarios);
            sentencia.execute(sqlProductos);
            sentencia.execute(sqlPedidos);
            sentencia.execute(sqlDetalles);

            // Actualizar las tablas que ya existían.

            asegurarColumna(conexion, "pedidos",
                    "usuario_id", "INTEGER");

            asegurarColumna(conexion, "pedidos",
                    "estado", "TEXT NOT NULL DEFAULT 'CONFIRMADO'");

            asegurarColumna(conexion, "detalle_pedido",
                    "producto_id", "INTEGER");

            asegurarColumna(conexion, "detalle_pedido",
                    "caracteristica", "TEXT");

            asegurarColumna(conexion, "detalle_pedido",
                    "cantidad", "INTEGER NOT NULL DEFAULT 1");

            asegurarColumna(conexion, "detalle_pedido",
                    "precio_unitario", "TEXT");

            asegurarColumna(conexion, "detalle_pedido",
                    "importe", "TEXT");

            System.out.println(
                    "Base de datos preparada correctamente."
            );
        }
    }

    private static void asegurarColumna(
            Connection conexion,
            String tabla,
            String columna,
            String definicion) throws SQLException {

        String consulta = "PRAGMA table_info(" + tabla + ");";

        try (Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(consulta)) {

            while (resultado.next()) {
                if (columna.equals(resultado.getString("name"))) {
                    return;
                }
            }
        }

        String sql = "ALTER TABLE " + tabla
                + " ADD COLUMN " + columna + " " + definicion + ";";

        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(sql);
        }
    }
}
