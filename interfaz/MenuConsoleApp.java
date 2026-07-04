package interfaz;

import negocio.*;
import modelo.*;
import java.util.Scanner;

public class MenuConsoleApp {
    private static Scanner scanner = new Scanner(System.in);

    // Instancias globales de los controladores de negocio
    private static GestorComponentes gc = new GestorComponentes();
    private static GestorRottentometer gr = new GestorRottentometer();
    private static GestorCombinaciones gcom = new GestorCombinaciones();
    private static GestorUsuarios gu = new GestorUsuarios();

    // Control de la sesión activa
    private static Usuario usuarioLogueado = null;

    public static void main(String[] args) {
        // Carga inicial de datos de prueba predeterminados
        CargadorDatosUtil.cargarHardwarePredeterminado(gc);
        CargadorDatosUtil.cargarCatalogoPCs(gcom, gc);

        boolean salirSistemas = false;
        do {
            System.out.println("\n=============================================");
            System.out.println("     PC FOUNDRY - PLATAFORMA DE HARDWARE     ");
            if (usuarioLogueado == null) {
                System.out.println("     [ ESTADO: SESIÓN NO INICIADA ]          ");
            } else {
                System.out.println("     [ LOGUEADO COMO: " + usuarioLogueado.getUsername() + " (" + usuarioLogueado.getRango() + ") ]");
            }
            System.out.println("=============================================");

            if (usuarioLogueado == null) {
                // MENÚ DE INVITADO / ACCESO
                System.out.println("1. Iniciar Sesión");
                System.out.println("2. Registrar Nueva Cuenta de Usuario");
                System.out.println("3. Ver Catálogo General (Modo Lector)");
                System.out.println("4. Salir de la Aplicación");
                System.out.print("Seleccione una opción: ");

                int op = leerEntero();
                switch (op) {
                    case 1: menuInicioSesion(); break;
                    case 2: menuRegistro(); break;
                    case 3: desplegarCatalogoEInspeccionar(); break;
                    case 4: salirSistemas = true; break;
                    default: System.out.println("[SISTEMA] Opción inválida.");
                }
            } else if (usuarioLogueado.isEsAdmin()) {
                // PANEL EXCLUSIVO DE ADMINISTRADOR
                System.out.println("=== [PANEL DE CONTROL DE ADMINISTRADOR] ===");
                System.out.println("1. Revisar y Gestionar Solicitudes de Componentes");
                System.out.println("2. Registrar Hardware Directo al Catálogo Oficial");
                System.out.println("3. Editar / ELIMINAR Hardware Registrado");
                System.out.println("4. Ver Catálogo General e Inspeccionar");
                System.out.println("5. Cerrar Sesión Administrativa");
                System.out.print("Seleccione una opción: ");

                int op = leerEntero();
                switch (op) {
                    case 1: revisarSolicitudesAdmin(); break;
                    case 2: registrarHardwareDirectoAdmin(); break;
                    case 3: inspeccionarYModificarAdmin(); break;
                    case 4: desplegarCatalogoEInspeccionar(); break;
                    case 5: cerrarSesion(); break;
                    default: System.out.println("[SISTEMA] Opción inválida.");
                }
            } else {
                // MENÚ DE USUARIO COMÚN LOGUEADO
                System.out.println("1. Proponer / Agregar Solicitud de Componente");
                System.out.println("2. Modificar Mis Solicitudes Enviadas");
                System.out.println("3. Publicar Reseña Crítica Integral");
                System.out.println("4. Ejecutar analizador de presupuesto");
                System.out.println("5. Ver Catálogo General e Inspeccionar");
                System.out.println("6. Cerrar Sesión");
                System.out.print("Seleccione una opción: ");

                int op = leerEntero();
                switch (op) {
                    case 1: proponerComponenteUsuario(); break;
                    case 2: modificarMisSolicitudesUsuario(); break;
                    case 3: publicarReseñaCriticaUsuario(); break;
                    case 4: ejecutarModuloAnalizador(); break;
                    case 5: desplegarCatalogoEInspeccionar(); break;
                    case 6: cerrarSesion(); break;
                    default: System.out.println("[SISTEMA] Opción inválida.");
                }
            }
        } while (!salirSistemas);

        System.out.println("\n[SISTEMA] Ejecución del prototipo finalizada con éxito.");
        scanner.close();
    }

