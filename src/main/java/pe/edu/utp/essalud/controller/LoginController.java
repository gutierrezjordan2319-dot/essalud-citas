package pe.edu.utp.essalud.controller;

import pe.edu.utp.essalud.config.ContextoApp;
import pe.edu.utp.essalud.model.Usuario;
import pe.edu.utp.essalud.view.AgendaView;
import pe.edu.utp.essalud.view.LoginView;
import pe.edu.utp.essalud.view.PacienteView;

public class LoginController {

    private final LoginView vista;
    private final ContextoApp ctx;

    public LoginController(LoginView vista, ContextoApp ctx) {
        this.vista = vista;
        this.ctx = ctx;
        vista.getBtnIngresar().addActionListener(e -> Mensajes.ejecutar(vista, this::ingresar));
        vista.getBtnRegistrar().addActionListener(e -> new RegistroController(vista, ctx).abrir());
    }

    public void iniciar() {
        vista.getTxtDni().setText("");
        vista.getTxtPassword().setText("");
        vista.setVisible(true);
    }

    private void ingresar() {
        String dni = vista.getTxtDni().getText();
        String password = new String(vista.getTxtPassword().getPassword());
        Usuario u = ctx.autenticacion.autenticar(dni, password);
        vista.setVisible(false);
        if (u.isPaciente()) {
            new PacienteController(new PacienteView(), ctx, u, this).iniciar();
        } else {
            new AgendaController(new AgendaView(), ctx, u, this).iniciar();
        }
    }
}
