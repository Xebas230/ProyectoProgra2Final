package interfaz;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import negocio.*;
import modelo.*;

public class VentanaPrincipal extends JFrame {
    private Usuario usuarioLogueado;
    private GestorUsuarios gu;
    private GestorComponentes gc;
    private GestorCombinaciones gcom;
    private GestorRottentometer gr;

    private SidebarMenu sidebar;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    
    // Referencias para actualizar catálogo dinámicamente
    private JTable tablaCatalogo;
    private DefaultTableModel modeloCatalogo;

    public VentanaPrincipal(Usuario usuarioLogueado, GestorUsuarios gu, GestorComponentes gc, GestorCombinaciones gcom, GestorRottentometer gr) {
        this.usuarioLogueado = usuarioLogueado;
        this.gu = gu;
        this.gc = gc;
        this.gcom = gcom;
        this.gr = gr;

        setTitle("PC Foundry - Sistema de Hardware");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));
        construirInterfaz();
        verificarNotificacionesPendientes();
    }

    private void verificarNotificacionesPendientes() {
        if (usuarioLogueado != null && !usuarioLogueado.getNotificaciones().isEmpty()) {
            StringBuilder alertas = new StringBuilder("╔════════════════════════════════════════╗\n");
            alertas.append("║    NOTIFICACIONES DE TUS SOLICITUDES    ║\n");
            alertas.append("╚════════════════════════════════════════╝\n\n");
            
            int aprobados = 0, rechazados = 0;
            for (String msj : usuarioLogueado.getNotificaciones()) {
                if (msj.contains("APROBADO")) {
                    alertas.append("✅ ").append(msj).append("\n");
                    aprobados++;
                } else if (msj.contains("RECHAZADO")) {
                    alertas.append("❌ ").append(msj).append("\n");
                    rechazados++;
                } else {
                    alertas.append("ℹ️  ").append(msj).append("\n");
                }
            }
            
            alertas.append("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            alertas.append("Resumen: ").append(aprobados).append(" aprobados, ").append(rechazados).append(" rechazados");
            
            JOptionPane.showMessageDialog(this, alertas.toString(), "📬 Notificaciones Pendientes", JOptionPane.INFORMATION_MESSAGE);
            usuarioLogueado.limpiarNotificaciones();
            gu.guardarNotificacionesUsuario(usuarioLogueado);
        }
    }

    private void construirInterfaz() {
        setContentPane(new GradientPanel());
        setLayout(new BorderLayout());

        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInfo.setOpaque(false);
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String info = (usuarioLogueado == null) ? "Modo: Invitado" : "Usuario: " + usuarioLogueado.getUsername() + " (" + usuarioLogueado.getRango() + ")";
        panelInfo.add(new JLabel(info));

        if (usuarioLogueado != null) {
            RoundedButton btnCambiarPass = new RoundedButton("Cambiar Contraseña", UIStyle.LIGHT, UIStyle.PRIMARY);
            panelInfo.add(btnCambiarPass);
            btnCambiarPass.addActionListener(ev -> mostrarDialogoCambiarContraseña());
        }
        add(panelInfo, BorderLayout.NORTH);

        sidebar = new SidebarMenu();
        construirMenuItems();
        add(sidebar, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        contentPanel.add(crearVistaCatalogo(), "catalogo");
        contentPanel.add(crearVistaVacia(), "vacia");

        if (usuarioLogueado != null) {
            if (usuarioLogueado.isEsAdmin()) {
                contentPanel.add(crearVistaAuditoria(), "auditoria");
                contentPanel.add(crearVistaInyectar(), "inyectar");
            } else {
                contentPanel.add(crearVistaProponer(), "proponer");
                contentPanel.add(crearVistaResena(), "resena");
                contentPanel.add(crearVistaPresupuesto(), "presupuesto");
            }
        }

        // Envolver contentPanel con degradado
        JPanel contentWrapper = new GradientPanel();
        contentWrapper.setLayout(new BorderLayout());
        contentWrapper.add(contentPanel, BorderLayout.CENTER);
        add(contentWrapper, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "catalogo");
    }

    private void construirMenuItems() {
        sidebar.addMenuItem("catalogo", "Catálogo", "📦", e -> cardLayout.show(contentPanel, "catalogo"));

        if (usuarioLogueado != null) {
            if (usuarioLogueado.isEsAdmin()) {
                sidebar.addMenuItem("auditoria", "Auditar", "✓", e -> cardLayout.show(contentPanel, "auditoria"));
                sidebar.addMenuItem("inyectar", "Inyectar", "⚙", e -> cardLayout.show(contentPanel, "inyectar"));
            } else {
                sidebar.addMenuItem("proponer", "Proponer", "➕", e -> cardLayout.show(contentPanel, "proponer"));
                sidebar.addMenuItem("resena", "Reseña", "⭐", e -> cardLayout.show(contentPanel, "resena"));
                sidebar.addMenuItem("presupuesto", "Presupuesto", "💰", e -> cardLayout.show(contentPanel, "presupuesto"));
            }
        }

        sidebar.addMenuItem("logout", "Salir", "🚪", e -> handleLogout());
    }

    private void mostrarDialogoCambiarContraseña() {
        JPasswordField fldOld = new JPasswordField();
        JPasswordField fldNew = new JPasswordField();
        Object[] msg = {"Contraseña actual:", fldOld, "Nueva contraseña:", fldNew};
        int resp = JOptionPane.showConfirmDialog(this, msg, "Cambiar contraseña", JOptionPane.OK_CANCEL_OPTION);
        if (resp == JOptionPane.OK_OPTION) {
            String old = new String(fldOld.getPassword());
            String np = new String(fldNew.getPassword());
            if (!usuarioLogueado.getPassword().equals(old)) {
                JOptionPane.showMessageDialog(this, "La contraseña actual es incorrecta.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (np.length() < 8) {
                JOptionPane.showMessageDialog(this, "La nueva contraseña debe tener al menos 8 caracteres.", "Seguridad", JOptionPane.WARNING_MESSAGE);
            } else {
                usuarioLogueado.setPassword(np);
                JOptionPane.showMessageDialog(this, "Contraseña actualizada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void handleLogout() {
        this.dispose();
        new VentanaLogin(gu, gc, gcom, gr).setVisible(true);
    }

    private JPanel crearVistaCatalogo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Crear modelo de tabla con columnas
        String[] columnNames = {"Nombre", "Marca", "Tipo", "Precio ($)", "Frecuencia (GHz)", "TDP (W)", "Gama", "Score (%)"};
        modeloCatalogo = new DefaultTableModel(columnNames, 0);
        
        // Llenar modelo con datos iniciales - ordenado por puntuación de mayor a menor
        actualizarTablaCatalogoPorScore();
        
        tablaCatalogo = new JTable(modeloCatalogo);
        tablaCatalogo.setFillsViewportHeight(true);
        tablaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCatalogo.setRowHeight(25);
        
        JScrollPane scroll = new JScrollPane(tablaCatalogo);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        
        JLabel titulo = new JLabel("Catálogo Oficial de Hardware");
        titulo.setFont(UIStyle.getPrimaryFont(16f));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        
        // Panel de botones - Mostrar Reseñas para todos, Eliminar solo para admin
        JPanel panelBotonesInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotonesInferior.setOpaque(false);
        
        // Botón Mostrar Reseñas - Para admin y usuarios
        JButton btnMostrarResenas = new JButton("Mostrar Reseñas del Componente");
        btnMostrarResenas.setBackground(UIStyle.ACCENT); // Turquesa
        btnMostrarResenas.setForeground(Color.BLACK);
        btnMostrarResenas.setFocusPainted(false);
        btnMostrarResenas.setEnabled(false);
        btnMostrarResenas.addActionListener(e -> {
            int filaSeleccionada = tablaCatalogo.getSelectedRow();
            if (filaSeleccionada != -1) {
                String nombreComponente = (String) modeloCatalogo.getValueAt(filaSeleccionada, 0);
                Componente componenteSeleccionado = null;
                for (Componente c : gc.getListaComponentes()) {
                    if (c.getNombre().equals(nombreComponente)) {
                        componenteSeleccionado = c;
                        break;
                    }
                }
                if (componenteSeleccionado != null) {
                    mostrarResenaComponente(componenteSeleccionado);
                }
            }
        });
        
        // Habilitar/deshabilitar botón según selección
        tablaCatalogo.getSelectionModel().addListSelectionListener(e -> {
            btnMostrarResenas.setEnabled(tablaCatalogo.getSelectedRow() != -1);
        });
        
        panelBotonesInferior.add(btnMostrarResenas);
        
        // Botón Comparar - Para todos
        JButton btnComparar = new JButton("Comparar Componentes");
        btnComparar.setBackground(new Color(100, 150, 200)); // Azul claro
        btnComparar.setForeground(Color.WHITE);
        btnComparar.setFocusPainted(false);
        btnComparar.setEnabled(false);
        btnComparar.addActionListener(e -> abrirDialogoComparacion());
        tablaCatalogo.getSelectionModel().addListSelectionListener(event -> {
            btnComparar.setEnabled(tablaCatalogo.getSelectedRow() != -1);
        });
        panelBotonesInferior.add(btnComparar);
        
        // Botón Eliminar - Solo para admin
        if (usuarioLogueado != null && usuarioLogueado.isEsAdmin()) {
            JButton btnEliminar = new JButton("Eliminar Componente");
            btnEliminar.setBackground(new Color(220, 53, 69)); // Rojo
            btnEliminar.setForeground(Color.WHITE);
            btnEliminar.setFocusPainted(false);
            
            btnEliminar.addActionListener(e -> eliminarComponenteSeleccionado());
            panelBotonesInferior.add(btnEliminar);
        }
        
        panel.add(panelBotonesInferior, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void refrescarCatalogo() {
        actualizarTablaCatalogoPorScore();
    }
    
    private void actualizarTablaCatalogoPorScore() {
        if (modeloCatalogo != null) {
            // Limpiar modelo
            modeloCatalogo.setRowCount(0);
            
            // Crear lista de componentes con scores
            java.util.ArrayList<Componente> componentesOrdenados = new java.util.ArrayList<>(gc.getListaComponentes());
            
            // Ordenar por score de mayor a menor
            componentesOrdenados.sort((c1, c2) -> {
                double score1 = gr.calcularPuntuacionPonderada(c1);
                double score2 = gr.calcularPuntuacionPonderada(c2);
                return Double.compare(score2, score1); // Descendente
            });
            
            // Repoblar con datos ordenados
            for (var c : componentesOrdenados) {
                Object[] row = {
                    c.getNombre(),
                    c.getMarca(),
                    c.getTipoUso(),
                    c.getPrecio(),
                    c.getFrecuencia(),
                    c.getTdp(),
                    c.getGama(),
                    String.format("%.1f", gr.calcularPuntuacionPonderada(c))
                };
                modeloCatalogo.addRow(row);
            }
        }
    }
    
    private void eliminarComponenteSeleccionado() {
        if (tablaCatalogo.getSelectedRow() == -1) {
            JOptionPane.showMessageDialog(this, "Por favor selecciona un componente para eliminar.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int filaSeleccionada = tablaCatalogo.getSelectedRow();
        String nombreComponente = (String) modeloCatalogo.getValueAt(filaSeleccionada, 0);
        
        // Confirmar eliminación
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Estás seguro de que deseas eliminar el componente '" + nombreComponente + "'?\n\nEsta acción no se puede deshacer.", 
            "Confirmar eliminación", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            // Buscar y eliminar el componente de la lista
            Componente componenteAEliminar = null;
            for (Componente c : gc.getListaComponentes()) {
                if (c.getNombre().equals(nombreComponente)) {
                    componenteAEliminar = c;
                    break;
                }
            }
            
            if (componenteAEliminar != null) {
                gc.getListaComponentes().remove(componenteAEliminar);
                gc.guardarComponentesCatalogo(); // Persistir cambios
                refrescarCatalogo(); // Actualizar tabla
                JOptionPane.showMessageDialog(this, "Componente eliminado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private JPanel crearVistaVacia() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.add(new JLabel("Seleccione una opción del menú"));
        return panel;
    }

    private JPanel crearVistaProponer() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField txtNombre = new JTextField();
        JTextField txtMarca = new JTextField();
        JTextField txtPrecio = new JTextField();
        JTextField txtFrecuencia = new JTextField();
        JTextField txtArquitectura = new JTextField();
        JTextField txtTdp = new JTextField();
        JComboBox<String> cbUso = new JComboBox<>(new String[]{"Gaming", "Oficina"});

        panel.add(new JLabel("Nombre:")); panel.add(txtNombre);
        panel.add(new JLabel("Marca:")); panel.add(txtMarca);
        panel.add(new JLabel("Precio ($):")); panel.add(txtPrecio);
        panel.add(new JLabel("Frecuencia (GHz):")); panel.add(txtFrecuencia);
        panel.add(new JLabel("Arquitectura:")); panel.add(txtArquitectura);
        panel.add(new JLabel("TDP (Watts):")); panel.add(txtTdp);
        panel.add(new JLabel("Tipo de Uso:")); panel.add(cbUso);

        JButton btnGuardar = new JButton("Enviar Solicitud");
        panel.add(new JLabel(""));
        panel.add(btnGuardar);

        btnGuardar.addActionListener(e -> guardarPropuesta(txtNombre, txtMarca, txtPrecio, txtFrecuencia, txtArquitectura, txtTdp, cbUso, false));

        JScrollPane scroll = new JScrollPane(panel); JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false); wrapper.add(scroll, BorderLayout.CENTER); return wrapper;
    }

    private JPanel crearVistaInyectar() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField txtNombre = new JTextField();
        JTextField txtMarca = new JTextField();
        JTextField txtPrecio = new JTextField();
        JTextField txtFrecuencia = new JTextField();
        JTextField txtArquitectura = new JTextField();
        JTextField txtTdp = new JTextField();
        JComboBox<String> cbUso = new JComboBox<>(new String[]{"Gaming", "Oficina"});

        panel.add(new JLabel("Nombre:")); panel.add(txtNombre);
        panel.add(new JLabel("Marca:")); panel.add(txtMarca);
        panel.add(new JLabel("Precio ($):")); panel.add(txtPrecio);
        panel.add(new JLabel("Frecuencia (GHz):")); panel.add(txtFrecuencia);
        panel.add(new JLabel("Arquitectura:")); panel.add(txtArquitectura);
        panel.add(new JLabel("TDP (Watts):")); panel.add(txtTdp);
        panel.add(new JLabel("Tipo de Uso:")); panel.add(cbUso);

        JButton btnGuardar = new JButton("Registrar en Catálogo");
        panel.add(new JLabel(""));
        panel.add(btnGuardar);

        btnGuardar.addActionListener(e -> guardarPropuesta(txtNombre, txtMarca, txtPrecio, txtFrecuencia, txtArquitectura, txtTdp, cbUso, true));

        JScrollPane scroll = new JScrollPane(panel); JPanel wrapper = new JPanel(new BorderLayout()); wrapper.setOpaque(false); wrapper.add(scroll, BorderLayout.CENTER); return wrapper;
    }

     private void guardarPropuesta(JTextField nombre, JTextField marca, JTextField precio, JTextField frecuencia,
                                   JTextField arquitectura, JTextField tdp, JComboBox<String> uso, boolean esDirecto) {
         String nombreVal = nombre.getText().trim();
         String marcaVal = marca.getText().trim();
         String arqVal = arquitectura.getText().trim();
         String precioTexto = precio.getText().trim();
         String frecTexto = frecuencia.getText().trim();
         String tdpTexto = tdp.getText().trim();

         if (nombreVal.isEmpty() || marcaVal.isEmpty() || arqVal.isEmpty() || precioTexto.isEmpty() || frecTexto.isEmpty() || tdpTexto.isEmpty()) {
             JOptionPane.showMessageDialog(this, "Ningún campo puede quedar en blanco.", "Formato Incompleto", JOptionPane.WARNING_MESSAGE);
             return;
         }
         
         // Validar que el campo Marca solo contiene letras y espacios
         if (!validarMarcaSoloLetras(marcaVal)) {
             JOptionPane.showMessageDialog(this, "El campo 'Marca' solo puede contener letras y espacios.", "Marca Inválida", JOptionPane.WARNING_MESSAGE);
             marca.setText("");
             marca.requestFocus();
             return;
         }

         try {
             double precioVal = Double.parseDouble(precioTexto);
             double frecVal = Double.parseDouble(frecTexto);
             int tdpVal = Integer.parseInt(tdpTexto);

             if (precioVal <= 0 || frecVal <= 0 || tdpVal <= 0) {
                 JOptionPane.showMessageDialog(this, "Los valores numéricos deben ser estrictamente positivos.", "Valores Ilógicos", JOptionPane.WARNING_MESSAGE);
                 return;
             }

             Componente nuevo;
             if (uso.getSelectedIndex() == 0) {
                 nuevo = new ComponenteGaming(nombreVal, marcaVal, precioVal, frecVal, arqVal, tdpVal);
             } else {
                 nuevo = new ComponenteOficina(nombreVal, marcaVal, precioVal, frecVal, arqVal, tdpVal);
             }

             if (esDirecto) {
                 gc.registrarComponente(nuevo);
                 refrescarCatalogo(); // Actualizar catálogo
                 JOptionPane.showMessageDialog(this, "Componente inyectado al catálogo oficial.");
             } else {
                 nuevo.setProponente(usuarioLogueado);
                 gc.agregarSolicitud(nuevo);
                 JOptionPane.showMessageDialog(this, "Solicitud enviada a la cola de auditoría.");
             }

             nombre.setText("");
             marca.setText("");
             precio.setText("");
             frecuencia.setText("");
             arquitectura.setText("");
             tdp.setText("");

         } catch (NumberFormatException ex) {
             JOptionPane.showMessageDialog(this, "Los campos de Precio, Frecuencia y TDP requieren formato numérico.", "Error de Tipado", JOptionPane.ERROR_MESSAGE);
         }
     }
     
     // Validar que marca solo contiene letras (a-z, A-Z) y espacios
     private boolean validarMarcaSoloLetras(String marca) {
         return marca.matches("[a-zA-Z ]+");
     }

    private JPanel crearVistaAuditoria() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        DefaultListModel<String> modeloLista = new DefaultListModel<>();
        for (Componente c : gc.getListaSolicitudes()) {
            String proponente = (c.getProponente() != null) ? c.getProponente().getUsername() : "(Desconocido)";
            modeloLista.addElement(c.getNombre() + " - Propuesto: $" + c.getPrecio() + " | Proponente: " + proponente);
        }

        JList<String> listaUI = new JList<>(modeloLista);
        listaUI.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Panel derecho para mostrar detalles de la solicitud seleccionada
        JPanel detallePanel = new JPanel();
        detallePanel.setLayout(new BoxLayout(detallePanel, BoxLayout.Y_AXIS));
        detallePanel.setBorder(BorderFactory.createTitledBorder("Detalle de la Solicitud"));
        detallePanel.setOpaque(false);

        JLabel lblNombre = new JLabel("Nombre: ");
        JLabel lblMarca = new JLabel("Marca: ");
        JLabel lblPrecio = new JLabel("Precio: ");
        JLabel lblFrecuencia = new JLabel("Frecuencia: ");
        JLabel lblArquitectura = new JLabel("Arquitectura: ");
        JLabel lblTdp = new JLabel("TDP: ");
        JLabel lblTipo = new JLabel("Tipo de Uso: ");
        JLabel lblGama = new JLabel("Gama: ");
        JLabel lblProponente = new JLabel("Proponente: ");

        detallePanel.add(lblNombre);
        detallePanel.add(lblMarca);
        detallePanel.add(lblPrecio);
        detallePanel.add(lblFrecuencia);
        detallePanel.add(lblArquitectura);
        detallePanel.add(lblTdp);
        detallePanel.add(lblTipo);
        detallePanel.add(lblGama);
        detallePanel.add(lblProponente);

        JScrollPane scrollLista = new JScrollPane(listaUI);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollLista, detallePanel);
        split.setResizeWeight(0.45);
        panel.add(new JLabel("Solicitudes Pendientes"), BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        panelBotones.setOpaque(false);

        JButton btnAprobar = new JButton("Aprobar e Integrar");
        JButton btnRechazar = new JButton("Rechazar y Eliminar");

        // Actualizar panel de detalle al seleccionar
        listaUI.addListSelectionListener(e -> {
            int sel = listaUI.getSelectedIndex();
            if (sel != -1 && sel < gc.getListaSolicitudes().size()) {
                Componente c = gc.getListaSolicitudes().get(sel);
                lblNombre.setText("Nombre: " + c.getNombre());
                lblMarca.setText("Marca: " + c.getMarca());
                lblPrecio.setText(String.format("Precio: $%.2f", c.getPrecio()));
                lblFrecuencia.setText(String.format("Frecuencia: %.2f GHz", c.getFrecuencia()));
                lblArquitectura.setText("Arquitectura: " + c.getArquitectura());
                lblTdp.setText("TDP: " + c.getTdp() + " Watts");
                lblTipo.setText("Tipo de Uso: " + c.getTipoUso());
                lblGama.setText("Gama: " + c.getGama());
                lblProponente.setText("Proponente: " + ((c.getProponente() != null) ? c.getProponente().getUsername() : "(Desconocido)"));
            } else {
                lblNombre.setText("Nombre: ");
                lblMarca.setText("Marca: ");
                lblPrecio.setText("Precio: ");
                lblFrecuencia.setText("Frecuencia: ");
                lblArquitectura.setText("Arquitectura: ");
                lblTdp.setText("TDP: ");
                lblTipo.setText("Tipo de Uso: ");
                lblGama.setText("Gama: ");
                lblProponente.setText("Proponente: ");
            }
        });

        btnAprobar.addActionListener(e -> {
            int sel = listaUI.getSelectedIndex();
            if (sel != -1) {
                Componente c = gc.getListaSolicitudes().remove(sel);
                gc.registrarComponente(c);
                if (c.getProponente() != null) {
                    c.getProponente().agregarNotificacion("Tu componente '" + c.getNombre() + "' fue APROBADO.");
                    gu.guardarNotificacionesUsuario(c.getProponente());
                }
                modeloLista.remove(sel);
                refrescarCatalogo(); // Actualizar catálogo
                JOptionPane.showMessageDialog(this, "Hardware integrado al catálogo oficial.");
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona primero una solicitud.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnRechazar.addActionListener(e -> {
            int sel = listaUI.getSelectedIndex();
            if (sel != -1) {
                // Pedir razón al admin
                String motivo = JOptionPane.showInputDialog(this, "Por favor indica la razón del rechazo:", "Razón de Rechazo", JOptionPane.PLAIN_MESSAGE);
                if (motivo == null) {
                    // Usuario canceló
                    return;
                }
                motivo = motivo.trim();
                if (motivo.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Debes indicar una razón para rechazar la solicitud.", "Razón requerida", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Componente c = gc.getListaSolicitudes().remove(sel);
                if (c.getProponente() != null) {
                    c.getProponente().agregarNotificacion("Tu componente '" + c.getNombre() + "' fue RECHAZADO. Motivo: " + motivo);
                    gu.guardarNotificacionesUsuario(c.getProponente());
                }
                modeloLista.remove(sel);

                // Actualizar labels vaciándolos
                lblNombre.setText("Nombre: ");
                lblMarca.setText("Marca: ");
                lblPrecio.setText("Precio: ");
                lblFrecuencia.setText("Frecuencia: ");
                lblArquitectura.setText("Arquitectura: ");
                lblTdp.setText("TDP: ");
                lblTipo.setText("Tipo de Uso: ");
                lblGama.setText("Gama: ");
                lblProponente.setText("Proponente: ");

                JOptionPane.showMessageDialog(this, "Solicitud rechazada y proponente notificado.", "Rechazo registrado", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona primero una solicitud.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            }
        });

        panelBotones.add(btnAprobar);
        panelBotones.add(btnRechazar);
        panel.add(panelBotones, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearVistaResena() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelTop = new JPanel(new GridLayout(3, 2, 5, 5));
        panelTop.setOpaque(false);

        JComboBox<String> cbComponentes = new JComboBox<>();
        for (Componente c : gc.getListaComponentes()) {
            cbComponentes.addItem(c.getNombre());
        }

        JTextField txtTitulo = new JTextField();
        JSpinner spinNota = new JSpinner(new SpinnerNumberModel(50, 1, 100, 1));

        panelTop.add(new JLabel("Hardware a evaluar:")); panelTop.add(cbComponentes);
        panelTop.add(new JLabel("Título de la reseña:")); panelTop.add(txtTitulo);
        panelTop.add(new JLabel("Calificación (1-100):")); panelTop.add(spinNota);

        JTextArea txtComentario = new JTextArea();
        txtComentario.setLineWrap(true);
        txtComentario.setWrapStyleWord(true);
        JScrollPane scrollArea = new JScrollPane(txtComentario);

        JButton btnPublicar = new JButton("Someter a Revisión Algorítmica");
        btnPublicar.addActionListener(e -> guardarResena(cbComponentes, txtTitulo, spinNota, txtComentario));

        panel.add(panelTop, BorderLayout.NORTH);
        panel.add(scrollArea, BorderLayout.CENTER);
        panel.add(btnPublicar, BorderLayout.SOUTH);

        return panel;
    }

    private void guardarResena(JComboBox<String> cbComponentes, JTextField txtTitulo, JSpinner spinNota, JTextArea txtComentario) {
        String titulo = txtTitulo.getText().trim();
        String comentario = txtComentario.getText().trim();

        if (titulo.isEmpty() || comentario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe incluir un título y el cuerpo de la reseña.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (gu.validarTextoReseña(comentario)) {
            int index = cbComponentes.getSelectedIndex();
            Componente seleccionado = gc.getListaComponentes().get(index);

            Reseña r = new Reseña(usuarioLogueado, titulo, (int) spinNota.getValue(), comentario);
            seleccionado.agregarReseña(r);

            usuarioLogueado.agregarVotosUtiles(20);
            boolean promovido = gu.verificarPromocionAutomatica(usuarioLogueado);

            String msj = "Reseña aprobada por el filtro técnico.";
            if (promovido) msj += "\n¡Has sido ascendido a Crítico Experto!";

            JOptionPane.showMessageDialog(this, msj, "Éxito", JOptionPane.INFORMATION_MESSAGE);
            
            txtTitulo.setText("");
            txtComentario.setText("");
            spinNota.setValue(50);
            
            // Actualizar catálogo con nueva puntuación
            refrescarCatalogo();
        } else {
            JOptionPane.showMessageDialog(this, "Comentario rechazado. Carece de rigor técnico (Faltan términos como GHz, GB, TDP o Cores).", "Filtro no superado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel crearVistaPresupuesto() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField txtPresupuesto = new JTextField();
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Gaming", "Oficina"});
        JButton btnAnalizar = new JButton("Analizar");
        JTextArea areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setLineWrap(true);
        areaResultado.setWrapStyleWord(true);

        panel.add(new JLabel("Presupuesto ($):"));
        panel.add(txtPresupuesto);
        panel.add(new JLabel("Tipo de Uso:"));
        panel.add(cbTipo);
        panel.add(btnAnalizar);
        panel.add(new JLabel(""));

        btnAnalizar.addActionListener(e -> {
            try {
                double presupuesto = Double.parseDouble(txtPresupuesto.getText().trim());
                if (presupuesto <= 0) {
                    JOptionPane.showMessageDialog(this, "El presupuesto debe ser mayor a cero.", "Dato inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String tipo = cbTipo.getSelectedItem().toString();
                String resultado = gcom.analizarPresupuestoYEnfoque(presupuesto, tipo, gc);
                areaResultado.setText(resultado);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Formato de número no válido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setOpaque(false);
        containerPanel.add(panel, BorderLayout.NORTH);
        containerPanel.add(new JScrollPane(areaResultado), BorderLayout.CENTER);

        return containerPanel;
    }
    
    // Mostrar reseñas del componente en una nueva ventana JFrame
    private void mostrarResenaComponente(Componente componente) {
        JFrame ventanaResenas = new JFrame("Reseñas - " + componente.getNombre());
        ventanaResenas.setSize(700, 600);
        ventanaResenas.setLocationRelativeTo(this);
        ventanaResenas.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Panel de información del componente
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Información del Componente"));
        infoPanel.setBackground(Color.WHITE);
        
        String infoText = String.format(
            "Nombre: %s | Marca: %s | Tipo: %s | Precio: $%.2f | Gama: %s",
            componente.getNombre(), componente.getMarca(), componente.getTipoUso(),
            componente.getPrecio(), componente.getGama()
        );
        infoPanel.add(new JLabel(infoText));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(infoPanel, BorderLayout.NORTH);
        
        // Panel de reseñas con scroll
        JPanel resenaPanel = new JPanel();
        resenaPanel.setLayout(new BoxLayout(resenaPanel, BoxLayout.Y_AXIS));
        resenaPanel.setBackground(Color.WHITE);
        
        JLabel lblTitulo = new JLabel("Reseñas (" + componente.getReseñas().size() + ")");
        lblTitulo.setFont(UIStyle.getPrimaryFont(14f).deriveFont(Font.BOLD));
        resenaPanel.add(lblTitulo);
        resenaPanel.add(Box.createVerticalStrut(10));
        
        if (componente.getReseñas().isEmpty()) {
            JLabel lblSinResenas = new JLabel("No hay reseñas disponibles para este componente.");
            lblSinResenas.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
            resenaPanel.add(lblSinResenas);
        } else {
            for (Reseña resena : componente.getReseñas()) {
                resenaPanel.add(crearPanelResena(resena));
                resenaPanel.add(Box.createVerticalStrut(8));
            }
        }
        
        JScrollPane scrollResenas = new JScrollPane(resenaPanel);
        scrollResenas.setOpaque(false);
        scrollResenas.getViewport().setOpaque(false);
        mainPanel.add(scrollResenas, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botonesPanel.setOpaque(false);
        
        JButton btnExportar = new JButton("Exportar a TXT");
        btnExportar.setBackground(UIStyle.ACCENT);
        btnExportar.setForeground(Color.BLACK);
        btnExportar.setFocusPainted(false);
        btnExportar.addActionListener(e -> {
            exportarResenasTXT(componente);
            JOptionPane.showMessageDialog(ventanaResenas, "Reseñas exportadas correctamente en /data/resenas/", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        });
        
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setBackground(UIStyle.PRIMARY);
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.addActionListener(e -> ventanaResenas.dispose());
        
        botonesPanel.add(btnExportar);
        botonesPanel.add(btnCerrar);
        mainPanel.add(botonesPanel, BorderLayout.SOUTH);
        
        ventanaResenas.setContentPane(mainPanel);
        ventanaResenas.setVisible(true);
    }
    
    // Crear un panel para cada reseña
    private JPanel crearPanelResena(Reseña resena) {
        JPanel panelResena = new JPanel(new BorderLayout());
        panelResena.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        panelResena.setBackground(new Color(245, 245, 245));
        
        // Encabezado con usuario, calificación y título
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(240, 240, 240));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        String usuario = resena.getAutor().getUsername();
        int calificacion = resena.getCalificacion();
        String titulo = resena.getTitulo();
        
        JLabel lblUsuario = new JLabel(String.format("%s | ⭐ %d/100 | %s", usuario, calificacion, titulo));
        lblUsuario.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        headerPanel.add(lblUsuario, BorderLayout.WEST);
        
        // Cuerpo con comentario
        JPanel bodyPanel = new JPanel(new BorderLayout());
        bodyPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JTextArea txtComentario = new JTextArea(resena.getComentario());
        txtComentario.setEditable(false);
        txtComentario.setLineWrap(true);
        txtComentario.setWrapStyleWord(true);
        txtComentario.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
        bodyPanel.add(new JScrollPane(txtComentario), BorderLayout.CENTER);
        
        panelResena.add(headerPanel, BorderLayout.NORTH);
        panelResena.add(bodyPanel, BorderLayout.CENTER);
        
        return panelResena;
    }
    
    // Exportar reseñas a archivo TXT
    private void exportarResenasTXT(Componente componente) {
        try {
            // Crear carpeta /data/resenas/ si no existe
            File carpetaResenas = new File("data/resenas");
            if (!carpetaResenas.exists()) {
                carpetaResenas.mkdirs();
            }
            
            // Nombre del archivo
            String nombreArchivo = "Resenas_" + componente.getNombre().replaceAll("[^a-zA-Z0-9]", "_") + ".txt";
            File archivo = new File(carpetaResenas, nombreArchivo);
            
            // Escribir contenido
            try (PrintWriter writer = new PrintWriter(new FileWriter(archivo))) {
                writer.println("=".repeat(70));
                writer.println("RESEÑAS DEL COMPONENTE: " + componente.getNombre());
                writer.println("=".repeat(70));
                writer.println();
                
                writer.println("ESPECIFICACIONES DEL COMPONENTE:");
                writer.printf("  Marca: %s%n", componente.getMarca());
                writer.printf("  Tipo de Uso: %s%n", componente.getTipoUso());
                writer.printf("  Precio: $%.2f%n", componente.getPrecio());
                writer.printf("  Gama: %s%n", componente.getGama());
                writer.printf("  Frecuencia: %.2f GHz%n", componente.getFrecuencia());
                writer.printf("  TDP: %d Watts%n", componente.getTdp());
                writer.println();
                
                writer.println("FECHA DE EXPORTACIÓN: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                writer.println();
                writer.println("-".repeat(70));
                writer.println();
                
                if (componente.getReseñas().isEmpty()) {
                    writer.println("No hay reseñas disponibles para este componente.");
                } else {
                    int contador = 1;
                    for (Reseña resena : componente.getReseñas()) {
                        writer.printf("RESEÑA #%d:%n", contador);
                        writer.printf("Usuario: %s%n", resena.getAutor().getUsername());
                        writer.printf("Calificación: %d/100%n", resena.getCalificacion());
                        writer.printf("Título: %s%n", resena.getTitulo());
                        writer.println("Comentario:");
                        writer.println(resena.getComentario());
                        writer.println();
                        writer.println("-".repeat(70));
                        writer.println();
                        contador++;
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al exportar reseñas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Abrir diálogo para comparar dos componentes
    private void abrirDialogoComparacion() {
        int filaSeleccionada = tablaCatalogo.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un componente para comparar.", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nombreComponente1 = (String) modeloCatalogo.getValueAt(filaSeleccionada, 0);
        String tipoUso1 = (String) modeloCatalogo.getValueAt(filaSeleccionada, 2);
        
        Componente comp1 = null;
        for (Componente c : gc.getListaComponentes()) {
            if (c.getNombre().equals(nombreComponente1)) {
                comp1 = c;
                break;
            }
        }
        
        if (comp1 == null) return;
        
        // Crear lista de componentes del mismo tipo
        java.util.ArrayList<String> componentesDelMismoTipo = new java.util.ArrayList<>();
        for (Componente c : gc.getListaComponentes()) {
            if (c.getTipoUso().equals(tipoUso1) && !c.getNombre().equals(nombreComponente1)) {
                componentesDelMismoTipo.add(c.getNombre());
            }
        }
        
        if (componentesDelMismoTipo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay otros componentes del mismo tipo para comparar.", "Sin componentes", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Diálogo para seleccionar segundo componente
        String[] opciones = componentesDelMismoTipo.toArray(new String[0]);
        String comp2Nombre = (String) JOptionPane.showInputDialog(this,
            "Selecciona un componente para comparar con " + nombreComponente1 + ":",
            "Comparar Componentes",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);
        
        if (comp2Nombre == null) return;
        
        Componente comp2 = null;
        for (Componente c : gc.getListaComponentes()) {
            if (c.getNombre().equals(comp2Nombre)) {
                comp2 = c;
                break;
            }
        }
        
        if (comp2 == null) return;
        
        // Mostrar comparación
        mostrarComparacion(comp1, comp2);
    }
    
    // Mostrar ventana con comparación detallada
    private void mostrarComparacion(Componente comp1, Componente comp2) {
        JFrame ventanaComparacion = new JFrame("Comparación: " + comp1.getNombre() + " vs " + comp2.getNombre());
        ventanaComparacion.setSize(1000, 750);
        ventanaComparacion.setLocationRelativeTo(this);
        ventanaComparacion.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 245, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel superior con título
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Comparativa de Componentes");
        lblTitle.setFont(UIStyle.getPrimaryFont(18f).deriveFont(Font.BOLD));
        titlePanel.add(lblTitle);
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Panel central con comparación visual lado a lado
        JPanel centralPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centralPanel.setOpaque(false);
        
        // Panel izquierdo - Componente 1
        centralPanel.add(crearPanelComponenteComparacion(comp1, comp2, true));
        
        // Panel derecho - Componente 2
        centralPanel.add(crearPanelComponenteComparacion(comp2, comp1, false));
        
        mainPanel.add(centralPanel, BorderLayout.CENTER);
        
        // Panel de resultado final
        JPanel resultPanel = new JPanel();
        resultPanel.setOpaque(false);
        resultPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        int resultado = gr.compararComponentes(comp1, comp2);
        JLabel lblResultado;
        if (resultado > 0) {
            lblResultado = new JLabel("✓ " + comp1.getNombre() + " es MEJOR");
            lblResultado.setForeground(new Color(34, 177, 76));
        } else if (resultado < 0) {
            lblResultado = new JLabel("✓ " + comp2.getNombre() + " es MEJOR");
            lblResultado.setForeground(new Color(34, 177, 76));
        } else {
            lblResultado = new JLabel("= Desempeño similar");
            lblResultado.setForeground(new Color(100, 100, 100));
        }
        lblResultado.setFont(UIStyle.getPrimaryFont(14f).deriveFont(Font.BOLD));
        resultPanel.add(lblResultado);
        mainPanel.add(resultPanel, BorderLayout.SOUTH);
        
        ventanaComparacion.setContentPane(mainPanel);
        ventanaComparacion.setVisible(true);
    }
    
    // Crear panel visual para un componente en la comparación
    private JPanel crearPanelComponenteComparacion(Componente comp, Componente compOtro, boolean esIzquierda) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Nombre del componente
        JLabel lblNombre = new JLabel(comp.getNombre());
        lblNombre.setFont(UIStyle.getPrimaryFont(14f).deriveFont(Font.BOLD));
        lblNombre.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        panel.add(lblNombre);
        
        panel.add(Box.createVerticalStrut(10));
        
        // Marca
        JPanel marcaPanel = new JPanel(new BorderLayout());
        marcaPanel.setOpaque(false);
        marcaPanel.add(new JLabel("Marca:"), BorderLayout.WEST);
        JLabel valMarca = new JLabel(comp.getMarca());
        valMarca.setFont(valMarca.getFont().deriveFont(Font.BOLD));
        marcaPanel.add(valMarca, BorderLayout.EAST);
        panel.add(marcaPanel);
        
        panel.add(Box.createVerticalStrut(8));
        
        // Precio
        JPanel precioPanel = new JPanel(new BorderLayout());
        precioPanel.setOpaque(false);
        precioPanel.add(new JLabel("Precio:"), BorderLayout.WEST);
        JLabel valPrecio = new JLabel(String.format("$%.2f", comp.getPrecio()));
        valPrecio.setFont(valPrecio.getFont().deriveFont(Font.BOLD));
        valPrecio.setForeground(new Color(220, 53, 69));
        precioPanel.add(valPrecio, BorderLayout.EAST);
        panel.add(precioPanel);
        
        panel.add(Box.createVerticalStrut(8));
        
        // Frecuencia
        JPanel frecPanel = new JPanel(new BorderLayout());
        frecPanel.setOpaque(false);
        frecPanel.add(new JLabel("Frecuencia:"), BorderLayout.WEST);
        JLabel valFrec = new JLabel(String.format("%.2f GHz", comp.getFrecuencia()));
        valFrec.setFont(valFrec.getFont().deriveFont(Font.BOLD));
        valFrec.setForeground(UIStyle.ACCENT);
        frecPanel.add(valFrec, BorderLayout.EAST);
        panel.add(frecPanel);
        
        panel.add(Box.createVerticalStrut(8));
        
        // TDP
        JPanel tdpPanel = new JPanel(new BorderLayout());
        tdpPanel.setOpaque(false);
        tdpPanel.add(new JLabel("TDP:"), BorderLayout.WEST);
        JLabel valTdp = new JLabel(comp.getTdp() + " W");
        valTdp.setFont(valTdp.getFont().deriveFont(Font.BOLD));
        valTdp.setForeground(new Color(255, 152, 0));
        tdpPanel.add(valTdp, BorderLayout.EAST);
        panel.add(tdpPanel);
        
        panel.add(Box.createVerticalStrut(8));
        
        // Índice de Consumo (TDP/GHz)
        double indiceConsumo = gr.calcularIndiceConsumo(comp);
        JPanel indicePanel = new JPanel(new BorderLayout());
        indicePanel.setOpaque(false);
        indicePanel.add(new JLabel("Consumo (TDP/GHz):"), BorderLayout.WEST);
        JLabel valIndice = new JLabel(String.format("%.2f", indiceConsumo));
        valIndice.setFont(valIndice.getFont().deriveFont(Font.BOLD));
        indicePanel.add(valIndice, BorderLayout.EAST);
        panel.add(indicePanel);
        
        panel.add(Box.createVerticalStrut(8));
        
        // Puntuación
        double puntuacion = gr.calcularPuntuacionPonderada(comp);
        JPanel puntPanel = new JPanel(new BorderLayout());
        puntPanel.setOpaque(false);
        puntPanel.add(new JLabel("Puntuación:"), BorderLayout.WEST);
        JLabel valPunt = new JLabel(String.format("%.1f/100", puntuacion));
        valPunt.setFont(valPunt.getFont().deriveFont(Font.BOLD));
        valPunt.setForeground(new Color(33, 150, 243));
        puntPanel.add(valPunt, BorderLayout.EAST);
        panel.add(puntPanel);
        
        panel.add(Box.createVerticalStrut(8));
        
        // Gama
        JPanel gamaPanel = new JPanel(new BorderLayout());
        gamaPanel.setOpaque(false);
        gamaPanel.add(new JLabel("Gama:"), BorderLayout.WEST);
        JLabel valGama = new JLabel(comp.getGama());
        valGama.setFont(valGama.getFont().deriveFont(Font.BOLD));
        gamaPanel.add(valGama, BorderLayout.EAST);
        panel.add(gamaPanel);
        
        panel.add(Box.createVerticalStrut(15));
        
        // Score Final (más grande)
        double scoreFinal = gr.calcularScoreComparacion(comp);
        JPanel scorePanel = new JPanel();
        scorePanel.setLayout(new BoxLayout(scorePanel, BoxLayout.Y_AXIS));
        scorePanel.setOpaque(false);
        scorePanel.setBorder(BorderFactory.createLineBorder(UIStyle.ACCENT, 2));
        scorePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIStyle.ACCENT, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblScoreTitulo = new JLabel("SCORE FINAL");
        lblScoreTitulo.setFont(UIStyle.getPrimaryFont(11f).deriveFont(Font.BOLD));
        lblScoreTitulo.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        lblScoreTitulo.setForeground(UIStyle.ACCENT);
        scorePanel.add(lblScoreTitulo);
        
        JLabel lblScore = new JLabel(String.format("%.1f%%", scoreFinal));
        lblScore.setFont(UIStyle.getPrimaryFont(24f).deriveFont(Font.BOLD));
        lblScore.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        lblScore.setForeground(UIStyle.ACCENT);
        scorePanel.add(lblScore);
        
        panel.add(scorePanel);
        
        return panel;
    }
}
