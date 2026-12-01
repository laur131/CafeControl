
package com.cafecontrol.servicio;

import com.cafecontrol.modelo.Rol;
import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.persistencia.UsuarioDAO;

import java.sql.SQLException;
import java.util.List;

public class UsuarioServicio {

    private final UsuarioDAO usuarioDAO;

    public UsuarioServicio() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public void crearOperario(
            Usuario administrador,
            String nombre,
            String nombreUsuario,
            String contrasena) throws SQLException {

        verificarAdministrador(administrador);

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del operario es obligatorio."
            );
        }

        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio."
            );
        }

        if (contrasena == null || contrasena.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres."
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

        Usuario nuevoOperario = new Usuario(
                0,
                nombre.trim(),
                usuarioLimpio,
                hash,
                salt,
                Rol.OPERARIO,
                true,
                true
        );

        usuarioDAO.guardarUsuario(nuevoOperario);
    }

    public List<Usuario> consultarOperarios(
            Usuario administrador) throws SQLException {

        verificarAdministrador(administrador);

        return usuarioDAO.listarOperarios();
    }

    public void cambiarEstadoUsuario(
            Usuario administrador,
            int idUsuario,
            boolean activo) throws SQLException {

        verificarAdministrador(administrador);

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del usuario no es válido."
            );
        }

        if (administrador.getId() == idUsuario) {
            throw new IllegalArgumentException(
                    "No puede modificar el estado de su propia cuenta."
            );
        }

        usuarioDAO.cambiarEstado(idUsuario, activo);
    }

    private void verificarAdministrador(Usuario usuario) {

        if (usuario == null || !usuario.isActivo()
                || usuario.getRol() != Rol.ADMINISTRADOR) {

            throw new SecurityException(
                    "No tiene permisos para administrar usuarios."
            );
        }
    }

    public void cambiarContrasenaInicial(
            Usuario usuario, String nuevaContrasena) throws SQLException {

        if (usuario == null || !usuario.isActivo()) {
            throw new SecurityException(
                    "El usuario no está autorizado."
            );
        }

        if (!usuario.debeCambiarContrasena()) {
            throw new IllegalStateException(
                    "El usuario no necesita cambiar su contraseña inicial."
            );
        }

        if (nuevaContrasena == null || nuevaContrasena.length() < 8) {
            throw new IllegalArgumentException(
                    "La nueva contraseña debe tener al menos 8 caracteres."
            );
        }

        String nuevoSalt = SeguridadContrasena.generarSalt();
        String nuevoHash = SeguridadContrasena.generarHash(
                nuevaContrasena, nuevoSalt);

        usuarioDAO.actualizarContrasena(
                usuario.getId(), nuevoHash, nuevoSalt);

        usuario.setDebeCambiarContrasena(false);
    }
}
