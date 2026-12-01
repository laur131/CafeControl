package com.cafecontrol.servicio;

import com.cafecontrol.modelo.Rol;
import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.persistencia.UsuarioDAO;

import java.sql.SQLException;

public class ConfiguracionInicialServicio {

    private final UsuarioDAO usuarioDAO;

    public ConfiguracionInicialServicio() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public boolean necesitaConfiguracion() throws SQLException {
        return !usuarioDAO.existeAdministrador();
    }

    public void crearAdministradorInicial(
            String nombre,
            String nombreUsuario,
            String contrasena) throws SQLException {

        if (!necesitaConfiguracion()) {
            throw new IllegalStateException(
                    "Ya existe una cuenta de administrador."
            );
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del administrador es obligatorio."
            );
        }

        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio."
            );
        }

        if (contrasena == null || contrasena.length() < 10) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 10 caracteres."
            );
        }

        String usuarioLimpio = nombreUsuario.trim();

        if (usuarioDAO.buscarPorNombreUsuario(usuarioLimpio) != null) {
            throw new IllegalArgumentException(
                    "Ese nombre de usuario ya está registrado."
            );
        }

        String salt = SeguridadContrasena.generarSalt();

        String hash = SeguridadContrasena.generarHash(
                contrasena, salt
        );

        Usuario administrador = new Usuario(
                0,
                nombre.trim(),
                usuarioLimpio,
                hash,
                salt,
                Rol.ADMINISTRADOR,
                true,
                false
        );

        usuarioDAO.guardarUsuario(administrador);
    }
}
