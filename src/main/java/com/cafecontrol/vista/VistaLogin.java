
package com.cafecontrol.vista;

import com.cafecontrol.modelo.Rol;
import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.servicio.AutenticacionServicio;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class VistaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;

    private final AutenticacionServicio autenticacionServicio;

    public VistaLogin() {

        autenticacionServicio = new AutenticacionServicio();

        setTitle("CafeControl - Inicio de sesión");
        setSize(420, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new GridBagLayout());
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel(
                "CafeControl", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 30));
        titulo.setForeground(new Color(91, 55, 35));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        principal.add(titulo, gbc);

        JLabel subtitulo = new JLabel(
                "Sistema de gestión de cafetería",
                SwingConstants.CENTER);

        gbc.gridy = 1;
        principal.add(subtitulo, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        principal.add(new JLabel("Usuario:"), gbc);

        txtUsuario = new JTextField(18);
        gbc.gridx = 1;
        principal.add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        principal.add(new JLabel("Contraseña:"), gbc);

        txtContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        principal.add(txtContrasena, gbc);

        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.setBackground(new Color(91, 55, 35));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);

        principal.add(btnIngresar, gbc);

        btnIngresar.addActionListener(e -> iniciarSesion());
        txtContrasena.addActionListener(e -> iniciarSesion());

        add(principal);
    }

    private void iniciarSesion() {

        String nombreUsuario = txtUsuario.getText().trim();
        String contrasena = new String(
                txtContrasena.getPassword());

        try {

            Usuario usuario = autenticacionServicio.autenticar(
                    nombreUsuario, contrasena);

            if (usuario == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Usuario o contraseña incorrectos.",
                        "Acceso denegado",
                        JOptionPane.WARNING_MESSAGE);

                txtContrasena.setText("");
                return;
            }

            dispose();

            if (usuario.debeCambiarContrasena()) {

                new VistaCambiarContrasena(usuario).setVisible(true);

            } else if (usuario.getRol() == Rol.ADMINISTRADOR) {

                new VistaAdministrador(usuario).setVisible(true);

            } else if (usuario.getRol() == Rol.OPERARIO) {

                new VistaOperario(usuario).setVisible(true);
            }

        } catch (IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Cuenta inactiva",
                    JOptionPane.WARNING_MESSAGE);

            txtContrasena.setText("");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo iniciar sesión: " + e.getMessage(),
                    "Error de conexión",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
