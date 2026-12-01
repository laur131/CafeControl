
package com.cafecontrol.persistencia;

import com.cafecontrol.modelo.Rol;
import com.cafecontrol.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public void guardarUsuario(Usuario usuario) throws SQLException {

        String sql = """
            INSERT INTO usuarios
            (nombre, nombre_usuario, contrasena_hash, salt,
             rol, activo, debe_cambiar_contrasena)
            VALUES (?, ?, ?, ?, ?, ?, ?);
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getNombreUsuario());
            sentencia.setString(3, usuario.getContrasenaHash());
            sentencia.setString(4, usuario.getSalt());
            sentencia.setString(5, usuario.getRol().name());
            sentencia.setBoolean(6, usuario.isActivo());
            sentencia.setBoolean(7, usuario.debeCambiarContrasena());

            sentencia.executeUpdate();
        }
    }

    public Usuario buscarPorNombreUsuario(String nombreUsuario)
            throws SQLException {

        String sql = """
            SELECT * FROM usuarios
            WHERE nombre_usuario = ?;
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombreUsuario);

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (resultado.next()) {

                    return new Usuario(
                            resultado.getInt("id"),
                            resultado.getString("nombre"),
                            resultado.getString("nombre_usuario"),
                            resultado.getString("contrasena_hash"),
                            resultado.getString("salt"),
                            Rol.valueOf(resultado.getString("rol")),
                            resultado.getBoolean("activo"),
                            resultado.getBoolean("debe_cambiar_contrasena")
                    );
                }
            }
        }

        return null;
    }

    public List<Usuario> listarOperarios() throws SQLException {

        List<Usuario> operarios = new ArrayList<>();

        String sql = """
            SELECT * FROM usuarios
            WHERE rol = 'OPERARIO'
            ORDER BY nombre ASC;
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {

                Usuario operario = new Usuario(
                        resultado.getInt("id"),
                        resultado.getString("nombre"),
                        resultado.getString("nombre_usuario"),
                        resultado.getString("contrasena_hash"),
                        resultado.getString("salt"),
                        Rol.valueOf(resultado.getString("rol")),
                        resultado.getBoolean("activo"),
                        resultado.getBoolean("debe_cambiar_contrasena")
                );

                operarios.add(operario);
            }
        }

        return operarios;
    }

    public void actualizarContrasena(
            int id,
            String nuevoHash,
            String nuevoSalt) throws SQLException {

        String sql = """
            UPDATE usuarios
            SET contrasena_hash = ?,
                salt = ?,
                debe_cambiar_contrasena = 0
            WHERE id = ?;
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nuevoHash);
            sentencia.setString(2, nuevoSalt);
            sentencia.setInt(3, id);

            sentencia.executeUpdate();
        }
    }

    public void cambiarEstado(int id, boolean activo) throws SQLException {

        String sql = """
            UPDATE usuarios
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

    public boolean existeAdministrador() throws SQLException {

        String sql = """
            SELECT COUNT(*) FROM usuarios
            WHERE rol = 'ADMINISTRADOR';
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1) > 0;
            }
        }

        return false;
    }
}