    // ==========================================
    //        GESTIÓN DE AUTENTICACIÓN
    // ==========================================
    private static void menuInicioSesion() {
        System.out.println("\n*** INICIAR SESIÓN ***");
        System.out.print("Ingrese su nombre de usuario: ");
        String nick = scanner.nextLine();
        System.out.print("Ingrese su contraseña: ");
        String pass = scanner.nextLine();

        Usuario u = gu.iniciarSesion(nick, pass);
        if (u != null) {
            usuarioLogueado = u;
            System.out.println("[ÉXITO] Sesión iniciada correctamente.");
        } else {
            System.out.println("[ERROR] Usuario o contraseña incorrectos.");
        }
    }

    private static void menuRegistro() {
        System.out.println("\n*** REGISTRAR NUEVA CUENTA ***");
        System.out.print("Elija su nombre de usuario único: ");
        String nick = scanner.nextLine();
        System.out.print("Elija su contraseña de seguridad: ");
        String pass = scanner.nextLine();

        Usuario u = gu.registrarUsuario(nick, pass);
        if (u != null) {
            System.out.println("[ÉXITO] Cuenta creada. Ya puede iniciar sesión con sus credenciales.");
        } else {
            System.out.println("[ERROR] Ese nombre de usuario ya está ocupado.");
        }
    }

    private static void cerrarSesion() {
        System.out.println("[SISTEMA] Sesión de '" + usuarioLogueado.getUsername() + "' cerrada correctamente.");
        usuarioLogueado = null;
    }

    // ==========================================
    //    MÓDULO: ANALIZADOR DE PRESUPUESTO
    // ==========================================
    private static void ejecutarModuloAnalizador() {
        System.out.println("\n*** ASISTENTE ANALIZADOR DE PRESUPUESTO ***");
        System.out.print("Ingrese la cantidad de dinero en efectivo que dispone ($): ");
        double efectivo = scanner.nextDouble();
        scanner.nextLine(); // Limpiar búfer

        System.out.println("Seleccione la categoría de enfoque que desea adquirir:");
        System.out.println("1. Gaming / Alto Rendimiento (Mínimo $150)");
        System.out.println("2. Oficina / Productividad Básica (Mínimo $40)");
        System.out.print("Opción: ");
        int seleccionEnfoque = leerEntero();

        String enfoqueDeseado = (seleccionEnfoque == 1) ? "Gaming" : "Oficina";

        // Ejecución de las reglas lógicas financieras modificadas
        gcom.analizarPresupuestoYEnfoque(efectivo, enfoqueDeseado, gc);

        System.out.println("\nPresione Enter para regresar al menú...");
        scanner.nextLine();
    }

    // ==========================================
    //         ACCIONES DE USUARIO COMÚN
    // ==========================================
    private static void proponerComponenteUsuario() {
        System.out.println("\n*** CREAR PROPUESTA DE COMPONENTE ***");
        Componente nuevo = capturarDatosComponente();
        gc.getListaSolicitudes().add(nuevo);
        System.out.println("[SISTEMA] Solicitud enviada con éxito. Queda en cola de revisión para el Administrador.");
    }

    private static void modificarMisSolicitudesUsuario() {
        System.out.println("\n*** MODIFICAR MIS SOLICITUDES ENVIADAS ***");
        if (gc.getListaSolicitudes().isEmpty()) {
            System.out.println("No tienes solicitudes en cola actualmente.");
            return;
        }

        System.out.println("Seleccione cuál de sus propuestas en cola desea alterar:");
        for (int i = 0; i < gc.getListaSolicitudes().size(); i++) {
            System.out.println((i + 1) + ". " + gc.getListaSolicitudes().get(i).getNombre());
        }
        System.out.print("Opción: ");
        int sel = leerEntero() - 1;

        if (sel >= 0 && sel < gc.getListaSolicitudes().size()) {
            Componente c = gc.getListaSolicitudes().get(sel);
            System.out.print("Nuevo precio ($) [Actual: " + c.getPrecio() + "]: ");
            c.setPrecio(scanner.nextDouble());
            System.out.print("Nueva frecuencia base (GHz) [Actual: " + c.getFrecuencia() + "]: ");
            c.setFrecuencia(scanner.nextDouble());
            scanner.nextLine(); // Limpiar búfer
            System.out.println("[ÉXITO] Datos de la solicitud modificados correctamente.");
        } else {
            System.out.println("[ERROR] Selección inválida.");
        }
    }

