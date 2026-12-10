package pe.edu.utp.essalud.controller;

import java.awt.Component;
import javax.swing.JOptionPane;
import pe.edu.utp.essalud.util.DatosException;
import pe.edu.utp.essalud.util.ReglaNegocioException;

/** Ejecuta acciones de la vista mostrando los errores de forma amigable. */
final class Mensajes {
    private Mensajes() { }

    static void ejecutar(Component padre, Runnable accion) {
        try {
            accion.run();
        } catch (ReglaNegocioException e) {
            JOptionPane.showMessageDialog(padre, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (DatosException e) {
            JOptionPane.showMessageDialog(padre, e.getMessage(), "Error de base de datos", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(padre, "Ocurrió un error inesperado: " + e, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void info(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "EsSalud", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmar(Component padre, String texto) {
        return JOptionPane.showConfirmDialog(padre, texto, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
