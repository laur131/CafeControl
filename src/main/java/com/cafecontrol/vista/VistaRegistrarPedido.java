
package com.cafecontrol.vista;

import com.cafecontrol.modelo.*;
import com.cafecontrol.servicio.CatalogoServicio;
import com.cafecontrol.servicio.PedidoServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class VistaRegistrarPedido extends JFrame {

    private final Usuario operario;
    private final CatalogoServicio catalogoServicio;
    private final PedidoServicio pedidoServicio;

    private Pedido pedido;

    private JComboBox<Producto> cmbProductos;
    private JSpinner spnCantidad;
    private JTable tablaPedido;
    private DefaultTableModel modeloTabla;

    private JLabel lblSubtotal;
    private JLabel lblDescuento;
    private JLabel lblTotal;

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("es-CO"));

    public VistaRegistrarPedido(Usuario operario) {

        this.operario = operario;
        this.catalogoServicio = new CatalogoServicio();
        this.pedidoServicio = new PedidoServicio();
        this.pedido = new Pedido(0, operario);

        setTitle("CafeControl - Registrar pedido");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
        cargarProductos();
        actualizarResumen();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel(
                "Registrar nuevo pedido",
                SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(91, 55, 35));

        principal.add(titulo, BorderLayout.NORTH);

        JPanel seleccion = new JPanel(new GridBagLayout());
        seleccion.setBorder(
                BorderFactory.createTitledBorder("Agregar productos"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbProductos = new JComboBox<>();
        spnCantidad = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1));

        JButton btnAgregar = crearBoton("Agregar producto");

        gbc.gridx = 0;
        gbc.gridy = 0;
        seleccion.add(new JLabel("Producto:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        seleccion.add(cmbProductos, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        seleccion.add(new JLabel("Cantidad:"), gbc);

        gbc.gridx = 3;
        seleccion.add(spnCantidad, gbc);

        gbc.gridx = 4;
        seleccion.add(btnAgregar, gbc);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                    "ID", "Producto", "Tipo",
                    "Cantidad", "Precio unitario", "Importe"
                }, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaPedido = new JTable(modeloTabla);
        tablaPedido.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane desplazamiento = new JScrollPane(tablaPedido);
        desplazamiento.setBorder(
                BorderFactory.createTitledBorder("Detalle del pedido"));

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.add(seleccion, BorderLayout.NORTH);
        centro.add(desplazamiento, BorderLayout.CENTER);

        JPanel resumen = new JPanel(new GridLayout(3, 2, 10, 8));
        resumen.setBorder(
                BorderFactory.createTitledBorder("Resumen de compra"));

        lblSubtotal = new JLabel();
        lblDescuento = new JLabel();
        lblTotal = new JLabel();

        resumen.add(new JLabel("Subtotal:"));
        resumen.add(lblSubtotal);

        resumen.add(new JLabel("Descuento (10 %):"));
        resumen.add(lblDescuento);

        resumen.add(new JLabel("Total a pagar:"));
        resumen.add(lblTotal);

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 8));

        JButton btnModificar = crearBoton("Modificar cantidad");
        JButton btnQuitar = crearBoton("Quitar producto");
        JButton btnConfirmar = crearBoton("Confirmar pedido");
        JButton btnCancelar = crearBoton("Cancelar");

        botones.add(btnModificar);
        botones.add(btnQuitar);
        botones.add(btnConfirmar);
        botones.add(btnCancelar);

        JPanel inferior = new JPanel(new BorderLayout(10, 10));
        inferior.add(resumen, BorderLayout.CENTER);
        inferior.add(botones, BorderLayout.SOUTH);

        centro.add(inferior, BorderLayout.SOUTH);

        principal.add(centro, BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> agregarProducto());
        btnModificar.addActionListener(e -> modificarCantidad());
        btnQuitar.addActionListener(e -> quitarProducto());
        btnConfirmar.addActionListener(e -> confirmarPedido());
        btnCancelar.addActionListener(e -> dispose());

        add(principal);
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setBackground(new Color(91, 55, 35));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        return boton;
    }

    private void cargarProductos() {

        try {

            List<Producto> productos =
                    catalogoServicio.consultarProductos(operario);

            cmbProductos.removeAllItems();

            for (Producto producto : productos) {
                cmbProductos.addItem(producto);
            }

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los productos: "
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarProducto() {

        Producto producto =
                (Producto) cmbProductos.getSelectedItem();

        if (producto == null) {
            JOptionPane.showMessageDialog(
                    this, "No hay productos disponibles.");
            return;
        }

        int cantidad = (int) spnCantidad.getValue();

        try {

            pedido.agregarProducto(producto, cantidad);

            actualizarTabla();
            actualizarResumen();

            spnCantidad.setValue(1);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this, e.getMessage(),
                    "No se pudo agregar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void modificarCantidad() {

    int fila = tablaPedido.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Selecciona un producto de la tabla."
        );
        return;
    }

    PedidoItem detalle = pedido.getDetalles().get(fila);

    JSpinner selector = new JSpinner(
            new SpinnerNumberModel(
                    detalle.getCantidad(),
                    1,
                    100,
                    1
            )
    );

    int respuesta = JOptionPane.showConfirmDialog(
            this,
            selector,
            "Modificar cantidad",
            JOptionPane.OK_CANCEL_OPTION
    );

    if (respuesta != JOptionPane.OK_OPTION) {
        return;
    }

    int nuevaCantidad = (int) selector.getValue();

    try {
        pedido.modificarCantidad(
                detalle.getProducto().getId(),
                nuevaCantidad
        );

        actualizarTabla();
        actualizarResumen();

    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
}

    private void quitarProducto() {

        int fila = tablaPedido.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this, "Selecciona un producto de la tabla.");
            return;
        }

        PedidoItem detalle = pedido.getDetalles().get(fila);

        pedido.quitarProducto(
                detalle.getProducto().getId());

        actualizarTabla();
        actualizarResumen();
    }

    private void actualizarTabla() {

        modeloTabla.setRowCount(0);

        for (PedidoItem detalle : pedido.getDetalles()) {

            Producto producto = detalle.getProducto();

            modeloTabla.addRow(new Object[]{
                producto.getId(),
                producto.getNombre(),
                producto.getTipo(),
                detalle.getCantidad(),
                formatoMoneda.format(detalle.getPrecioUnitario()),
                formatoMoneda.format(detalle.calcularImporte())
            });
        }
    }

    private void actualizarResumen() {

        BigDecimal subtotal = pedido.calcularSubtotal();
        BigDecimal descuento =
                pedidoServicio.calcularDescuento(pedido);
        BigDecimal total =
                pedidoServicio.calcularTotal(pedido);

        lblSubtotal.setText(formatoMoneda.format(subtotal));
        lblDescuento.setText(formatoMoneda.format(descuento));
        lblTotal.setText(formatoMoneda.format(total));

        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(new Color(91, 55, 35));
    }

    private void confirmarPedido() {

        if (pedido.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Agrega al menos un producto antes de confirmar.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas confirmar y guardar este pedido?",
                "Confirmar pedido",
                JOptionPane.YES_NO_OPTION);

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            int idPedido = pedidoServicio.registrarPedido(pedido);

            JOptionPane.showMessageDialog(
                    this,
                    "Pedido registrado correctamente.\n"
                    + "Número de pedido: " + idPedido
                    + "\nTotal: "
                    + formatoMoneda.format(
                            pedidoServicio.calcularTotal(pedido)),
                    "Pedido confirmado",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();

        } catch (SQLException | SecurityException
                | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo registrar el pedido: "
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
