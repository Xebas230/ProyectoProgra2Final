package modelo;

public class ComponenteOficina extends Componente {
    private boolean esEcoAmigable; // Consumo eficiente de energía

    public ComponenteOficina(String nombre, String marca, double precio, double frecuencia, String arquitectura, int tdp) {
        // Hereda de Componente y define automáticamente su tipo de uso como "Oficina"
        super(nombre, marca, precio, frecuencia, arquitectura, tdp, "Oficina");
        this.esEcoAmigable = tdp < 70; // Encapsula la lógica de ahorro energético
    }

    public boolean isEsEcoAmigable() { return esEcoAmigable; }
}
