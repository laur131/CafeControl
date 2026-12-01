
package com.cafecontrol.vista;

import com.cafecontrol.modelo.*;
import com.cafecontrol.servicio.CatalogoServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class VistaCatalogoOperario extends JFrame {

    private final Usuario operario;
    private final CatalogoServicio catalogoServicio;

    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    public VistaCatalogoOperario(Usuario operario) {

        this.operario = operario;
        this.catalogoServicio = new CatalogoServicio();

        setTitle("CafeControl - Catálogo de productos");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
        cargarProductos();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel titulo = new JLabel(
                "Productos disponibles", SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(new Color(91, 55, 35));

        principal.add(titulo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID", "Nombre", "Tipo",
                    "Tamaño / Categoría", "Precio (COP)"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaProductos = new JTable(modeloTabla);
        tablaProductos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane desplazamiento = new JScrollPane(tablaProductos);
        desplazamiento.setBorder(
                BorderFactory.createTitledBorder("Catálogo"));

        principal.add(desplazamiento, BorderLayout.CENTER);

        JButton btnActualizar = crearBoton("Actualizar catálogo");
        JButton btnVolver = crearBoton("Volver al panel principal");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        botones.setOpaque(false);

        botones.add(btnActualizar);
        botones.add(btnVolver);

        principal.add(botones, BorderLayout.SOUTH);

        btnActualizar.addActionListener(e -> cargarProductos());
        btnVolver.addActionListener(e -> dispose());

        add(principal);
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 13));
        boton.setBackground(new Color(91, 55, 35));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        return boton;
    }

    private void cargarProductos() {

        try {

            List<Producto> productos =
                    catalogoServicio.consultarProductos(operario);

            modeloTabla.setRowCount(0);

            for (Producto producto : productos) {

                String caracteristica;

                if (producto instanceof Bebida bebida) {
                    caracteristica = bebida.getTamano();
                } else {
                    caracteristica = ((Comida) producto).getCategoria();
                }

                modeloTabla.addRow(new Object[]{
                    producto.getId(),
                    producto.getNombre(),
                    producto.getTipo(),
                    caracteristica,
                    producto.getPrecio().toPlainString()
                });
            }

            if (productos.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No hay productos disponibles en el catálogo.");
            }

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cargar el catálogo: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
