package pe.edu.utp.essalud.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class Fechas {
    private static final DateTimeFormatter VISTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Fechas() { }

    public static LocalDate parseFecha(String texto, String campo) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe tener el formato AAAA-MM-DD (ejemplo: 2026-12-15).");
        }
    }

    public static LocalTime parseHora(String texto, String campo) {
        try {
            return LocalTime.parse(texto.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ReglaNegocioException("El campo \"" + campo + "\" debe tener el formato HH:mm (ejemplo: 08:30).");
        }
    }

    public static String fecha(LocalDate f) { return f == null ? "" : f.format(VISTA); }

    public static String hora(LocalTime h) { return h == null ? "" : h.format(HORA); }
}
