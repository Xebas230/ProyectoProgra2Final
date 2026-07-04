package modelo;

import java.util.ArrayList;

public class ComputadoraPreconfigurada {
    private String nombreModelo;
    private ArrayList<Componente> componentes;
    private double precioEnsamblado;

    // Constructor para mantener compatibilidad con código existente
    public ComputadoraPreconfigurada(String nombreModelo, Componente cpu, Componente gpu, double precioEnsamblado) {
        this.nombreModelo = nombreModelo;
        this.componentes = new ArrayList<>();
        this.componentes.add(cpu);
        this.componentes.add(gpu);
        this.precioEnsamblado = precioEnsamblado;
    }

    // Nuevo constructor con lista de componentes
    public ComputadoraPreconfigurada(String nombreModelo, ArrayList<Componente> componentes, double precioEnsamblado) {
        this.nombreModelo = nombreModelo;
        this.componentes = (componentes != null) ? componentes : new ArrayList<>();
        this.precioEnsamblado = precioEnsamblado;
    }

    // Getters y setters
    public String getNombreModelo() { return nombreModelo; }
    public ArrayList<Componente> getComponentes() { return componentes; }
    public double getPrecioEnsamblado() { return precioEnsamblado; }

    // Métodos de compatibilidad para código existente
    public Componente getCpu() { 
        return (componentes.size() > 0) ? componentes.get(0) : null; 
    }
    
    public Componente getGpu() { 
        return (componentes.size() > 1) ? componentes.get(1) : null; 
    }

    // Métodos para gestionar componentes
    public void agregarComponente(Componente componente) {
        if (componente != null && !componentes.contains(componente)) {
            componentes.add(componente);
        }
    }

    public void removerComponente(Componente componente) {
        componentes.remove(componente);
    }

    public int getCantidadComponentes() {
        return componentes.size();
    }
}