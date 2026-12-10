package pe.edu.utp.essalud.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import pe.edu.utp.essalud.config.ContextoApp;
import pe.edu.utp.essalud.model.Medico;
import pe.edu.utp.essalud.model.Turno;
import pe.edu.utp.essalud.model.Usuario;
import pe.edu.utp.essalud.util.Fechas;
import pe.edu.utp.essalud.util.ReglaNegocioException;
import pe.edu.utp.essalud.view.AgendaView;

/** Controlador de Admision/Coordinador y Medico: RF-07 gestionar agenda (el medico solo consulta la suya). */
public class AgendaController {

    private final AgendaView vista;
    private final ContextoApp ctx;
    private final Usuario usuario;
    private List<Turno> turnosMostrados = new ArrayList<>();

    public AgendaController(AgendaView vista, ContextoApp ctx, Usuario usuario, LoginController login) {
        this.vista = vista;
        this.ctx = ctx;
        this.usuario = usuario;
        vista.getBtnConsultar().addActionListener(e -> Mensajes.ejecutar(vista, this::consultar));
        vista.getBtnBloquear().addActionListener(e -> Mensajes.ejecutar(vista, () -> cambiarBloqueo(true)));
        vista.getBtnDesbloquear().addActionListener(e -> Mensajes.ejecutar(vista, () -> cambiarBloqueo(false)));
        vista.getBtnCrear().addActionListener(e -> Mensajes.ejecutar(vista, this::crearTurnos));
        vista.getBtnCerrarSesion().addActionListener(e -> {
            vista.dispose();
            login.iniciar();
        });
    }

    public void iniciar() {
        vista.getLblBienvenida().setText((usuario.isMedico() ? "Médico: " : "Personal de Admisión: ") + usuario.getNombre());
        vista.getTxtFecha().setText(LocalDate.now().toString());
        vista.getTxtFechaNueva().setText(LocalDate.now().plusDays(1).toString());
        Mensajes.ejecutar(vista, () -> {
            List<Medico> medicos = ctx.agenda.listarMedicos();
            DefaultComboBoxModel<Medico> filtro = new DefaultComboBoxModel<>();
            DefaultComboBoxModel<Medico> nuevo = new DefaultComboBoxModel<>();
            if (usuario.isAdmision()) {
                Medico todos = new Medico();
                todos.setNombres("(Todos)");
                filtro.addElement(todos);
            }
            for (Medico m : medicos) {
                if (usuario.isAdmision() || m.getIdMedico().equals(usuario.getIdMedico())) {
                    filtro.addElement(m);
                }
                nuevo.addElement(m);
            }
            vista.getCbMedico().setModel(filtro);
            vista.getCbMedicoNuevo().setModel(nuevo);
            if (!usuario.isAdmision()) {
                // El medico solo consulta su propia agenda: no puede crear ni bloquear turnos.
                vista.getCbMedico().setEnabled(false);
                vista.getPanelCrear().setVisible(false);
                vista.getBtnBloquear().setVisible(false);
                vista.getBtnDesbloquear().setVisible(false);
            }
            consultar();
        });
        vista.setVisible(true);
    }

    private Integer medicoFiltro() {
        Medico m = (Medico) vista.getCbMedico().getSelectedItem();
        return m == null ? null : m.getIdMedico();
    }

    private void consultar() {
        LocalDate fecha = Fechas.parseFecha(vista.getTxtFecha().getText(), "Fecha");
        turnosMostrados = ctx.agenda.listarAgenda(medicoFiltro(), fecha);
        vista.getModelo().setRowCount(0);
        for (Turno t : turnosMostrados) {
            vista.getModelo().addRow(new Object[] {
                Fechas.hora(t.getHoraInicio()) + " - " + Fechas.hora(t.getHoraFin()), t.getMedico(), t.getAmbiente(),
                t.getEstadoTexto(), t.getPaciente() == null ? "" : t.getPaciente(),
                t.getPaciente() != null && t.isVulnerable() ? "SÍ (vulnerable)" : ""});
        }
    }

    private void cambiarBloqueo(boolean bloquear) {
        int fila = vista.getTabla().getSelectedRow();
        if (fila < 0) {
            throw new ReglaNegocioException("Seleccione un turno de la tabla.");
        }
        int idTurno = turnosMostrados.get(fila).getIdTurno();
        if (bloquear) {
            ctx.agenda.bloquear(idTurno);
        } else {
            ctx.agenda.desbloquear(idTurno);
        }
        consultar();
    }

    private void crearTurnos() {
        Medico m = (Medico) vista.getCbMedicoNuevo().getSelectedItem();
        if (m == null) {
            throw new ReglaNegocioException("Seleccione un médico.");
        }
        LocalDate fecha = Fechas.parseFecha(vista.getTxtFechaNueva().getText(), "Fecha");
        int cantidad = ctx.agenda.crearTurnos(
            m.getIdMedico(), fecha,
            Fechas.parseHora(vista.getTxtInicio().getText(), "Inicio"),
            Fechas.parseHora(vista.getTxtFin().getText(), "Fin"),
            (Integer) vista.getCbDuracion().getSelectedItem(),
            vista.getTxtAmbiente().getText().trim());
        Mensajes.info(vista, "Se crearon " + cantidad + " turnos para " + m.getNombreCompleto() + ".");
        vista.getTxtFecha().setText(fecha.toString());
        consultar();
    }
}
