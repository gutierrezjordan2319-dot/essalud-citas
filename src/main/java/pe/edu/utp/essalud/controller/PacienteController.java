package pe.edu.utp.essalud.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import pe.edu.utp.essalud.config.ContextoApp;
import pe.edu.utp.essalud.model.CitaMedica;
import pe.edu.utp.essalud.model.Especialidad;
import pe.edu.utp.essalud.model.Medico;
import pe.edu.utp.essalud.model.Turno;
import pe.edu.utp.essalud.model.Usuario;
import pe.edu.utp.essalud.util.Fechas;
import pe.edu.utp.essalud.util.ReglaNegocioException;
import pe.edu.utp.essalud.view.PacienteView;
import pe.edu.utp.essalud.view.ReprogramarView;

/** Controlador del asegurado: RF-02 consultar, RF-03 reservar, RF-05 reprogramar, RF-06 cancelar. */
public class PacienteController {

    private final PacienteView vista;
    private final ContextoApp ctx;
    private final Usuario usuario;
    private final LoginController login;

    private List<Turno> turnosMostrados = new ArrayList<>();
    private List<CitaMedica> citasMostradas = new ArrayList<>();
    private List<Medico> todosLosMedicos = new ArrayList<>();

    public PacienteController(PacienteView vista, ContextoApp ctx, Usuario usuario, LoginController login) {
        this.vista = vista;
        this.ctx = ctx;
        this.usuario = usuario;
        this.login = login;

        vista.getCbEspecialidad().addActionListener(e -> cargarMedicos());
        vista.getBtnBuscar().addActionListener(e -> Mensajes.ejecutar(vista, this::buscar));
        vista.getBtnReservar().addActionListener(e -> Mensajes.ejecutar(vista, this::reservar));
        vista.getBtnActualizar().addActionListener(e -> Mensajes.ejecutar(vista, this::cargarCitas));
        vista.getBtnCancelar().addActionListener(e -> Mensajes.ejecutar(vista, this::cancelar));
        vista.getBtnReprogramar().addActionListener(e -> Mensajes.ejecutar(vista, this::abrirReprogramar));
        vista.getBtnCerrarSesion().addActionListener(e -> {
            vista.dispose();
            login.iniciar();
        });
    }

    public void iniciar() {
        vista.getLblBienvenida().setText("Bienvenido(a), " + usuario.getNombre());
        Mensajes.ejecutar(vista, () -> {
            todosLosMedicos = ctx.disponibilidad.listarMedicos();
            DefaultComboBoxModel<Especialidad> m = new DefaultComboBoxModel<>();
            Especialidad todas = new Especialidad();
            todas.setNombre("(Todas)");
            m.addElement(todas);
            for (Especialidad e : ctx.disponibilidad.listarEspecialidades()) {
                m.addElement(e);
            }
            vista.getCbEspecialidad().setModel(m);
            cargarMedicos();
            buscar();
            cargarCitas();
        });
        vista.setVisible(true);
    }

    private void cargarMedicos() {
        Especialidad esp = (Especialidad) vista.getCbEspecialidad().getSelectedItem();
        DefaultComboBoxModel<Medico> m = new DefaultComboBoxModel<>();
        Medico todos = new Medico();
        todos.setNombres("(Todos)");
        m.addElement(todos);
        for (Medico med : todosLosMedicos) {
            if (esp == null || esp.getIdEspecialidad() == null || esp.getIdEspecialidad().equals(med.getIdEspecialidad())) {
                m.addElement(med);
            }
        }
        vista.getCbMedico().setModel(m);
    }

    private void buscar() {
        Especialidad esp = (Especialidad) vista.getCbEspecialidad().getSelectedItem();
        Medico med = (Medico) vista.getCbMedico().getSelectedItem();
        String textoFecha = vista.getTxtFecha().getText();
        LocalDate fecha = textoFecha == null || textoFecha.isBlank() ? null : Fechas.parseFecha(textoFecha, "Fecha");
        turnosMostrados = ctx.disponibilidad.consultar(
            esp == null ? null : esp.getIdEspecialidad(), med == null ? null : med.getIdMedico(), fecha);
        vista.getModeloTurnos().setRowCount(0);
        for (Turno t : turnosMostrados) {
            vista.getModeloTurnos().addRow(new Object[] {
                Fechas.fecha(t.getFecha()), Fechas.hora(t.getHoraInicio()), t.getMedico(),
                t.getEspecialidad(), t.getAmbiente()});
        }
        if (turnosMostrados.isEmpty()) {
            Mensajes.info(vista, "No hay horarios disponibles para los criterios seleccionados. Pruebe otra búsqueda.");
        }
    }

