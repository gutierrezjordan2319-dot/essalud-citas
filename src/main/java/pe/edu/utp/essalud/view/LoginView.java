package pe.edu.utp.essalud.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginView extends JFrame {
    private final JTextField txtDni = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnIngresar = new JButton("Ingresar");
    private final JButton btnRegistrar = new JButton("Registrarme como asegurado");

    public LoginView() {
        super("EsSalud - Gestión de citas médicas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JLabel titulo = new JLabel("EsSalud · Citas médicas", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 20f));

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 8));
        form.add(UI.fila("DNI", txtDni));
        form.add(UI.fila("Contraseña", txtPassword));
        form.add(btnIngresar);
        form.add(btnRegistrar);

        JLabel ayuda = new JLabel("<html><small>Demo: paciente 70000001 / paciente123 · admisión 10000001 / admin123"
            + " · médico 20000001 / medico123</small></html>");

        JPanel raiz = new JPanel(new BorderLayout(10, 14));
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        raiz.add(titulo, BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(ayuda, BorderLayout.SOUTH);
        setContentPane(raiz);
        setSize(460, 330);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnIngresar);
    }

    public JTextField getTxtDni() { return txtDni; }
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JButton getBtnIngresar() { return btnIngresar; }
    public JButton getBtnRegistrar() { return btnRegistrar; }
}
