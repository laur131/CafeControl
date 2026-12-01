
package com.cafecontrol.vista;

import com.cafecontrol.modelo.Usuario;
import com.cafecontrol.servicio.UsuarioServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class VistaGestionUsuarios extends JFrame {

    private final Usuario administrador;
    private final UsuarioServicio usuarioServicio;

    private JTextField txtNombre;
    private JTextField txtNombreUsuario;
    private JPasswordField txtContrasena;

    private JTable tablaOperarios;
    private DefaultTableModel modeloTabla;

    private List<Usuario> operariosCargados;

    public VistaGestionUsuarios(Usuario administrador) {

        this.administrador = administrador;
        this.usuarioServicio = new UsuarioServicio();

        setTitle("CafeControl - Gestión de operarios");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        construirInterfaz();
        cargarOperarios();
    }

    private void construirInterfaz() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(245, 240, 232));
        principal.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel titulo = new JLabel(
                "Gestión de operarios",
                SwingConstants.CENTER
        );

        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setForeground(new Color(91, 55, 35));

        principal.add(titulo, BorderLayout.NORTH);

        // Formulario para registrar operarios

        JPanel formulario = new JPanel(new GridLayout(4, 2, 10, 10));
        formulario.setOpaque(false);
        formulario.setBorder(
                BorderFactory.createTitledBorder("Registrar nuevo operario")
        );

        txtNombre = new JTextField();
        txtNombreUsuario = new JTextField();
        txtContrasena = new JPasswordField();

        formulario.add(new JLabel("Nombre completo:"));
        formulario.add(txtNombre);

        formulario.add(new JLabel("Nombre de usuario:"));
        formulario.add(txtNombreUsuario);

        formulario.add(new JLabel("Contraseña inicial:"));
        formulario.add(txtContrasena);

        JButton btnRegistrar = crearBoton("Registrar operario");
        JButton btnLimpiar = crearBoton("Limpiar campos");

        formulario.add(btnRegistrar);
        formulario.add(btnLimpiar);

        // Tabla de operarios

        modeloTabla = new DefaultTableModel(
                new Object[]{
                        "ID",
                        "Nombre",
                        "Usuario",
                        "Estado",
                        "Cambio de contraseña"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOperarios = new JTable(modeloTabla);
        tablaOperarios.setRowHeight(25);
        tablaOperarios.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane desplazamiento = new JScrollPane(tablaOperarios);

        JPanel panelCentral = new JPanel(new BorderLayout(10, 15));
        panelCentral.setOpaque(false);
        panelCentral.add(formulario, BorderLayout.NORTH);
        panelCentral.add(desplazamiento, BorderLayout.CENTER);

        principal.add(panelCentral, BorderLayout.CENTER);

        // Botones de administración

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );
        botones.setOpaque(false);

        JButton btnActivar = crearBoton("Activar cuenta");
        JButton btnDesactivar = crearBoton("Desactivar cuenta");
        JButton btnActualizar = crearBoton("Actualizar lista");
        JButton btnVolver = crearBoton("Volver al panel");

        botones.add(btnActivar);
        botones.add(btnDesactivar);
        botones.add(btnActualizar);
        botones.add(btnVolver);

        principal.add(botones, BorderLayout.SOUTH);

        // Acciones

        btnRegistrar.addActionListener(e -> registrarOperario());

        btnLimpiar.addActionListener(e -> limpiarCampos());

        btnActivar.addActionListener(e -> cambiarEstado(true));

        btnDesactivar.addActionListener(e -> cambiarEstado(false));

        btnActualizar.addActionListener(e -> cargarOperarios());

        btnVolver.addActionListener(e -> dispose());

        add(principal);
    }

    private void registrarOperario() {

        String nombre = txtNombre.getText().trim();
        String nombreUsuario = txtNombreUsuario.getText().trim();
        char[] caracteres = txtContrasena.getPassword();
        String contrasena = new String(caracteres);

        try {

            usuarioServicio.crearOperario(
                    administrador,
                    nombre,
                    nombreUsuario,
                    contrasena
            );

            JOptionPane.showMessageDialog(
                    this,
                    "El operario fue registrado correctamente."
            );

            limpiarCampos();
            cargarOperarios();

        } catch (SQLException | IllegalArgumentException
                 | SecurityException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "No se pudo registrar el operario",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            java.util.Arrays.fill(caracteres, '\0');
        }
    }

    private void cargarOperarios() {

        try {

            operariosCargados =
                    usuarioServicio.consultarOperarios(administrador);

            modeloTabla.setRowCount(0);

            for (Usuario operario : operariosCargados) {

                String estado = operario.isActivo()
                        ? "Activo"
                        : "Inactivo";

                String cambioContrasena =
                        operario.debeCambiarContrasena()
                                ? "Pendiente"
                                : "Completado";

                modeloTabla.addRow(new Object[]{
                        operario.getId(),
                        operario.getNombre(),
                        operario.getNombreUsuario(),
                        estado,
                        cambioContrasena
                });
            }

        } catch (SQLException | SecurityException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error al consultar operarios",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cambiarEstado(boolean activar) {

        int fila = tablaOperarios.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un operario de la tabla."
            );

            return;
        }

        int idUsuario = (int) modeloTabla.getValueAt(fila, 0);

        Usuario seleccionado = operariosCargados.stream()
                .filter(usuario -> usuario.getId() == idUsuario)
                .findFirst()
                .orElse(null);

        if (seleccionado == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se encontró el operario seleccionado."
            );
            return;
        }

        if (seleccionado.isActivo() == activar) {

            JOptionPane.showMessageDialog(
                    this,
                    activar
                            ? "La cuenta ya se encuentra activa."
                            : "La cuenta ya se encuentra desactivada."
            );

            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                activar
                        ? "¿Desea activar esta cuenta?"
                        : "¿Desea desactivar esta cuenta?",
                "Confirmar acción",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            usuarioServicio.cambiarEstadoUsuario(
                    administrador,
                    idUsuario,
                    activar
            );

            JOptionPane.showMessageDialog(
                    this,
                    activar
                            ? "La cuenta fue activada."
                            : "La cuenta fue desactivada."
            );

            cargarOperarios();

        } catch (SQLException | IllegalArgumentException
                 | SecurityException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error al modificar la cuenta",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void limpiarCampos() {

        txtNombre.setText("");
        txtNombreUsuario.setText("");
        txtContrasena.setText("");

        txtNombre.requestFocus();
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
