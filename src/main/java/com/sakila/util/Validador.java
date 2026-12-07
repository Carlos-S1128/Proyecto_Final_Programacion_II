package com.sakila.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

/**
 * Validaciones con expresiones regulares usadas por la interfaz de consola y
 * por los contextos de datos.
 *
 * <p>Se validan fechas, cédulas dominicanas, números de seguro social (SSN),
 * teléfonos y correos electrónicos. Las expresiones se compilan una sola vez
 * como constantes {@code static final} para no perder rendimiento.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Validador {

    public static final String REGEX_FECHA = "^\\d{4}-\\d{2}-\\d{2}$";

    public static final String REGEX_CEDULA = "^\\d{3}-\\d{7}-\\d$";

    public static final String REGEX_SSN = "^\\d{3}-\\d{2}-\\d{4}$";

    public static final String REGEX_TELEFONO = "^(\\+?\\d{1,3}[- ]?)?\\d{3}-\\d{3}-\\d{4}$";

    public static final String REGEX_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final Pattern FECHA = Pattern.compile(REGEX_FECHA);

    private static final Pattern CEDULA = Pattern.compile(REGEX_CEDULA);

    private static final Pattern SSN = Pattern.compile(REGEX_SSN);

    private static final Pattern TELEFONO = Pattern.compile(REGEX_TELEFONO);

    private static final Pattern EMAIL = Pattern.compile(REGEX_EMAIL);

    private Validador() {
    }

    public static boolean esFecha(String fecha) {
        if (fecha == null || !FECHA.matcher(fecha).matches()) {
            return false;
        }
        try {
            LocalDate.parse(fecha, FORMATO_FECHA);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean esCedula(String cedula) {
        return cedula != null && CEDULA.matcher(cedula).matches();
    }

    public static boolean esSsn(String ssn) {
        return ssn != null && SSN.matcher(ssn).matches();
    }

    public static boolean esTelefono(String telefono) {
        return telefono != null && TELEFONO.matcher(telefono).matches();
    }

    public static boolean esEmail(String correo) {
        return correo != null && EMAIL.matcher(correo).matches();
    }

    public static LocalDate convertirFecha(String texto, String campo) {
        if (!esFecha(texto)) {
            throw new IllegalArgumentException("El campo '" + campo
                    + "' debe tener una fecha válida con formato aaaa-MM-dd.");
        }
        return LocalDate.parse(texto, FORMATO_FECHA);
    }

    public static LocalDateTime convertirFechaHora(String texto, String campo) {
        if (texto == null || !texto.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}$")) {
            throw new IllegalArgumentException("El campo '" + campo
                    + "' debe tener el formato aaaa-MM-dd HH:mm.");
        }
        try {
            return LocalDateTime.parse(texto, FORMATO_FECHA_HORA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha y hora de '" + campo + "' no es válida.");
        }
    }

    public static BigDecimal convertirMonto(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo '" + campo + "' es obligatorio.");
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un monto numérico.");
        }
    }

    public static int convertirEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un número entero.");
        }
    }

    public static String formatear(LocalDateTime valor) {
        return valor == null ? "" : valor.format(FORMATO_FECHA_HORA);
    }

    public static String formatear(LocalDate valor) {
        return valor == null ? "" : valor.format(FORMATO_FECHA);
    }

    public static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
