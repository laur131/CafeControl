
package com.cafecontrol.servicio;

import com.cafecontrol.modelo.Producto;
import com.cafecontrol.modelo.Rol;
import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.persistencia.ProductoDAO;

import java.sql.SQLException;
import java.util.List;

public class CatalogoServicio {

    private final ProductoDAO productoDAO;

    public CatalogoServicio() {
        this.productoDAO = new ProductoDAO();
    }

    public void agregarProducto(Usuario usuario, Producto producto)
            throws SQLException {

        verificarAdministrador(usuario);

        if (producto == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un producto."
            );
        }

        productoDAO.guardarProducto(producto);
    }

    public void actualizarProducto(Usuario usuario, Producto producto)
            throws SQLException {

        verificarAdministrador(usuario);

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede estar vacío."
            );
        }

        productoDAO.actualizarProducto(producto);
    }

    public void cambiarEstadoProducto(
            Usuario usuario, int id, boolean activo)
            throws SQLException {

        verificarAdministrador(usuario);

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto no es válido."
            );
        }

        productoDAO.cambiarEstado(id, activo);
    }

    public List<Producto> consultarProductos(Usuario usuario)
            throws SQLException {

        verificarUsuarioActivo(usuario);

        return productoDAO.listarProductos(true);
    }

    public List<Producto> consultarTodosLosProductos(Usuario usuario)
            throws SQLException {

        verificarAdministrador(usuario);

        return productoDAO.listarProductos(false);
    }

    private void verificarAdministrador(Usuario usuario) {

        verificarUsuarioActivo(usuario);

        if (usuario.getRol() != Rol.ADMINISTRADOR) {
            throw new SecurityException(
                    "No tiene permisos para administrar el catálogo."
            );
        }
    }

    private void verificarUsuarioActivo(Usuario usuario) {

        if (usuario == null || !usuario.isActivo()) {
            throw new SecurityException(
                    "El usuario no está autorizado para realizar esta operación."
            );
        }
    }
}
