package negocio;

import modelo.Usuario;
import modelo.Componente;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PersistenciaManager {
    private static final String DATA_DIR = "data";
    private static final String USUARIOS_FILE = "data/usuarios.txt";
    private static final String COMPONENTES_FILE = "data/componentes.txt";
    private static final String SOLICITUDES_FILE = "data/solicitudes.txt";
    private static final String NOTIFICACIONES_DIR = "data/notificaciones";

    static {
        crearDirectorios();
    }

    private static void crearDirectorios() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            Files.createDirectories(Paths.get(NOTIFICACIONES_DIR));
        } catch (IOException e) {
            System.err.println("Error creando directorios: " + e.getMessage());
        }
    }

    // Guardar notificaciones de un usuario
    public static void guardarNotificaciones(String username, ArrayList<String> notificaciones) {
        try {
            String filePath = NOTIFICACIONES_DIR + "/" + username.toLowerCase() + ".txt";
            Files.write(Paths.get(filePath), notificaciones, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            System.err.println("Error guardando notificaciones: " + e.getMessage());
        }
    }

    // Cargar notificaciones de un usuario
    public static ArrayList<String> cargarNotificaciones(String username) {
        ArrayList<String> notificaciones = new ArrayList<>();
        try {
            String filePath = NOTIFICACIONES_DIR + "/" + username.toLowerCase() + ".txt";
            if (Files.exists(Paths.get(filePath))) {
                notificaciones = new ArrayList<>(Files.readAllLines(Paths.get(filePath)));
            }
        } catch (IOException e) {
            System.err.println("Error cargando notificaciones: " + e.getMessage());
        }
        return notificaciones;
    }

    // Limpiar notificaciones de un usuario
    public static void limpiarNotificaciones(String username) {
        try {
            String filePath = NOTIFICACIONES_DIR + "/" + username.toLowerCase() + ".txt";
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            System.err.println("Error limpiando notificaciones: " + e.getMessage());
        }
    }

    // Guardar usuarios
    public static void guardarUsuarios(ArrayList<Usuario> usuarios) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USUARIOS_FILE))) {
            for (Usuario u : usuarios) {
                writer.println(u.getUsername() + "|" + u.getPassword() + "|" + u.isEsAdmin() + "|" + u.getRango() + "|" + u.getTotalVotosUtiles());
            }
        } catch (IOException e) {
            System.err.println("Error guardando usuarios: " + e.getMessage());
        }
    }

    // Cargar usuarios
    public static ArrayList<Usuario> cargarUsuarios() {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        try {
            if (Files.exists(Paths.get(USUARIOS_FILE))) {
                for (String linea : Files.readAllLines(Paths.get(USUARIOS_FILE))) {
                    String[] partes = linea.split("\\|");
                    if (partes.length >= 2) {
                        String username = partes[0];
                        String password = partes[1];
                        boolean esAdmin = partes.length > 2 ? Boolean.parseBoolean(partes[2]) : false;
                        String rango = partes.length > 3 ? partes[3] : "Usuario Novato";
                        int votosUtiles = partes.length > 4 ? Integer.parseInt(partes[4]) : 0;

                        Usuario u = new Usuario(username, password, esAdmin);
                        u.setRango(rango);
                        u.setTotalVotosUtiles(votosUtiles);
                        
                        // Cargar notificaciones del usuario
                        ArrayList<String> notificaciones = cargarNotificaciones(username);
                        for (String notif : notificaciones) {
                            u.agregarNotificacion(notif);
                        }
                        
                        usuarios.add(u);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error cargando usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    // Guardar componentes
    public static void guardarComponentes(ArrayList<Componente> componentes, String archivo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(archivo))) {
            for (Componente c : componentes) {
                String proponente = c.getProponente() != null ? c.getProponente().getUsername() : "SISTEMA";
                writer.println(c.getNombre() + "|" + c.getMarca() + "|" + c.getPrecio() + "|" + 
                             c.getFrecuencia() + "|" + c.getArquitectura() + "|" + c.getTdp() + "|" + 
                             c.getTipoUso() + "|" + c.getGama() + "|" + proponente);
            }
        } catch (IOException e) {
            System.err.println("Error guardando componentes: " + e.getMessage());
        }
    }

    // Método auxiliar para guardar directamente
    public static void guardarComponentesCatalogo(ArrayList<Componente> componentes) {
        guardarComponentes(componentes, COMPONENTES_FILE);
    }

    public static void guardarComponentesSolicitudes(ArrayList<Componente> solicitudes) {
        guardarComponentes(solicitudes, SOLICITUDES_FILE);
    }
}
