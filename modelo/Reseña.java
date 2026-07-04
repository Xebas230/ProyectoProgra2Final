package modelo;

public class Reseña {
    private Persona autor;
    private String titulo;
    private int calificacion; // Escala de 1 a 100
    private String comentario;
    private boolean verificadoPorAdmin;

    // Constructor estructurado exactamente para el orden del menú
    public Reseña(Persona autor, String titulo, int calificacion, String comentario) {
        this.autor = autor;
        this.titulo = titulo;
        this.calificacion = calificacion;
        this.comentario = comentario;
        this.verificadoPorAdmin = false;
    }

    // Getters y Setters
    public Persona getAutor() { return autor; }
    public void setAutor(Persona autor) { this.autor = autor; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public int getCalificacion() { return calificacion; }
    public void setCalificacion(int calificacion) { this.calificacion = calificacion; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public boolean isVerificadoPorAdmin() { return verificadoPorAdmin; }
    public void setVerificadoPorAdmin(boolean verificadoPorAdmin) { this.verificadoPorAdmin = verificadoPorAdmin; }
}