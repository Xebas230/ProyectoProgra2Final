package modelo;

import java.util.ArrayList;
// Metodo Mostrar
public class Componente {
    private String nombre;
    private String marca;
    private double precio;
    private double frecuencia;
    private String arquitectura;
    private int tdp;
    private String gama;
    private String tipoUso;
    private ArrayList<Integer> calificacionesExpertos;
    private ArrayList<Integer> calificacionesUsuarios;
    private ArrayList<Reseña> reseñas;
    private Usuario proponente;

    public Componente(String nombre, String marca, double precio, double frecuencia, String arquitectura, int tdp, String tipoUso) {
        this.nombre = nombre;
        this.marca = marca;
        this.precio = precio;
        this.frecuencia = frecuencia;
        this.arquitectura = arquitectura;
        this.tdp = tdp;
        this.tipoUso = tipoUso;
        this.gama = "Sin Clasificar";
        this.calificacionesExpertos = new ArrayList<>();
        this.calificacionesUsuarios = new ArrayList<>();
        this.reseñas = new ArrayList<>();
    }

    // CORREGIDO: Extrae el rango navegando al objeto Persona
    public void agregarReseña(Reseña r) {
        this.reseñas.add(r);

        String rango = r.getAutor().getRango(); // Navegación orientada a objetos

        if (rango.equals("Crítico Experto") || rango.contains("Administrador")) {
            this.calificacionesExpertos.add(r.getCalificacion());
        } else {
            this.calificacionesUsuarios.add(r.getCalificacion());
        }
    }

    // Añadir a los métodos de Componente.java
    public Usuario getProponente() { return proponente; }
    public void setProponente(Usuario proponente) { this.proponente = proponente; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public double getFrecuencia() { return frecuencia; }
    public void setFrecuencia(double frecuencia) { this.frecuencia = frecuencia; }

    public String getArquitectura() { return arquitectura; }
    public void setArquitectura(String arquitectura) { this.arquitectura = arquitectura; }

    public int getTdp() { return tdp; }
    public void setTdp(int tdp) { this.tdp = tdp; }

    public String getGama() { return gama; }
    public void setGama(String gama) { this.gama = gama; }

    public String getTipoUso() { return tipoUso; }
    public void setTipoUso(String tipoUso) { this.tipoUso = tipoUso; }

    public ArrayList<Integer> getCalificacionesExpertos() { return calificacionesExpertos; }
    public ArrayList<Integer> getCalificacionesUsuarios() { return calificacionesUsuarios; }
    public ArrayList<Reseña> getReseñas() { return reseñas; }
}