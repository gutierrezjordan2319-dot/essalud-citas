package pe.edu.utp.essalud;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import pe.edu.utp.essalud.config.ContextoApp;
import pe.edu.utp.essalud.config.DatabaseInitializer;
import pe.edu.utp.essalud.config.DatosIniciales;
import pe.edu.utp.essalud.controller.LoginController;
import pe.edu.utp.essalud.view.LoginView;

/** Punto de entrada: prepara la base de datos y abre la pantalla de inicio de sesion. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorado) {
            // Se usa el aspecto por defecto de Swing.
        }
        ContextoApp ctx;
        try {
            DatabaseInitializer.inicializar();
            ctx = new ContextoApp();
            DatosIniciales.cargar(ctx);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar o preparar la base de datos MySQL.\n\n"
              + "Verifique que en XAMPP el módulo MySQL esté en Start (verde) y que\n"
              + "config/db.properties tenga el usuario y contraseña correctos.\n\nDetalle: " + e.getMessage(),
                "Error de conexión", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }
        final ContextoApp contexto = ctx;
        SwingUtilities.invokeLater(() -> new LoginController(new LoginView(), contexto).iniciar());
    }
}
