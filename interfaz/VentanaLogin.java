package interfaz;

import javax.swing.*;
import java.awt.*;
import negocio.*;
import modelo.Usuario;

public class VentanaLogin extends JFrame {
    private GestorUsuarios gu;
    private GestorComponentes gc;
    private GestorCombinaciones gcom;
    private GestorRottentometer gr;

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private RoundedButton btnLogin, btnInvitado;

    public VentanaLogin(GestorUsuarios gu, GestorComponentes gc, GestorCombinaciones gcom, GestorRottentometer gr) {
        this.gu = gu;
        this.gc = gc;
        this.gcom = gcom;
        this.gr = gr;

        setTitle("PC Foundry - Autenticación");
        setSize(420, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        construirInterfaz();
    }

    private void construirInterfaz() {
        setContentPane(new GradientPanel());
        setLayout(new BorderLayout());

        JPanel containerPanel = new JPanel();
        containerPanel.setLayout(new BoxLayout(containerPanel, BoxLayout.Y_AXIS));
        containerPanel.setOpaque(false);
        containerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Zona de links accionables (arriba)
        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        linksPanel.setOpaque(false);

        LinkLabel linkRegistro = new LinkLabel("¿No tienes cuenta? Registrate aquí", Color.decode("#1A365D"), Color.decode("#13334F"));
        linkRegistro.addActionListener(e -> mostrarDialogoRegistro());

        linksPanel.add(linkRegistro);
        containerPanel.add(linksPanel);
        containerPanel.add(Box.createVerticalStrut(15));

        // Formulario (centro)
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 12));
        formPanel.setOpaque(false);

        formPanel.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        formPanel.add(txtUsuario);

        formPanel.add(new JLabel("Contraseña:"));
        txtContrasena = new JPasswordField();
        formPanel.add(txtContrasena);

        containerPanel.add(formPanel);
        containerPanel.add(Box.createVerticalStrut(8));

        // Link "Olvidé contraseña" bajo el campo de contraseña
        JPanel forgotPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        forgotPanel.setOpaque(false);

        LinkLabel linkOlvide = new LinkLabel("¿Olvidaste tu contraseña?", Color.decode("#1A365D"), Color.decode("#13334F"));
        linkOlvide.addActionListener(e -> mostrarDialogoRecuperacion());

        forgotPanel.add(linkOlvide);
        containerPanel.add(forgotPanel);
        containerPanel.add(Box.createVerticalStrut(20));

        // Botones de acción (abajo)
        JPanel botonesPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        botonesPanel.setOpaque(false);

        btnLogin = new RoundedButton("Iniciar Sesión", Color.decode("#C740C4"), UIStyle.LIGHT);
        btnLogin.addActionListener(e -> handleLogin());

        btnInvitado = new RoundedButton("Entrar como Invitado", Color.decode("#34688A"), UIStyle.LIGHT);
        btnInvitado.addActionListener(e -> abrirMenuPrincipal(null));

        botonesPanel.add(btnLogin);
        botonesPanel.add(btnInvitado);
        containerPanel.add(botonesPanel);

        add(containerPanel, BorderLayout.CENTER);
    }

    private void handleLogin() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtContrasena.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe ingresar usuario y contraseña.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario u = gu.iniciarSesion(user, pass);
        if (u != null) {
            abrirMenuPrincipal(u);
        } else {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas.", "Error", JOptionPane.ERROR_MESSAGE);
            txtContrasena.setText("");
        }
    }

    private void mostrarDialogoRegistro() {
        JDialog dialog = new JDialog(this, "Registrar Nueva Cuenta", true);
        dialog.setSize(350, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setContentPane(new GradientPanel());
        dialog.getContentPane().setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField nuevoUsuario = new JTextField();
        JPasswordField nuevaContraseña = new JPasswordField();

        panel.add(new JLabel("Nuevo Usuario:"));
        panel.add(nuevoUsuario);
        panel.add(new JLabel("Contraseña (min 8):"));
        panel.add(nuevaContraseña);

        JButton btnRegistrar = new JButton("Registrar");
        btnRegistrar.addActionListener(e -> {
            String user = nuevoUsuario.getText().trim();
            String pass = new String(nuevaContraseña.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Debe completar todos los campos.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (pass.length() < 8) {
                JOptionPane.showMessageDialog(dialog, "La contraseña debe tener al menos 8 caracteres.", "Seguridad", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Usuario u = gu.registrarUsuario(user, pass);
            if (u != null) {
                JOptionPane.showMessageDialog(dialog, "Registro exitoso. Ya puede iniciar sesión.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "El nombre de usuario ya está en uso.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.getContentPane().add(panel, BorderLayout.CENTER);
        dialog.getContentPane().add(btnRegistrar, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void mostrarDialogoRecuperacion() {
        JDialog dialog = new JDialog(this, "Recuperar Contraseña", true);
        dialog.setSize(320, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setContentPane(new GradientPanel());
        dialog.getContentPane().setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(1, 2, 5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField usuario = new JTextField();
        panel.add(new JLabel("Usuario:"));
        panel.add(usuario);

        JButton btnRecuperar = new JButton("Recuperar");
        btnRecuperar.addActionListener(e -> {
            String user = usuario.getText().trim();
            if (user.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Ingrese el nombre de usuario.", "Campo vacío", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean ok = gu.recuperarContrasena(user);
            if (ok) {
                String nueva = user + ";1";
                JOptionPane.showMessageDialog(dialog, "Contraseña restablecida. La nueva contraseña es: " + nueva, "Recuperación exitosa", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Usuario no encontrado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.getContentPane().add(panel, BorderLayout.CENTER);
        dialog.getContentPane().add(btnRecuperar, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void abrirMenuPrincipal(Usuario usuario) {
        this.dispose();
        new VentanaPrincipal(usuario, gu, gc, gcom, gr).setVisible(true);
    }
}