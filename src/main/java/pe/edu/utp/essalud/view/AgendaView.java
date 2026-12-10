package pe.edu.utp.essalud.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import pe.edu.utp.essalud.model.Medico;

public class AgendaView extends JFrame {
    private final JLabel lblBienvenida = new JLabel();
    private final JButton btnCerrarSesion = new JButton("Cerrar sesión");

    private final JComboBox<Medico> cbMedico = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(10);
    private final JButton btnConsultar = new JButton("Consultar agenda");
    private final DefaultTableModel modelo = UI.modelo("Hora", "Médico", "Ambiente", "Estado", "Paciente", "Prioritario");
    private final JTable tabla = UI.tabla(modelo);
    private final JButton btnBloquear = new JButton("Bloquear turno");
    private final JButton btnDesbloquear = new JButton("Desbloquear turno");

    private final JPanel panelCrear = new JPanel();
    private final JComboBox<Medico> cbMedicoNuevo = new JComboBox<>();
    private final JTextField txtFechaNueva = new JTextField(10);
    private final JTextField txtInicio = new JTextField("08:00", 5);
    private final JTextField txtFin = new JTextField("13:00", 5);
    private final JComboBox<Integer> cbDuracion = new JComboBox<>(new Integer[] {15, 20, 30, 45, 60});
    private final JTextField txtAmbiente = new JTextField("Consultorio 101", 12);
    private final JButton btnCrear = new JButton("Crear turnos");

    public AgendaView() {
        super("EsSalud - Gestión de agenda médica");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        cbDuracion.setSelectedItem(30);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        lblBienvenida.setFont(lblBienvenida.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        cabecera.add(lblBienvenida, BorderLayout.WEST);
        cabecera.add(btnCerrarSesion, BorderLayout.EAST);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filtros.add(new JLabel("Médico:"));
        filtros.add(cbMedico);
        filtros.add(new JLabel("Fecha (AAAA-MM-DD):"));
        filtros.add(txtFecha);
        filtros.add(btnConsultar);
        filtros.add(btnBloquear);
        filtros.add(btnDesbloquear);

        panelCrear.setBorder(BorderFactory.createTitledBorder("Crear turnos (Personal de Admisión / Coordinador)"));
        panelCrear.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelCrear.add(new JLabel("Médico:"));
        panelCrear.add(cbMedicoNuevo);
        panelCrear.add(new JLabel("Fecha:"));
        panelCrear.add(txtFechaNueva);
        panelCrear.add(new JLabel("Inicio:"));
        panelCrear.add(txtInicio);
        panelCrear.add(new JLabel("Fin:"));
        panelCrear.add(txtFin);
        panelCrear.add(new JLabel("Duración (min):"));
        panelCrear.add(cbDuracion);
        panelCrear.add(new JLabel("Ambiente:"));
        panelCrear.add(txtAmbiente);
        panelCrear.add(btnCrear);

        JPanel norte = new JPanel();
        norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));
        norte.add(cabecera);
        norte.add(filtros);

        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(tabla), BorderLayout.CENTER);
        getContentPane().add(panelCrear, BorderLayout.SOUTH);
        setSize(1100, 620);
        setLocationRelativeTo(null);
    }

    public JLabel getLblBienvenida() { return lblBienvenida; }
    public JButton getBtnCerrarSesion() { return btnCerrarSesion; }
    public JComboBox<Medico> getCbMedico() { return cbMedico; }
    public JTextField getTxtFecha() { return txtFecha; }
    public JButton getBtnConsultar() { return btnConsultar; }
    public DefaultTableModel getModelo() { return modelo; }
    public JTable getTabla() { return tabla; }
    public JButton getBtnBloquear() { return btnBloquear; }
    public JButton getBtnDesbloquear() { return btnDesbloquear; }
    public JPanel getPanelCrear() { return panelCrear; }
    public JComboBox<Medico> getCbMedicoNuevo() { return cbMedicoNuevo; }
    public JTextField getTxtFechaNueva() { return txtFechaNueva; }
    public JTextField getTxtInicio() { return txtInicio; }
    public JTextField getTxtFin() { return txtFin; }
    public JComboBox<Integer> getCbDuracion() { return cbDuracion; }
    public JTextField getTxtAmbiente() { return txtAmbiente; }
    public JButton getBtnCrear() { return btnCrear; }
}
