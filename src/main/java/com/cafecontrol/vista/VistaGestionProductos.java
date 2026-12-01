
package com.cafecontrol.vista;

import com.cafecontrol.modelo.*;
import com.cafecontrol.servicio.CatalogoServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VistaGestionProductos extends JFrame {

    private final Usuario administrador;
    private final CatalogoServicio catalogoServicio;

    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtCaracteristica;
    private JComboBox<String> cmbTipo;

    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    private List<Producto> productosCargados = new ArrayList<>();

    public VistaGestionProductos(Usuario administrador) {

        this.administrador = administrador;
        this.catalogoServicio = new CatalogoServicio();

        setTitle("CafeControl - Gestión de productos");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        construirInterfaz();
        cargarProductos();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titulo = new JLabel(
                "Gestión de productos", SwingConstants.CENTER);

        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(new Color(91, 55, 35));

        principal.add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridLayout(4, 2, 10, 10));
        formulario.setBorder(
                BorderFactory.createTitledBorder("Datos del producto"));

        cmbTipo = new JComboBox<>(new String[]{"Bebida", "Comida"});
        txtNombre = new JTextField();
        txtPrecio = new JTextField();
        txtCaracteristica = new JTextField();

        formulario.add(new JLabel("Tipo:"));
        formulario.add(cmbTipo);

        formulario.add(new JLabel("Nombre:"));
        formulario.add(txtNombre);

        formulario.add(new JLabel("Precio (COP):"));
        formulario.add(txtPrecio);

        formulario.add(new JLabel("Tamaño o categoría:"));
        formulario.add(txtCaracteristica);

        cmbTipo.addActionListener(e -> actualizarEtiqueta());

        JButton btnRegistrar = crearBoton("Registrar producto");
        JButton btnActualizar = crearBoton("Guardar cambios");
        JButton btnLimpiar = crearBoton("Limpiar campos");
        JButton btnActualizarLista = crearBoton("Actualizar lista");

        JPanel botones = new JPanel(new GridLayout(2, 2, 10, 10));
        botones.add(btnRegistrar);
        botones.add(btnActualizar);
        botones.add(btnLimpiar);
        botones.add(btnActualizarLista);

        JPanel zonaSuperior = new JPanel(new BorderLayout(10, 10));
        zonaSuperior.add(formulario, BorderLayout.CENTER);
        zonaSuperior.add(botones, BorderLayout.SOUTH);

        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Tipo",
                    "Tamaño / Categoría", "Precio (COP)"}, 0) {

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
                BorderFactory.createTitledBorder("Productos registrados"));

        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.add(zonaSuperior, BorderLayout.NORTH);
        centro.add(desplazamiento, BorderLayout.CENTER);

        principal.add(centro, BorderLayout.CENTER);

        // Botón para regresar al panel principal
        JButton btnVolver =
                crearBoton("← Volver al panel principal");

        principal.add(btnVolver, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrarProducto());
        btnActualizar.addActionListener(e -> actualizarProducto());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnActualizarLista.addActionListener(e -> cargarProductos());

        btnVolver.addActionListener(e -> dispose());

        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProducto();
            }
        });

        add(principal);
        actualizarEtiqueta();
    }

    private void actualizarEtiqueta() {

        if (cmbTipo.getSelectedItem().equals("Bebida")) {
            txtCaracteristica.setToolTipText("Ejemplo: Mediano");
        } else {
            txtCaracteristica.setToolTipText("Ejemplo: Repostería");
        }
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);
        boton.setBackground(new Color(91, 55, 35));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);

        return boton;
    }

    private Producto construirProducto(int id) {

        String nombre = txtNombre.getText().trim();
        String precioTexto = txtPrecio.getText().trim();
        String caracteristica = txtCaracteristica.getText().trim();

        if (nombre.isEmpty() || precioTexto.isEmpty()
                || caracteristica.isEmpty()) {
            throw new IllegalArgumentException(
                    "Todos los campos son obligatorios.");
        }

        BigDecimal precio;

        try {
            precio = new BigDecimal(precioTexto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingresa un precio válido.");
        }

        if (cmbTipo.getSelectedItem().equals("Bebida")) {
            return new Bebida(id, nombre, precio, caracteristica);
        }

        return new Comida(id, nombre, precio, caracteristica);
    }

    private void registrarProducto() {

        try {

            Producto producto = construirProducto(0);

            catalogoServicio.agregarProducto(
                    administrador, producto);

            JOptionPane.showMessageDialog(
                    this, "Producto registrado correctamente.");

            limpiarCampos();
            cargarProductos();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this, e.getMessage(),
                    "Datos incorrectos", JOptionPane.WARNING_MESSAGE);

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this, "No se pudo registrar el producto: "
                            + e.getMessage());
        }
    }

    private void actualizarProducto() {

        int fila = tablaProductos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                    this, "Selecciona un producto de la tabla.");
            return;
        }

        try {

            Producto seleccionado = productosCargados.get(fila);

            Producto actualizado = construirProducto(
                    seleccionado.getId());

            catalogoServicio.actualizarProducto(
                    administrador, actualizado);

            JOptionPane.showMessageDialog(
                    this, "Producto actualizado correctamente.");

            limpiarCampos();
            cargarProductos();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this, e.getMessage(),
                    "Datos incorrectos", JOptionPane.WARNING_MESSAGE);

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this, "No se pudo actualizar el producto: "
                            + e.getMessage());
        }
    }

    private void cargarProductos() {

        try {

            productosCargados =
                    catalogoServicio.consultarProductos(administrador);

            modeloTabla.setRowCount(0);

            for (Producto producto : productosCargados) {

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

        } catch (SQLException | SecurityException e) {

            JOptionPane.showMessageDialog(
                    this, "No se pudieron cargar los productos: "
                            + e.getMessage());
        }
    }

    private void seleccionarProducto() {

        int fila = tablaProductos.getSelectedRow();

        if (fila == -1) {
            return;
        }

        Producto producto = productosCargados.get(fila);

        txtNombre.setText(producto.getNombre());
        txtPrecio.setText(producto.getPrecio().toPlainString());

        if (producto instanceof Bebida bebida) {
            cmbTipo.setSelectedItem("Bebida");
            txtCaracteristica.setText(bebida.getTamano());
        } else {
            Comida comida = (Comida) producto;
            cmbTipo.setSelectedItem("Comida");
            txtCaracteristica.setText(comida.getCategoria());
        }
    }

    private void limpiarCampos() {

        txtNombre.setText("");
        txtPrecio.setText("");
        txtCaracteristica.setText("");
        cmbTipo.setSelectedIndex(0);

        tablaProductos.clearSelection();
        txtNombre.requestFocus();
    }
}
