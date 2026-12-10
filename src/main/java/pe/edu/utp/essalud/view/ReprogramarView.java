package pe.edu.utp.essalud.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ReprogramarView extends JDialog {
    private final JLabel lblActual = new JLabel();
    private final DefaultTableModel modelo = UI.modelo("Fecha", "Hora", "Médico", "Ambiente");
    private final JTable tabla = UI.tabla(modelo);
    private final JButton btnConfirmar = new JButton("Confirmar nuevo horario");
    private final JButton btnCerrar = new JButton("Cerrar");

    public ReprogramarView(Window padre) {
        super(padre, "Reprogramar cita", ModalityType.APPLICATION_MODAL);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnCerrar);
        botones.add(btnConfirmar);
        getContentPane().add(lblActual, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(tabla), BorderLayout.CENTER);
        getContentPane().add(botones, BorderLayout.SOUTH);
        setSize(700, 420);
        setLocationRelativeTo(padre);
    }

    public JLabel getLblActual() { return lblActual; }
    public DefaultTableModel getModelo() { return modelo; }
    public JTable getTabla() { return tabla; }
    public JButton getBtnConfirmar() { return btnConfirmar; }
    public JButton getBtnCerrar() { return btnCerrar; }
}
