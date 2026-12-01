package com.cafecontrol.vista;

import com.cafecontrol.servicio.ConfiguracionInicialServicio;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class VistaConfiguracionInicial extends JFrame {

    private JTextField txtNombre;
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JPasswordField txtConfirmarContrasena;

    private final ConfiguracionInicialServicio configuracionServicio;

    public VistaConfiguracionInicial() {

        configuracionServicio = new ConfiguracionInicialServicio();

        setTitle("CafeControl - Configuración inicial");
        setSize(480, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new GridBagLayout());
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel(
                "Crear administrador",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(new Color(91, 55, 35));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        principal.add(titulo, gbc);

        JLabel descripcion = new JLabel(
                "Registra la primera cuenta del sistema.",
                SwingConstants.CENTER
        );

        gbc.gridy = 1;
        principal.add(descripcion, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        principal.add(new JLabel("Nombre completo:"), gbc);

        txtNombre = new JTextField(18);
        gbc.gridx = 1;
        principal.add(txtNombre, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        principal.add(new JLabel("Nombre de usuario:"), gbc);

        txtUsuario = new JTextField(18);
        gbc.gridx = 1;
        principal.add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        principal.add(new JLabel("Contraseña:"), gbc);

        txtContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        principal.add(txtContrasena, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        principal.add(new JLabel("Confirmar contraseña:"), gbc);

        txtConfirmarContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        principal.add(txtConfirmarContrasena, gbc);

        JButton btnCrear = new JButton("Crear administrador");

        btnCrear.setBackground(new Color(91, 55, 35));
        btnCrear.setForeground(Color.WHITE);
        btnCrear.setFocusPainted(false);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);

        principal.add(btnCrear, gbc);

        btnCrear.addActionListener(e -> crearAdministrador());

        add(principal);
    }

    private void crearAdministrador() {

        String nombre = txtNombre.getText().trim();
        String usuario = txtUsuario.getText().trim();

        String contrasena = new String(
                txtContrasena.getPassword()
        );

        String confirmar = new String(
                txtConfirmarContrasena.getPassword()
        );

        if (!contrasena.equals(confirmar)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Las contraseñas no coinciden."
            );
            return;
        }

        try {

            configuracionServicio.crearAdministradorInicial(
                    nombre,
                    usuario,
                    contrasena
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Administrador creado correctamente."
            );

            dispose();

            new VistaLogin().setVisible(true);

        } catch (IllegalArgumentException | IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "No se pudo crear la cuenta",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar el administrador: " + e.getMessage(),
                    "Error de base de datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
