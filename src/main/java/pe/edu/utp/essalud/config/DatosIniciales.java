package pe.edu.utp.essalud.config;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import pe.edu.utp.essalud.model.Asegurado;
import pe.edu.utp.essalud.model.Especialidad;
import pe.edu.utp.essalud.model.Medico;
import pe.edu.utp.essalud.model.Usuario;
import pe.edu.utp.essalud.util.Seguridad;

/** Carga datos de demostracion (especialidades, medicos, usuarios y turnos de los proximos 7 dias). */
public final class DatosIniciales {

    private DatosIniciales() { }

    public static void cargar(ContextoApp ctx) {
        if (ctx.usuarioDAO.contar() == 0) {
            cargarCatalogoYUsuarios(ctx);
        }
        generarTurnos(ctx);
    }

    private static void cargarCatalogoYUsuarios(ContextoApp ctx) {
        String[][] especialidades = {
            {"Medicina General", "Atención primaria y consulta general"},
            {"Cardiología", "Enfermedades del corazón"},
            {"Pediatría", "Atención de niños y adolescentes"},
            {"Dermatología", "Enfermedades de la piel"},
            {"Traumatología", "Huesos, músculos y articulaciones"},
            {"Ginecología", "Salud de la mujer"}
        };
        String[][] medicos = {
            {"Carlos", "Mendoza Rivas"}, {"Lucía", "Paredes Soto"},
            {"Jorge", "Salazar Núñez"}, {"Patricia", "Quispe Huamán"},
            {"Ricardo", "Vargas Torres"}, {"Elena", "Castillo Ramos"},
            {"Miguel", "Flores Aguilar"}, {"Rosa", "Cárdenas Peña"},
            {"Luis", "Ortega Medina"}, {"Carmen", "Delgado Ríos"},
            {"Andrés", "Rojas Campos"}, {"Sofía", "Lara Valdez"}
        };
        int colegiatura = 10000;
        Integer primerMedico = null;
        for (int i = 0; i < especialidades.length; i++) {
            Especialidad e = new Especialidad();
            e.setNombre(especialidades[i][0]);
            e.setDescripcion(especialidades[i][1]);
            int idEsp = ctx.especialidadDAO.insertar(e);
            for (int j = 0; j < 2; j++) {
                String[] n = medicos[i * 2 + j];
                Medico m = new Medico();
                m.setColegiatura("CMP" + (colegiatura++));
                m.setNombres(n[0]);
                m.setApellidos(n[1]);
                m.setCorreo(n[0].toLowerCase().replace("é", "e").replace("á", "a").replace("í", "i") + "@essalud.demo");
                m.setIdEspecialidad(idEsp);
                int idMed = ctx.medicoDAO.insertar(m);
                if (primerMedico == null) {
                    primerMedico = idMed;
                }
            }
        }

        crearUsuario(ctx, "10000001", "admin123", Usuario.ADMISION, "Coordinador de Programación", null, null);
        crearUsuario(ctx, "20000001", "medico123", Usuario.MEDICO, "Dr. Carlos Mendoza Rivas", null, primerMedico);
        crearPaciente(ctx, "70000001", "paciente123", "Ana", "Torres Quispe", false);
        crearPaciente(ctx, "70000002", "paciente123", "Julio", "Ramírez Soto", true);
    }

    private static void crearPaciente(ContextoApp ctx, String dni, String pass, String nombres, String apellidos,
                                      boolean vulnerable) {
        Asegurado a = new Asegurado();
        a.setDni(dni);
        a.setNombres(nombres);
        a.setApellidos(apellidos);
        a.setTipoAfiliacion("Titular");
        a.setFechaNacimiento(vulnerable ? LocalDate.of(1948, 5, 20) : LocalDate.of(1990, 3, 14));
        a.setCorreo(nombres.toLowerCase() + "@correo.demo");
        a.setTelefono("999000111");
        a.setCondicionVulnerabilidad(vulnerable);
        int idAseg = ctx.aseguradoDAO.insertar(a);
        crearUsuario(ctx, dni, pass, Usuario.PACIENTE, nombres + " " + apellidos, idAseg, null);
    }

    private static void crearUsuario(ContextoApp ctx, String dni, String pass, String rol, String nombre,
                                     Integer idAsegurado, Integer idMedico) {
        Usuario u = new Usuario();
        u.setDni(dni);
        u.setPasswordHash(Seguridad.hash(pass));
        u.setRol(rol);
        u.setNombre(nombre);
        u.setIdAsegurado(idAsegurado);
        u.setIdMedico(idMedico);
        ctx.usuarioDAO.insertar(u);
    }

    /** Garantiza turnos de 08:00 a 13:00 (cada 30 min) para los proximos 7 dias habiles de cada medico. */
    private static void generarTurnos(ContextoApp ctx) {
        List<Medico> medicos = ctx.medicoDAO.listar();
        LocalDate hoy = LocalDate.now();
        for (Medico m : medicos) {
            for (int d = 0; d < 7; d++) {
                LocalDate fecha = hoy.plusDays(d);
                if (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    continue;
                }
                if (!ctx.turnoDAO.existenTurnos(m.getIdMedico(), fecha)) {
                    ctx.agenda.crearTurnos(m.getIdMedico(), fecha, LocalTime.of(8, 0), LocalTime.of(13, 0), 30,
                        "Consultorio " + (100 + m.getIdMedico()));
                }
            }
        }
    }
}
