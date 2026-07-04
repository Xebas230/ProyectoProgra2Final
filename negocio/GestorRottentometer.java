package negocio;

import modelo.Componente;

public class GestorRottentometer {

    public double calcularPuntuacionPonderada(Componente comp) {
        // Caso 1: Nadie ha calificado el componente aún
        if (comp.getCalificacionesExpertos().isEmpty() && comp.getCalificacionesUsuarios().isEmpty()) {
            return 0.0;
        }

        // Calcular promedio de expertos (Escala 1 a 100)
        double sumaExpertos = 0;
        for (int nota : comp.getCalificacionesExpertos()) {
            sumaExpertos += nota;
        }
        boolean tieneExpertos = !comp.getCalificacionesExpertos().isEmpty();
        double promedioExpertos = tieneExpertos ? sumaExpertos / comp.getCalificacionesExpertos().size() : 0.0;

        // Calcular promedio de usuarios comunes (Escala 1 a 100)
        double sumaUsuarios = 0;
        for (int nota : comp.getCalificacionesUsuarios()) {
            sumaUsuarios += nota;
        }
        boolean tieneUsuarios = !comp.getCalificacionesUsuarios().isEmpty();
        double promedioUsuarios = tieneUsuarios ? sumaUsuarios / comp.getCalificacionesUsuarios().size() : 0.0;

        // Caso 2: Hay calificaciones de ambos lados (Se aplica la ponderación estricta 70/30)
        if (tieneExpertos && tieneUsuarios) {
            return (promedioExpertos * 0.70) + (promedioUsuarios * 0.30);
        }

        // Caso 3: Solo los usuarios comunes han votado (Mantiene escala completa)
        if (tieneUsuarios) {
            return promedioUsuarios;
        }

        // Caso 4: Solo los expertos han votado (Mantiene escala completa)
        return promedioExpertos;
    }

    // Calcular índice de consumo energético (TDP / GHz) - Menor es mejor
    public double calcularIndiceConsumo(Componente comp) {
        if (comp.getFrecuencia() <= 0) return Double.MAX_VALUE;
        return comp.getTdp() / comp.getFrecuencia();
    }

    // Comparar dos componentes del mismo tipo - retorna 1 si comp1 es mejor, -1 si comp2 es mejor, 0 si son iguales
    public int compararComponentes(Componente comp1, Componente comp2) {
        if (!comp1.getTipoUso().equals(comp2.getTipoUso())) {
            return 0; // No se pueden comparar tipos diferentes
        }

        double score1 = calcularScoreComparacion(comp1);
        double score2 = calcularScoreComparacion(comp2);

        if (score1 > score2) {
            return 1;
        } else if (score2 > score1) {
            return -1;
        } else {
            return 0;
        }
    }


    public double calcularScoreComparacion(Componente comp) {
        double puntuacion = calcularPuntuacionPonderada(comp) / 100.0;
        
        // 35% por puntuación de usuarios
        double scorePuntuacion = puntuacion * 0.35;

        // 50% por eficiencia energética (índice de consumo: TDP/GHz)
        // Normalizar: menor consumo = mejor score
        double indiceConsumo = calcularIndiceConsumo(comp);
        // Referencia: consumo típico 50-200 W/GHz
        double scoreConsumo = Math.max(1.0 - (indiceConsumo / 200.0), 0.0) * 0.50;

        // 15% por precio (menor es mejor, invertido)
        double scorePrice = Math.max(1.0 - (comp.getPrecio() / 1000.0), 0.0) * 0.15;

        return (scorePuntuacion + scoreConsumo + scorePrice) * 100;
    }

    // Obtener detalles de comparación formateados
    public String obtenerDetallesComparacion(Componente comp1, Componente comp2) {
        double score1 = calcularScoreComparacion(comp1);
        double score2 = calcularScoreComparacion(comp2);
        double puntuacion1 = calcularPuntuacionPonderada(comp1);
        double puntuacion2 = calcularPuntuacionPonderada(comp2);
        double indiceConsumo1 = calcularIndiceConsumo(comp1);
        double indiceConsumo2 = calcularIndiceConsumo(comp2);

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════\n");
        sb.append("COMPARACIÓN DE COMPONENTES\n");
        sb.append("═══════════════════════════════════════════════════════════════\n\n");

        sb.append(String.format("%-30s | %-30s\n", comp1.getNombre(), comp2.getNombre()));
        sb.append("───────────────────────────────┼───────────────────────────────\n");

        sb.append(String.format("Marca: %-24s | Marca: %-24s\n", comp1.getMarca(), comp2.getMarca()));
        sb.append(String.format("Precio: $%-22.2f | Precio: $%-22.2f\n", comp1.getPrecio(), comp2.getPrecio()));
        sb.append(String.format("Frecuencia: %-21.2f GHz | Frecuencia: %-21.2f GHz\n", comp1.getFrecuencia(), comp2.getFrecuencia()));
        sb.append(String.format("TDP: %-28d W | TDP: %-28d W\n", comp1.getTdp(), comp2.getTdp()));
        sb.append(String.format("Índice Consumo: %-18.2f | Índice Consumo: %-18.2f\n", indiceConsumo1, indiceConsumo2));
        sb.append(String.format("Gama: %-26s | Gama: %-26s\n", comp1.getGama(), comp2.getGama()));
        sb.append(String.format("Puntuación Usuario: %-16.1f | Puntuación Usuario: %-16.1f\n", puntuacion1, puntuacion2));

        sb.append("───────────────────────────────┼───────────────────────────────\n");
        sb.append(String.format("SCORE FINAL: %.1f%%           | SCORE FINAL: %.1f%%\n", score1, score2));
        sb.append("═══════════════════════════════════════════════════════════════\n\n");

        int resultado = compararComponentes(comp1, comp2);
        if (resultado > 0) {
            sb.append("✓ ").append(comp1.getNombre()).append(" es MEJOR");
        } else if (resultado < 0) {
            sb.append("✓ ").append(comp2.getNombre()).append(" es MEJOR");
        } else {
            sb.append("= Ambos componentes tienen desempeño similar");
        }

        sb.append("\n\nPONDERACIÓN DE FACTORES:\n");
        sb.append("  • Eficiencia energética (TDP/GHz): 50%\n");
        sb.append("  • Precio: 15%\n");
        sb.append("  • Puntuación de usuarios: 35%\n");

        return sb.toString();
    }
}