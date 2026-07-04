package modelo;

// Clase abstracta que encapsula los datos comunes de cualquier usuario del sistema
public abstract class Persona {
    protected String username;
    protected String password;
    protected boolean esAdmin;

    public Persona(String username, String password, boolean esAdmin) {
        this.username = username;
        this.password = password;
        this.esAdmin = esAdmin;
    }

    // MÉTODO AÑADIDO: Permite obtener el rango dinámicamente sin importar el tipo de Persona
    public abstract String getRango();

    // Getters y Setters encapsulados
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isEsAdmin() { return esAdmin; }
}