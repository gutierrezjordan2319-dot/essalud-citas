package pe.edu.utp.essalud.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class RegistroView extends JDialog {
    private final JTextField txtDni = new JTextField();
    private final JTextField txtNombres = new JTextField();
    private final JTextField txtApellidos = new JTextField();
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[] {"Titular", "Derechohabiente"});
    private final JTextField txtFechaNac = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JCheckBox chkVulnerable = new JCheckBox("Condición de vulnerabilidad (adulto mayor, gestante, discapacidad...)");
    private final JPasswordField txtPassword = new JPasswordField();
    private final JPasswordField txtConfirmacion = new JPasswordField();
    private final JButton btnGuardar = new JButton("Registrarme");
    private final JButton btnCancelar = new JButton("Cancelar");

    public RegistroView(Window padre) {
        super(padre, "Registro de asegurado", ModalityType.APPLICATION_MODAL);
        JPanel form = new JPanel(new GridLayout(0, 1, 4, 6));
        form.add(UI.fila("DNI (8 dígitos)", txtDni));
        form.add(UI.fila("Nombres", txtNombres));
        form.add(UI.fila("Apellidos", txtApellidos));
        form.add(UI.fila("Tipo de afiliación", cbTipo));
        form.add(UI.fila("Nacimiento (AAAA-MM-DD)", txtFechaNac));
        form.add(UI.fila("Teléfono", txtTelefono));
        form.add(UI.fila("Correo", txtCorreo));
        form.add(chkVulnerable);
        form.add(UI.fila("Contraseña", txtPassword));
        form.add(UI.fila("Repetir contraseña", txtConfirmacion));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
        setSize(560, 520);
        setLocationRelativeTo(padre);
    }

    public JTextField getTxtDni() { return txtDni; }
    public JTextField getTxtNombres() { return txtNombres; }
    public JTextField getTxtApellidos() { return txtApellidos; }
    public JComboBox<String> getCbTipo() { return cbTipo; }
    public JTextField getTxtFechaNac() { return txtFechaNac; }
    public JTextField getTxtTelefono() { return txtTelefono; }
    public JTextField getTxtCorreo() { return txtCorreo; }
    public JCheckBox getChkVulnerable() { return chkVulnerable; }
    public JPasswordField getTxtPassword() { return txtPassword; }
    public JPasswordField getTxtConfirmacion() { return txtConfirmacion; }
    public JButton getBtnGuardar() { return btnGuardar; }
    public JButton getBtnCancelar() { return btnCancelar; }
}
