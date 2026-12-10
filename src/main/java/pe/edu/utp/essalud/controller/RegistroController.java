package pe.edu.utp.essalud.controller;

import java.awt.Window;
import pe.edu.utp.essalud.config.ContextoApp;
import pe.edu.utp.essalud.view.RegistroView;

public class RegistroController {

    private final RegistroView vista;
    private final ContextoApp ctx;

    public RegistroController(Window padre, ContextoApp ctx) {
        this.vista = new RegistroView(padre);
        this.ctx = ctx;
        vista.getBtnCancelar().addActionListener(e -> vista.dispose());
        vista.getBtnGuardar().addActionListener(e -> Mensajes.ejecutar(vista, this::guardar));
    }

    public void abrir() { vista.setVisible(true); }

    private void guardar() {
        ctx.autenticacion.registrarAsegurado(
            vista.getTxtDni().getText(),
            vista.getTxtNombres().getText(),
            vista.getTxtApellidos().getText(),
            (String) vista.getCbTipo().getSelectedItem(),
            vista.getTxtFechaNac().getText(),
            vista.getTxtTelefono().getText(),
            vista.getTxtCorreo().getText(),
            vista.getChkVulnerable().isSelected(),
            new String(vista.getTxtPassword().getPassword()),
            new String(vista.getTxtConfirmacion().getPassword()));
        Mensajes.info(vista, "Registro exitoso. Ya puede iniciar sesión con su DNI y contraseña.");
        vista.dispose();
    }
}
