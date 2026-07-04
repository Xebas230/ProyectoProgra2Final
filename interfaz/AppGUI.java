package interfaz;

import negocio.*;
import interfaz.UIStyle;

public class AppGUI {
    public static void main(String[] args) {
        GestorComponentes gc = new GestorComponentes();
        GestorRottentometer gr = new GestorRottentometer();
        GestorCombinaciones gcom = new GestorCombinaciones();
        GestorUsuarios gu = new GestorUsuarios();

        CargadorDatosUtil.cargarHardwarePredeterminado(gc);
        CargadorDatosUtil.cargarCatalogoPCs(gcom, gc);

        // Aplicar estilo global
        UIStyle.apply();

        // Ejecución de la ventana en el hilo de eventos de Swing
        javax.swing.SwingUtilities.invokeLater(() -> {
            new VentanaLogin(gu, gc, gcom, gr).setVisible(true);
        });
    }
}