    private static void publicarReseñaCriticaUsuario() {
        System.out.println("\n*** PUBLICAR RESEÑA CRÍTICA INTEGRAL ***");
        if (gc.getListaComponentes().isEmpty()) {
            System.out.println("No hay hardware oficial en el catálogo para reseñar.");
            return;
        }

        System.out.println("Seleccione el componente que desea calificar:");
        for (int i = 0; i < gc.getListaComponentes().size(); i++) {
            System.out.println((i + 1) + ". " + gc.getListaComponentes().get(i).getNombre());
        }
        System.out.print("Componente #: ");
        int sel = leerEntero() - 1;

        if (sel >= 0 && sel < gc.getListaComponentes().size()) {
            Componente comp = gc.getListaComponentes().get(sel);

            System.out.print("Título de la reseña: ");
            String titulo = scanner.nextLine();
            System.out.print("Calificación cuantitativa (1 al 100): ");
            int nota = leerEntero();

            System.out.println("Escriba su reseña técnica (Debe citar al menos 3 parámetros técnicos como: GHz, GB, TDP o Cores):");
            String comentario = scanner.nextLine();

            if (gu.validarTextoReseña(comentario)) {
                // LINEA DETECTADA CON ERROR CORREGIDA: Mandamos los 4 parámetros exactos requeridos
                Reseña r = new Reseña(usuarioLogueado, titulo, nota, comentario);
                comp.agregarReseña(r);

                System.out.println("\n[PUBLICADO] Tu reseña pasó los filtros de calidad.");
                System.out.println("[SISTEMA] El algoritmo ha marcado tu comentario como de alto valor (+20 votos útiles).");
                usuarioLogueado.agregarVotosUtiles(20);
                gu.verificarPromocionAutomatica(usuarioLogueado);
            } else {
                System.out.println("\n[RECHAZADO] Error: Comentario muy superficial. No cumple con las exigencias de especificaciones de hardware.");
            }
        }
    }

    // ==========================================
    //         ACCIONES DE ADMINISTRADOR
    // ==========================================
    private static void revisarSolicitudesAdmin() {
        System.out.println("\n*** AUDITORÍA DE SOLICITUDES PENDIENTES ***");
        if (gc.getListaSolicitudes().isEmpty()) {
            System.out.println("No hay solicitudes de usuarios en la cola de revisión.");
            return;
        }

        System.out.println("Seleccione una propuesta de la lista para auditar:");
        for (int i = 0; i < gc.getListaSolicitudes().size(); i++) {
            System.out.println((i + 1) + ". " + gc.getListaSolicitudes().get(i).getNombre() + " | Porcentaje Sugerido: $" + gc.getListaSolicitudes().get(i).getPrecio());
        }
        System.out.print("Opción: ");
        int sel = leerEntero() - 1;

        if (sel >= 0 && sel < gc.getListaSolicitudes().size()) {
            Componente s = gc.getListaSolicitudes().get(sel);
            System.out.println("\n¿Qué acción desea tomar sobre: " + s.getNombre() + "?");
            System.out.println("1. Aceptar e integrar oficialmente al catálogo");
            System.out.println("2. Rechazar y eliminar de la cola de espera");
            System.out.print("Elección: ");
            int accion = leerEntero();

            if (accion == 1) {
                gc.getListaSolicitudes().remove(sel);
                gc.registrarComponente(s);
                System.out.println("[AUDITADO] El componente fue promovido al catálogo oficial con éxito.");
            } else if (accion == 2) {
                gc.getListaSolicitudes().remove(sel);
                System.out.println("[AUDITADO] Solicitud descartada de forma permanente.");
            }
        }
    }

