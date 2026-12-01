
package com.cafecontrol.vista;

import com.cafecontrol.modelo.PedidoResumen;
import com.cafecontrol.modelo.PedidoDetalleResumen;
import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.servicio.PedidoServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class VistaConsultarPedidos extends JFrame {

    private final Usuario administrador;
    private final PedidoServicio pedidoServicio;

    private JTable tablaPedidos;
    private JTable tablaDetalles;

    private DefaultTableModel modeloPedidos;
    private DefaultTableModel modeloDetalles;

    private List<PedidoResumen> pedidosCargados;

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public VistaConsultarPedidos(Usuario administrador) {

        this.administrador = administrador;
        this.pedidoServicio = new PedidoServicio();

        setTitle("CafeControl - Consulta de pedidos");
        setSize(1050, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
        cargarPedidos();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel titulo = new JLabel(
                "Consulta de pedidos",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(91, 55, 35));

        principal.add(titulo, BorderLayout.NORTH);

        // Tabla de pedidos

        modeloPedidos = new DefaultTableModel(
                new Object[]{
                        "N.º pedido",
                        "Operario",
                        "Fecha",
                        "Subtotal",
                        "Descuento",
                        "Total",
                        "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaPedidos = new JTable(modeloPedidos);
        tablaPedidos.setRowHeight(25);
        tablaPedidos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPedidos = new JScrollPane(tablaPedidos);

        JPanel panelPedidos = new JPanel(new BorderLayout(5, 5));
        panelPedidos.setOpaque(false);
        panelPedidos.setBorder(
                BorderFactory.createTitledBorder("Pedidos registrados")
        );
        panelPedidos.add(scrollPedidos, BorderLayout.CENTER);

        // Tabla de detalles

        modeloDetalles = new DefaultTableModel(
                new Object[]{
                        "Producto",
                        "Tipo",
                        "Tamaño / Categoría",
                        "Cantidad",
                        "Precio unitario",
                        "Importe"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaDetalles = new JTable(modeloDetalles);
        tablaDetalles.setRowHeight(25);

        JScrollPane scrollDetalles = new JScrollPane(tablaDetalles);

        JPanel panelDetalles = new JPanel(new BorderLayout(5, 5));
        panelDetalles.setOpaque(false);
        panelDetalles.setBorder(
                BorderFactory.createTitledBorder(
                        "Productos del pedido seleccionado"
                )
        );
        panelDetalles.add(scrollDetalles, BorderLayout.CENTER);

        // Distribución de las tablas

        JPanel centro = new JPanel(new GridLayout(2, 1, 10, 15));
        centro.setOpaque(false);

        centro.add(panelPedidos);
        centro.add(panelDetalles);

        principal.add(centro, BorderLayout.CENTER);

        // Botones inferiores

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5)
        );
        botones.setOpaque(false);

        JButton btnActualizar = crearBoton("Actualizar pedidos");
        JButton btnVolver = crearBoton("Volver al panel");

        botones.add(btnActualizar);
        botones.add(btnVolver);

        principal.add(botones, BorderLayout.SOUTH);

        // Eventos

        tablaPedidos.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                cargarDetallesSeleccionados();
            }
        });

        btnActualizar.addActionListener(e -> cargarPedidos());

        btnVolver.addActionListener(e -> dispose());

        add(principal);
    }

    private void cargarPedidos() {

        try {

            pedidosCargados =
                    pedidoServicio.consultarPedidos(administrador);

            modeloPedidos.setRowCount(0);
            modeloDetalles.setRowCount(0);

            for (PedidoResumen pedido : pedidosCargados) {

                String fecha = pedido.getFecha() == null
                        ? "No disponible"
                        : pedido.getFecha().format(formatoFecha);

                modeloPedidos.addRow(new Object[]{
                        pedido.getId(),
                        pedido.getNombreOperario(),
                        fecha,
                        formatearDinero(pedido.getSubtotal()),
                        formatearDinero(pedido.getDescuento()),
                        formatearDinero(pedido.getTotal()),
                        pedido.getEstado()
                });
            }

            if (pedidosCargados.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Todavía no hay pedidos registrados."
                );
            }

        } catch (SQLException | SecurityException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error al consultar pedidos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cargarDetallesSeleccionados() {

        int fila = tablaPedidos.getSelectedRow();

        modeloDetalles.setRowCount(0);

        if (fila == -1 || pedidosCargados == null) {
            return;
        }

        int idPedido = pedidosCargados.get(fila).getId();

        try {

            List<PedidoDetalleResumen> detalles =
                    pedidoServicio.consultarDetallesPedido(
                            administrador,
                            idPedido
                    );

            for (PedidoDetalleResumen detalle : detalles) {

                modeloDetalles.addRow(new Object[]{
                        detalle.getNombreProducto(),
                        detalle.getTipoProducto(),
                        detalle.getCaracteristica(),
                        detalle.getCantidad(),
                        formatearDinero(detalle.getPrecioUnitario()),
                        formatearDinero(detalle.getImporte())
                });
            }

        } catch (SQLException | SecurityException
                 | IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error al consultar detalles",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatearDinero(BigDecimal valor) {

        return "$ " + valor.toPlainString();
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setBackground(new Color(120, 78, 52));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }
}
