
package com.cafecontrol;

import com.cafecontrol.persistencia.ConexionBD;
import com.cafecontrol.servicio.ConfiguracionInicialServicio;
import com.cafecontrol.vista.VistaConfiguracionInicial;
import com.cafecontrol.vista.VistaLogin;

import javax.swing.*;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        System.out.println("Iniciando CafeControl...");

        SwingUtilities.invokeLater(() -> {

            try {

                ConexionBD.crearTablas();

                ConfiguracionInicialServicio servicio =
                        new ConfiguracionInicialServicio();

                if (servicio.necesitaConfiguracion()) {

                    new VistaConfiguracionInicial().setVisible(true);

                } else {

                    new VistaLogin().setVisible(true);
                }

            } catch (SQLException e) {

                JOptionPane.showMessageDialog(
                        null,
                        "No se pudo iniciar CafeControl: " + e.getMessage(),
                        "Error de inicio",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