    private static void registrarHardwareDirectoAdmin() {
        System.out.println("\n*** REGISTRO DIRECTO DE HARDWARE (ADMIN) ***");
        Componente c = capturarDatosComponente();
        gc.registrarComponente(c);
        System.out.println("[SISTEMA] Componente inyectado directamente al catálogo sin filtros de espera.");
    }

    private static void inspeccionarYModificarAdmin() {
        if (gc.getListaComponentes().isEmpty()) {
            System.out.println("Catálogo vacío.");
            return;
        }
        System.out.println("\n*** EDITAR / ELIMINAR HARDWARE REGISTRADO ***");
        for (int i = 0; i < gc.getListaComponentes().size(); i++) {
            System.out.println((i + 1) + ". " + gc.getListaComponentes().get(i).getNombre());
        }
        System.out.print("Seleccione componente: ");
        int sel = leerEntero() - 1;

        if (sel >= 0 && sel < gc.getListaComponentes().size()) {
            Componente c = gc.getListaComponentes().get(sel);

            System.out.println("¿Qué acción desea realizar con " + c.getNombre() + "?");
            System.out.println("1. Modificar sus datos (Precio/Frecuencia)");
            System.out.println("2. ELIMINAR componente por completo del catálogo");
            System.out.print("Opción: ");
            int accion = leerEntero();

            if (accion == 1) {
                System.out.print("Modificar Precio ($) [" + c.getPrecio() + "]: ");
                c.setPrecio(scanner.nextDouble());
                System.out.print("Modificar Frecuencia (GHz) [" + c.getFrecuencia() + "]: ");
                c.setFrecuencia(scanner.nextDouble());
                scanner.nextLine(); // Limpiar búfer
                c.setGama(gc.clasificarGamaAutomatica(c));

                System.out.println("¿Desea auditar y verificar todas las reseñas pendientes? 1. Sí | 2. No");
                if (leerEntero() == 1) {
                    for (Reseña r : c.getReseñas()) {
                        r.setVerificadoPorAdmin(true);
                    }
                    System.out.println("[AUDITORÍA] Todas las críticas se marcaron como (verificado por admin).");
                }
            } else if (accion == 2) {
                gc.eliminarComponenteDelCatalogo(sel);
                System.out.println("[SISTEMA] El componente ha sido eliminado del catálogo oficial con éxito.");
            } else {
                System.out.println("Opción cancelada.");
            }
        }
    }

    // ==========================================
    //       VISTAS COMUNES / SOPORTE
    // ==========================================
    private static void desplegarCatalogoEInspeccionar() {
        System.out.println("\n*** CATÁLOGO OFICIAL DE HARDWARE EN MEMORIA ***");
        if (gc.getListaComponentes().isEmpty()) {
            System.out.println("No hay hardware disponible registrado in el sistema.");
            return;
        }

        for (int i = 0; i < gc.getListaComponentes().size(); i++) {
            Componente c = gc.getListaComponentes().get(i);
            System.out.printf("%d. %-22s | Uso: %-8s | Gama: %-9s | Precio: $%.2f | Score: %.2f%%\n",
                    (i + 1), c.getNombre(), c.getTipoUso(), c.getGama(), c.getPrecio(), gr.calcularPuntuacionPonderada(c));
        }

        System.out.println("\n¿Desea inspeccionar detalladamente un componente específico? 1. Sí | 2. Volver");
        System.out.print("Opción: ");
        if (leerEntero() == 1) {
            System.out.print("Ingrese el número del componente a inspeccionar: ");
            int sel = leerEntero() - 1;
            if (sel >= 0 && sel < gc.getListaComponentes().size()) {
                inspeccionarComponente(gc.getListaComponentes().get(sel));
            } else {
                System.out.println("[ERROR] Índice inválido.");
            }
        }
    }

