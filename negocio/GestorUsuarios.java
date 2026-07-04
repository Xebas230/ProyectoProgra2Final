package negocio;

import modelo.Usuario;
import java.util.ArrayList;

public class GestorUsuarios {
    private ArrayList<Usuario> listaUsuarios;

    public GestorUsuarios() {
        // Cargar usuarios de archivos si existen, sino crear admin por defecto
        this.listaUsuarios = PersistenciaManager.cargarUsuarios();
        if (this.listaUsuarios.isEmpty()) {
            this.listaUsuarios.add(new Usuario("admin", "admin123", true));
            guardarUsuarios();
        }
    }

    public Usuario iniciarSesion(String username, String password) {
        for (Usuario u : listaUsuarios) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    public boolean existeUsuario(String username) {
        for (Usuario u : listaUsuarios) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    public Usuario registrarUsuario(String username, String password) {
        if (existeUsuario(username)) {
            return null;
        }
        Usuario nuevo = new Usuario(username, password, false);
        listaUsuarios.add(nuevo);
        guardarUsuarios();
        return nuevo;
    }

    public boolean validarTextoReseña(String texto) {
        String txt = texto.toLowerCase();
        int criteriosTecnicos = 0;

        if (txt.contains("ghz")) criteriosTecnicos++;
        if (txt.contains("gb") || txt.contains("vram")) criteriosTecnicos++;
        if (txt.contains("tdp") || txt.contains("watts") || txt.contains("w")) criteriosTecnicos++;
        if (txt.contains("núcleos") || txt.contains("cores")) criteriosTecnicos++;

        return criteriosTecnicos >= 3;
    }

    public boolean verificarPromocionAutomatica(Usuario user) {
        if (user.getTotalVotosUtiles() >= 20 && user.getRango().equals("Usuario Novato")) {
            user.setRango("Crítico Experto");
            guardarUsuarios();
            return true;
        }
        return false;
    }

    public boolean recuperarContrasena(String username) {
        for (Usuario u : listaUsuarios) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                String nueva = username + ";1";
                u.setPassword(nueva);
                guardarUsuarios();
                return true;
            }
        }
        return false;
    }

    public void guardarUsuarios() {
        PersistenciaManager.guardarUsuarios(listaUsuarios);
    }

    public void guardarNotificacionesUsuario(Usuario user) {
        PersistenciaManager.guardarNotificaciones(user.getUsername(), user.getNotificaciones());
    }

    public ArrayList<Usuario> getListaUsuarios() { 
        return listaUsuarios; 
    }
}