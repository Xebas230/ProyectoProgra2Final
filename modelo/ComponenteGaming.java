package modelo;

public class ComponenteGaming extends Componente {
    private boolean soportaOverclock;

    public ComponenteGaming(String nombre, String marca, double precio, double frecuencia, String arquitectura, int tdp) {
        // Hereda de Componente y define automáticamente su tipo de uso como "Gaming"
        super(nombre, marca, precio, frecuencia, arquitectura, tdp, "Gaming");
        this.soportaOverclock = frecuencia > 4.0; // Lógica encapsulada automática
    }

    public boolean isSoportaOverclock() { return soportaOverclock; }
}
