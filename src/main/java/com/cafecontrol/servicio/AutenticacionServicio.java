package com.cafecontrol.servicio;

import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.persistencia.UsuarioDAO;

import java.sql.SQLException;

public class AutenticacionServicio {

    private final UsuarioDAO usuarioDAO;

    public AutenticacionServicio() {
        this.usuarioDAO = new UsuarioDAO();
    }

 public Usuario autenticar(String nombreUsuario, String contrasena)
        throws SQLException {

    if (nombreUsuario == null || nombreUsuario.isBlank()
            || contrasena == null || contrasena.isEmpty()) {
        return null;
    }

    Usuario usuario = usuarioDAO.buscarPorNombreUsuario(
            nombreUsuario.trim()
    );

    if (usuario == null) {
        return null;
    }

    boolean contrasenaValida =
            SeguridadContrasena.verificarContrasena(
                    contrasena,
                    usuario.getSalt(),
                    usuario.getContrasenaHash()
            );

    if (!contrasenaValida) {
        return null;
    }

    if (!usuario.isActivo()) {
        throw new IllegalStateException(
                "Esta cuenta se encuentra inactiva. "
                + "Comunícate con el administrador."
        );
    }

    return usuario;
}
}
