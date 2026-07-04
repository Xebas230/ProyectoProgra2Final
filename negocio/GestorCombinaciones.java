package negocio;

import modelo.Componente;
import modelo.ComputadoraPreconfigurada;
import java.util.ArrayList;

public class GestorCombinaciones {
    private ArrayList<ComputadoraPreconfigurada> pcsPredeterminadas;

    // Constantes de negocio para los rangos de precio mínimos por enfoque
    private static final double PRECIO_MIN_GAMING = 150.0;
    private static final double PRECIO_MIN_OFICINA = 40.0;

    public GestorCombinaciones() {
        this.pcsPredeterminadas = new ArrayList<>();
    }

    public void registrarPCPreconfigurada(String nombre, Componente cpu, Componente gpu, double precio) {
        pcsPredeterminadas.add(new ComputadoraPreconfigurada(nombre, cpu, gpu, precio));
    }

    /**
     * Evalúa el presupuesto y el enfoque deseado por el usuario.
     * Imprime recomendaciones dinámicas en la consola según las restricciones financieras.
     */
    public String analizarPresupuestoYEnfoque(double efectivo, String enfoqueDeseado, GestorComponentes gc) {
        StringBuilder sb = new StringBuilder();
        double precioMinimoRequerido = enfoqueDeseado.equalsIgnoreCase("Gaming") ? PRECIO_MIN_GAMING : PRECIO_MIN_OFICINA;

        if (efectivo < precioMinimoRequerido) {
            sb.append("[PRESUPUESTO INSUFICIENTE] El monto de $").append(efectivo)
                    .append(" no es suficiente para la categoría '").append(enfoqueDeseado).append("'.\n");

            if (enfoqueDeseado.equalsIgnoreCase("Gaming") && efectivo >= PRECIO_MIN_OFICINA) {
                sb.append("[RECOMENDACIÓN] Deberías orientar tu búsqueda hacia 'Oficina / Productividad Básica'.\n");
                sb.append(obtenerSugerenciaAlternativa("Oficina", efectivo, gc));
            } else {
                sb.append("[SISTEMA] El presupuesto es demasiado bajo incluso para configuraciones básicas.");
            }
            return sb.toString();
        }

        Componente mejorOpcion = null;
        for (Componente comp : gc.getListaComponentes()) {
            if (comp.getTipoUso().equalsIgnoreCase(enfoqueDeseado) && comp.getPrecio() <= efectivo) {
                if (mejorOpcion == null || comp.getPrecio() > mejorOpcion.getPrecio()) {
                    mejorOpcion = comp;
                }
            }
        }

        if (mejorOpcion != null) {
            sb.append("[COMPATIBLE] Tu presupuesto cubre la categoría '").append(enfoqueDeseado).append("'.\n")
                    .append("-> Recomendado: ").append(mejorOpcion.getNombre()).append(" (").append(mejorOpcion.getMarca()).append(")\n")
                    .append("   Precio: $").append(mejorOpcion.getPrecio()).append(" | Frecuencia: ").append(mejorOpcion.getFrecuencia()).append(" GHz");
        } else {
            sb.append("[AVISO] Presupuesto en rango, pero no hay componentes de '").append(enfoqueDeseado).append("' por debajo de $").append(efectivo).append(".\n");
            String otraCategoria = enfoqueDeseado.equalsIgnoreCase("Gaming") ? "Oficina" : "Gaming";
            sb.append("Buscando alternativas en '").append(otraCategoria).append("'...\n");
            sb.append(obtenerSugerenciaAlternativa(otraCategoria, efectivo, gc));
        }
        return sb.toString();
    }

    private String obtenerSugerenciaAlternativa(String categoria, double efectivo, GestorComponentes gc) {
        Componente alternativa = null;
        for (Componente comp : gc.getListaComponentes()) {
            if (comp.getTipoUso().equalsIgnoreCase(categoria) && comp.getPrecio() <= efectivo) {
                if (alternativa == null || comp.getPrecio() > alternativa.getPrecio()) {
                    alternativa = comp;
                }
            }
        }
        if (alternativa != null) {
            return "-> Componente ajustable: " + alternativa.getNombre() + "\n   Precio: $" + alternativa.getPrecio() + " (Sobra: $" + (efectivo - alternativa.getPrecio()) + ")";
        } else {
            return "-> No se encontraron componentes alternativos por debajo del presupuesto.";
        }
    }

    // Método auxiliar para buscar hardware económico ajustable de una categoría específica
    private void sugerirComponenteMasBaratoDeCategoria(String categoria, double efectivo, GestorComponentes gc) {
        Componente alternativa = null;
        for (Componente comp : gc.getListaComponentes()) {
            if (comp.getTipoUso().equalsIgnoreCase(categoria) && comp.getPrecio() <= efectivo) {
                if (alternativa == null || comp.getPrecio() > alternativa.getPrecio()) {
                    alternativa = comp;
                }
            }
        }

        if (alternativa != null) {
            System.out.println("-> Componente ajustable encontrado: " + alternativa.getNombre() + " [" + alternativa.getTipoUso() + "]");
            System.out.println("   Precio: $" + alternativa.getPrecio() + " (Te sobrarían $" + (efectivo - alternativa.getPrecio()) + ")");
        } else {
            System.out.println("-> No se encontraron componentes alternativos disponibles por debajo de tu presupuesto actual.");
        }
    }

    public ArrayList<ComputadoraPreconfigurada> getPcsPredeterminadas() {
        return pcsPredeterminadas;
    }
}
