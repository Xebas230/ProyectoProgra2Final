package modelo;

public class Usuario extends Persona {
    private String rango; // "Usuario Novato" o "Crítico Experto"
    private int totalVotosUtiles;
    private java.util.ArrayList<String> notificaciones = new java.util.ArrayList<>();

    // El constructor invoca al constructor de la clase madre usando super()
    public Usuario(String username, String password, boolean esAdmin) {
        super(username, password, esAdmin);
        this.rango = esAdmin ? "Administrador de Sistema" : "Usuario Novato";
        this.totalVotosUtiles = 0;
    }

    // Añadir a los métodos de Usuario.java
    public java.util.ArrayList<String> getNotificaciones() { return notificaciones; }
    public void agregarNotificacion(String mensaje) { this.notificaciones.add(mensaje); }
    public void limpiarNotificaciones() { this.notificaciones.clear(); }
    public void agregarVotosUtiles(int cantidad) {
        if (cantidad > 0) { // Encapsulamiento: Validación de mutación de datos
            this.totalVotosUtiles += cantidad;
        }
        // UsuarioAdmin y UsuarioNormal
    }

    // Getters y Setters específicos de la clase hija
    public String getRango() { return rango; }
    public void setRango(String rango) { this.rango = rango; }
    public int getTotalVotosUtiles() { return totalVotosUtiles; }
    public void setTotalVotosUtiles(int votos) { this.totalVotosUtiles = votos; }
}