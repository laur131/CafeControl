
package com.cafecontrol.vista;

import com.cafecontrol.modelo.Usuario;

import javax.swing.*;
import java.awt.*;

public class VistaOperario extends JFrame {

    private final Usuario operario;

    public VistaOperario(Usuario operario) {

        this.operario = operario;

        setTitle("CafeControl - Panel de operario");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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
                "Panel de operario", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(new Color(91, 55, 35));

        JLabel bienvenida = new JLabel(
                "Bienvenido, " + operario.getNombre(),
                SwingConstants.CENTER);
        bienvenida.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(bienvenida);

        principal.add(encabezado, BorderLayout.NORTH);

        JPanel opciones = new JPanel(new GridLayout(2, 1, 20, 20));
        opciones.setOpaque(false);
        opciones.setBorder(
                BorderFactory.createEmptyBorder(35, 100, 35, 100));

        JButton btnCatalogo = crearBoton("Consultar productos");
        JButton btnPedido = crearBoton("Registrar nuevo pedido");

        opciones.add(btnCatalogo);
        opciones.add(btnPedido);

        principal.add(opciones, BorderLayout.CENTER);

        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        btnCerrarSesion.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        inferior.setOpaque(false);
        inferior.add(btnCerrarSesion);

        principal.add(inferior, BorderLayout.SOUTH);

        btnCatalogo.addActionListener(e -> {
    VistaCatalogoOperario ventana =
            new VistaCatalogoOperario(operario);

    ventana.setVisible(true);
});

        btnPedido.addActionListener(e -> {
    VistaRegistrarPedido ventana =
            new VistaRegistrarPedido(operario);

    ventana.setVisible(true);
});

        btnCerrarSesion.addActionListener(e -> {
            dispose();
            new VistaLogin().setVisible(true);
        });

        add(principal);
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 16));
        boton.setBackground(new Color(91, 55, 35));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        return boton;
    }
}
