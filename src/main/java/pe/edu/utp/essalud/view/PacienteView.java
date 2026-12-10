package pe.edu.utp.essalud.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import pe.edu.utp.essalud.model.Especialidad;
import pe.edu.utp.essalud.model.Medico;

public class PacienteView extends JFrame {
    private final JLabel lblBienvenida = new JLabel();
    private final JButton btnCerrarSesion = new JButton("Cerrar sesión");

    // Pestaña 1: consultar y reservar
    private final JComboBox<Especialidad> cbEspecialidad = new JComboBox<>();
    private final JComboBox<Medico> cbMedico = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(10);
    private final JButton btnBuscar = new JButton("Buscar horarios");
    private final DefaultTableModel modeloTurnos = UI.modelo("Fecha", "Hora", "Médico", "Especialidad", "Ambiente");
    private final JTable tblTurnos = UI.tabla(modeloTurnos);
    private final JTextField txtMotivo = new JTextField(30);
    private final JButton btnReservar = new JButton("Reservar cita");

    // Pestaña 2: mis citas
    private final DefaultTableModel modeloCitas =
        UI.modelo("N°", "Fecha", "Hora", "Médico", "Especialidad", "Ambiente", "Estado");
    private final JTable tblCitas = UI.tabla(modeloCitas);
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JButton btnReprogramar = new JButton("Reprogramar");
    private final JButton btnCancelar = new JButton("Cancelar cita");

    public PacienteView() {
        super("EsSalud - Portal del asegurado");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        lblBienvenida.setFont(lblBienvenida.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        cabecera.add(lblBienvenida, BorderLayout.WEST);
        cabecera.add(btnCerrarSesion, BorderLayout.EAST);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        filtros.add(new JLabel("Especialidad:"));
        filtros.add(cbEspecialidad);
        filtros.add(new JLabel("Médico:"));
        filtros.add(cbMedico);
        filtros.add(new JLabel("Fecha (AAAA-MM-DD, opcional):"));
        filtros.add(txtFecha);
        filtros.add(btnBuscar);

        JPanel reserva = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        reserva.add(new JLabel("Motivo de consulta (opcional):"));
        reserva.add(txtMotivo);
        reserva.add(btnReservar);

        JPanel tab1 = new JPanel(new BorderLayout());
        tab1.add(filtros, BorderLayout.NORTH);
        tab1.add(new JScrollPane(tblTurnos), BorderLayout.CENTER);
        tab1.add(reserva, BorderLayout.SOUTH);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        acciones.add(btnActualizar);
        acciones.add(btnReprogramar);
        acciones.add(btnCancelar);
        JPanel tab2 = new JPanel(new BorderLayout());
        tab2.add(new JScrollPane(tblCitas), BorderLayout.CENTER);
        tab2.add(acciones, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Consultar y reservar", tab1);
        tabs.addTab("Mis citas", tab2);

        getContentPane().add(cabecera, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
        setSize(980, 560);
        setLocationRelativeTo(null);
    }

    public JLabel getLblBienvenida() { return lblBienvenida; }
    public JButton getBtnCerrarSesion() { return btnCerrarSesion; }
    public JComboBox<Especialidad> getCbEspecialidad() { return cbEspecialidad; }
    public JComboBox<Medico> getCbMedico() { return cbMedico; }
    public JTextField getTxtFecha() { return txtFecha; }
    public JButton getBtnBuscar() { return btnBuscar; }
    public DefaultTableModel getModeloTurnos() { return modeloTurnos; }
    public JTable getTblTurnos() { return tblTurnos; }
    public JTextField getTxtMotivo() { return txtMotivo; }
    public JButton getBtnReservar() { return btnReservar; }
    public DefaultTableModel getModeloCitas() { return modeloCitas; }
    public JTable getTblCitas() { return tblCitas; }
    public JButton getBtnActualizar() { return btnActualizar; }
    public JButton getBtnReprogramar() { return btnReprogramar; }
    public JButton getBtnCancelar() { return btnCancelar; }
}
