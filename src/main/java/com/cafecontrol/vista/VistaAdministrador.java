
package com.cafecontrol.vista;

import com.cafecontrol.modelo.Usuario;

import javax.swing.*;
import java.awt.*;

public class VistaAdministrador extends JFrame {

    private final Usuario administrador;

    public VistaAdministrador(Usuario administrador) {

        this.administrador = administrador;

        setTitle("CafeControl - Panel de administrador");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titulo = new JLabel(
                "Panel de administración", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(new Color(91, 55, 35));

        JLabel bienvenida = new JLabel(
                "Bienvenido, " + administrador.getNombre(),
                SwingConstants.CENTER);

        bienvenida.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(bienvenida);

        principal.add(encabezado, BorderLayout.NORTH);

        JPanel opciones = new JPanel(new GridLayout(2, 2, 20, 20));
        opciones.setOpaque(false);
        opciones.setBorder(
                BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JButton btnCatalogo = crearBoton("Gestionar productos");
        JButton btnUsuarios = crearBoton("Gestionar operarios");
        JButton btnPedidos = crearBoton("Consultar pedidos");
        JButton btnCerrarSesion = crearBoton("Cerrar sesión");

        opciones.add(btnCatalogo);
        opciones.add(btnUsuarios);
        opciones.add(btnPedidos);
        opciones.add(btnCerrarSesion);

        principal.add(opciones, BorderLayout.CENTER);

        btnCerrarSesion.addActionListener(e -> {
            dispose();
            new VistaLogin().setVisible(true);
        });

        btnCatalogo.addActionListener(e -> {
    VistaGestionProductos ventana =
            new VistaGestionProductos(administrador);

    ventana.setVisible(true);
});

       btnUsuarios.addActionListener(e -> {
    VistaGestionUsuarios ventana = new VistaGestionUsuarios(administrador);
    ventana.setVisible(true);
});

       btnPedidos.addActionListener(e -> {
    VistaConsultarPedidos ventana =
            new VistaConsultarPedidos(administrador);
    ventana.setVisible(true);
});

        add(principal);
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 15));
        boton.setBackground(new Color(91, 55, 35));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        return boton;
    }
}
