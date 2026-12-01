
package com.cafecontrol.vista;

import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.servicio.UsuarioServicio;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class VistaCambiarContrasena extends JFrame {

    private JPasswordField txtNuevaContrasena;
    private JPasswordField txtConfirmarContrasena;

    private final Usuario usuario;
    private final UsuarioServicio usuarioServicio;

    public VistaCambiarContrasena(Usuario usuario) {

        this.usuario = usuario;
        this.usuarioServicio = new UsuarioServicio();

        setTitle("CafeControl - Cambiar contraseña");
        setSize(450, 330);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new GridBagLayout());
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel(
                "Cambiar contraseña", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(new Color(91, 55, 35));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        principal.add(titulo, gbc);

        JLabel descripcion = new JLabel(
                "Por seguridad, debes crear una nueva contraseña.",
                SwingConstants.CENTER);

        gbc.gridy = 1;
        principal.add(descripcion, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        principal.add(new JLabel("Nueva contraseña:"), gbc);

        txtNuevaContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        principal.add(txtNuevaContrasena, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        principal.add(new JLabel("Confirmar contraseña:"), gbc);

        txtConfirmarContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        principal.add(txtConfirmarContrasena, gbc);

        JButton btnGuardar = new JButton("Guardar contraseña");
        btnGuardar.setBackground(new Color(91, 55, 35));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);

        principal.add(btnGuardar, gbc);

        btnGuardar.addActionListener(e -> cambiarContrasena());

        add(principal);
    }

    private void cambiarContrasena() {

        String nueva = new String(txtNuevaContrasena.getPassword());
        String confirmar = new String(
                txtConfirmarContrasena.getPassword());

        if (!nueva.equals(confirmar)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Las contraseñas no coinciden.",
                    "Verifica los datos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {

            usuarioServicio.cambiarContrasenaInicial(
                    usuario, nueva);

            JOptionPane.showMessageDialog(
                    this,
                    "Tu contraseña fue actualizada correctamente. "
                    + "Ahora puedes iniciar sesión.",
                    "Contraseña actualizada",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
            new VistaLogin().setVisible(true);

        } catch (IllegalArgumentException
                | IllegalStateException
                | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "No se pudo cambiar la contraseña",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al actualizar la contraseña: " + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
