package pe.edu.utp.essalud.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class CitaMedica {

    private Integer idCita;
    private LocalDate fechaCita;
    private String estado;
    private LocalDateTime fechaRegistro;
    private String motivoConsulta;
    private Integer idAsegurado;
    private Integer idTurno;
    private LocalTime horaInicio;
    private String ambiente;
    private String medico;
    private Integer idEspecialidad;
    private String especialidad;
    private String paciente;
    private String dniPaciente;
    private boolean vulnerable;

    public Integer getIdCita() { return idCita; }
    public void setIdCita(Integer idCita) { this.idCita = idCita; }
    public LocalDate getFechaCita() { return fechaCita; }
    public void setFechaCita(LocalDate fechaCita) { this.fechaCita = fechaCita; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
    public String getMotivoConsulta() { return motivoConsulta; }
    public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
    public Integer getIdAsegurado() { return idAsegurado; }
    public void setIdAsegurado(Integer idAsegurado) { this.idAsegurado = idAsegurado; }
    public Integer getIdTurno() { return idTurno; }
    public void setIdTurno(Integer idTurno) { this.idTurno = idTurno; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public String getAmbiente() { return ambiente; }
    public void setAmbiente(String ambiente) { this.ambiente = ambiente; }
    public String getMedico() { return medico; }
    public void setMedico(String medico) { this.medico = medico; }
    public Integer getIdEspecialidad() { return idEspecialidad; }
    public void setIdEspecialidad(Integer idEspecialidad) { this.idEspecialidad = idEspecialidad; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public String getPaciente() { return paciente; }
    public void setPaciente(String paciente) { this.paciente = paciente; }
    public String getDniPaciente() { return dniPaciente; }
    public void setDniPaciente(String dniPaciente) { this.dniPaciente = dniPaciente; }
    public boolean isVulnerable() { return vulnerable; }
    public void setVulnerable(boolean vulnerable) { this.vulnerable = vulnerable; }

    public static final String PROGRAMADA = "PROGRAMADA";
    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String REPROGRAMADA = "REPROGRAMADA";
    public static final String CANCELADA = "CANCELADA";

    /** Una cita se puede reprogramar o cancelar si esta activa y su fecha no ha pasado. */
    public boolean isModificable() {
        boolean activa = PROGRAMADA.equals(estado) || CONFIRMADA.equals(estado) || REPROGRAMADA.equals(estado);
        return activa && fechaCita != null && !fechaCita.isBefore(LocalDate.now());
    }
}