    private static void inspeccionarComponente(Componente c) {
        System.out.println("\n-------------------------------------------");
        System.out.println("        FICHA TÉCNICA DE COMPONENTE        ");
        System.out.println("-------------------------------------------");
        System.out.println("Nombre:       " + c.getNombre());
        System.out.println("Marca:        " + c.getMarca());
        System.out.println("Precio Ref:   $" + c.getPrecio());
        System.out.println("Frecuencia:   " + c.getFrecuencia() + " GHz");
        System.out.println("Arquitectura: " + c.getArquitectura());
        System.out.println("TDP Máximo:   " + c.getTdp() + " Watts");
        System.out.println("Gama Asignada:" + c.getGama());
        System.out.println("Enfoque/Uso:  " + c.getTipoUso());
        System.out.printf("Rottentometer Ponderado: %.2f%%\n", gr.calcularPuntuacionPonderada(c));
        System.out.println("-------------------------------------------");

        System.out.println("1. Ver Reseñas de Expertos / Administradores");
        System.out.println("2. Ver Reseñas de Usuarios Comunes");
        System.out.println("3. Ver TODAS las reseñas del componente (Sin filtros)");
        System.out.println("4. Regresar");
        System.out.print("Seleccione: ");
        int ver = leerEntero();

        if (ver >= 1 && ver <= 3) {
            System.out.println("\n--- HISTORIAL DE OPINIONES ---");
            boolean vacio = true;
            for (Reseña r : c.getReseñas()) {
                if (r.getAutor() == null) continue;

                String rangoAutor = r.getAutor().getRango();
                String rangoClean = rangoAutor.toLowerCase();
                boolean esCritico = rangoClean.contains("experto") || rangoClean.contains("admin") || rangoClean.contains("administrador");

                // Dentro del modelo Opción 1: Solo expertos, Opción 2: Solo comunes, Opción 3: Mostrar todo sin importar el rango
                if ((ver == 1 && esCritico) || (ver == 2 && !esCritico) || (ver == 3)) {
                    vacio = false;
                    System.out.println("[" + r.getCalificacion() + "/100] \"" + r.getTitulo() + "\" por " + r.getAutor().getUsername() + " (" + rangoAutor + ")");
                    System.out.println("Comentario: " + r.getComentario());
                    if (r.isVerificadoPorAdmin()) {
                        System.out.println(" >> [✓ VERIFICADO POR EL ADMINISTRADOR]");
                    }
                    System.out.println("------------------------------------------------");
                }
            }
            if (vacio) System.out.println("No existen reseñas en esta categoría para este hardware.");
            System.out.println("Presione Enter para salir de la ficha...");
            scanner.nextLine();
        }
    }

    // ==========================================
    //           MÉTODOS DE SOPORTE
    // ==========================================
    private static Componente capturarDatosComponente() {
        System.out.print("Nombre del componente: ");
        String nombre = scanner.nextLine();
        System.out.print("Marca (Intel/AMD/NVIDIA): ");
        String marca = scanner.nextLine();
        System.out.print("Precio ($): ");
        double precio = scanner.nextDouble();
        System.out.print("Frecuencia Base (GHz): ");
        double frec = scanner.nextDouble();
        scanner.nextLine(); // Limpiar búfer
        System.out.print("Arquitectura: ");
        String arq = scanner.nextLine();
        System.out.print("TDP (Watts): ");
        int tdp = scanner.nextInt();
        scanner.nextLine(); // Limpiar búfer

        System.out.println("Seleccione el Tipo de Uso / Enfoque del Componente:");
        System.out.println("1. Gaming / Alto Rendimiento");
        System.out.println("2. Oficina / Productividad Básica");
        System.out.print("Opción: ");
        int opTipo = leerEntero();

        if (opTipo == 1) {
            return new ComponenteGaming(nombre, marca, precio, frec, arq, tdp);
        } else {
            return new ComponenteOficina(nombre, marca, precio, frec, arq, tdp);
        }
    }

    private static int leerEntero() {
        int val = scanner.nextInt();
        scanner.nextLine(); // Limpiar búfer siempre
        return val;
    }
}