    private void reservar() {
        int fila = vista.getTblTurnos().getSelectedRow();
        if (fila < 0) {
            throw new ReglaNegocioException("Seleccione un horario de la tabla para reservar.");
        }
        Turno t = turnosMostrados.get(fila);
        CitaMedica c = ctx.citas.programar(usuario.getIdAsegurado(), t.getIdTurno(), vista.getTxtMotivo().getText());
        vista.getTxtMotivo().setText("");
        Mensajes.info(vista, "Cita registrada (" + c.getEstado() + ")\n" + c.getEspecialidad() + " con " + c.getMedico()
            + "\n" + Fechas.fecha(c.getFechaCita()) + " a las " + Fechas.hora(c.getHoraInicio())
            + " - " + c.getAmbiente());
        buscar();
        cargarCitas();
    }

    private void cargarCitas() {
        citasMostradas = ctx.citas.listarDelAsegurado(usuario.getIdAsegurado());
        vista.getModeloCitas().setRowCount(0);
        for (CitaMedica c : citasMostradas) {
            vista.getModeloCitas().addRow(new Object[] {
                c.getIdCita(), Fechas.fecha(c.getFechaCita()), Fechas.hora(c.getHoraInicio()), c.getMedico(),
                c.getEspecialidad(), c.getAmbiente(), c.getEstado()});
        }
    }

    private CitaMedica citaSeleccionada() {
        int fila = vista.getTblCitas().getSelectedRow();
        if (fila < 0) {
            throw new ReglaNegocioException("Seleccione una cita de la tabla.");
        }
        return citasMostradas.get(fila);
    }

    private void cancelar() {
        CitaMedica c = citaSeleccionada();
        if (!Mensajes.confirmar(vista, "¿Desea cancelar la cita de " + c.getEspecialidad() + " del "
                + Fechas.fecha(c.getFechaCita()) + " a las " + Fechas.hora(c.getHoraInicio()) + "?")) {
            return;
        }
        ctx.citas.cancelar(c.getIdCita(), usuario.getIdAsegurado());
        Mensajes.info(vista, "La cita fue cancelada y el horario quedó libre.");
        cargarCitas();
        buscar();
    }

    private void abrirReprogramar() {
        CitaMedica cita = citaSeleccionada();
        if (!cita.isModificable()) {
            throw new ReglaNegocioException("Esta cita ya no se puede reprogramar (está cancelada o ya pasó).");
        }
        ReprogramarView dlg = new ReprogramarView(vista);
        dlg.getLblActual().setText("  Cita actual: " + cita.getEspecialidad() + " - " + Fechas.fecha(cita.getFechaCita())
            + " " + Fechas.hora(cita.getHoraInicio()) + ". Elija un nuevo horario de la misma especialidad:");
        List<Turno> opciones = ctx.disponibilidad.consultar(cita.getIdEspecialidad(), null, null);
        for (Turno t : opciones) {
            dlg.getModelo().addRow(new Object[] {
                Fechas.fecha(t.getFecha()), Fechas.hora(t.getHoraInicio()), t.getMedico(), t.getAmbiente()});
        }
        dlg.getBtnCerrar().addActionListener(e -> dlg.dispose());
        dlg.getBtnConfirmar().addActionListener(e -> Mensajes.ejecutar(dlg, () -> {
            int fila = dlg.getTabla().getSelectedRow();
            if (fila < 0) {
                throw new ReglaNegocioException("Seleccione el nuevo horario.");
            }
            CitaMedica c = ctx.citas.reprogramar(cita.getIdCita(), usuario.getIdAsegurado(),
                opciones.get(fila).getIdTurno());
            Mensajes.info(dlg, "Cita reprogramada para el " + Fechas.fecha(c.getFechaCita()) + " a las "
                + Fechas.hora(c.getHoraInicio()) + ".");
            dlg.dispose();
            cargarCitas();
            buscar();
        }));
        dlg.setVisible(true);
    }
}
