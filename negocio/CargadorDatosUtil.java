package negocio;

import modelo.ComponenteGaming;
import modelo.ComponenteOficina;

public class CargadorDatosUtil {

    public static void cargarHardwarePredeterminado(GestorComponentes gc) {
        // En lugar de usar el constructor genérico, usamos las subclases hijas de la Herencia
        gc.registrarComponente(new ComponenteGaming("Intel i9 14900K", "Intel", 580.0, 5.8, "Raptor Lake", 125));
        gc.registrarComponente(new ComponenteGaming("Ryzen 5 5600X", "AMD", 160.0, 3.7, "Zen 3", 65));
        gc.registrarComponente(new ComponenteOficina("Intel i3 12100F", "Intel", 95.0, 3.3, "Alder Lake", 60));
    }

    public static void cargarCatalogoPCs(GestorCombinaciones gcom, GestorComponentes gc) {
        if (gc.getListaComponentes().size() >= 2) {
            var cpuHigh = gc.getListaComponentes().get(0);
            var cpuLow = gc.getListaComponentes().get(2);

            gcom.registrarPCPreconfigurada("Gamer Ultra Pro 2026", cpuHigh, cpuHigh, 2500.0);
            gcom.registrarPCPreconfigurada("Oficina Económica", cpuLow, cpuLow, 450.0);
        }
    }
}