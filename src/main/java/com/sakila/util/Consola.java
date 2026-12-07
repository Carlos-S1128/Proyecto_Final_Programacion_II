package com.sakila.util;

import com.sakila.models.ModeloBase;
import com.sakila.reports.Tabla;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Utilidades para la interfaz de usuario de consola.
 *
 * <p>Centraliza la lectura de datos con validación y la impresión de mensajes,
 * de modo que los menús no repitan el manejo de {@link Scanner} ni las
 * conversiones de tipos. Las fechas, montos y números se vuelven a pedir
 * cuando el usuario escribe algo inválido.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Consola {

    private static final Scanner LECTOR = new Scanner(System.in, "UTF-8");

    private Consola() {
    }

    public static String leer(String mensaje) {
        System.out.print(mensaje);
        if (!LECTOR.hasNextLine()) {
            throw new IllegalStateException("Fin de la entrada de datos.");
        }
        return LECTOR.nextLine().trim();
    }

    public static String leerObligatorio(String mensaje) {
        while (true) {
            String valor = leer(mensaje);
            if (!valor.isEmpty()) {
                return valor;
            }
            error("Este dato es obligatorio.");
        }
    }

    public static String leerDefecto(String mensaje, String actual) {
        String valor = leer(mensaje + " [" + (actual == null ? "" : actual) + "]: ");
        return valor.isEmpty() ? actual : valor;
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            String valor = leer(mensaje);
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                error("Debe escribir un número entero.");
            }
        }
    }

    public static int leerEnteroDefecto(String mensaje, int actual) {
        String valor = leer(mensaje + " [" + actual + "]: ");
        if (valor.isEmpty()) {
            return actual;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            error("Valor no válido; se conserva " + actual + ".");
            return actual;
        }
    }

    public static Integer leerEnteroOpcional(String mensaje, Integer actual) {
        String valor = leer(mensaje + " [" + (actual == null ? "vacío" : actual) + "]: ");
        if (valor.isEmpty()) {
            return actual;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            error("Valor no válido; se conserva el anterior.");
            return actual;
        }
    }

    public static BigDecimal leerMonto(String mensaje) {
        while (true) {
            try {
                return Validador.convertirMonto(leer(mensaje), "monto");
            } catch (IllegalArgumentException e) {
                error(e.getMessage());
            }
        }
    }

    public static BigDecimal leerMontoDefecto(String mensaje, BigDecimal actual) {
        String valor = leer(mensaje + " [" + (actual == null ? "0.00" : actual) + "]: ");
        if (valor.isEmpty()) {
            return actual;
        }
        try {
            return new BigDecimal(valor.replace(',', '.'));
        } catch (NumberFormatException e) {
            error("Monto no válido; se conserva el anterior.");
            return actual;
        }
    }

    public static LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return Validador.convertirFecha(leer(mensaje), "fecha");
            } catch (IllegalArgumentException e) {
                error(e.getMessage());
            }
        }
    }

    public static LocalDateTime leerFechaHora(String mensaje, LocalDateTime actual) {
        while (true) {
            String valor = leer(mensaje + " [" + Validador.formatear(actual) + "]: ");
            if (valor.isEmpty()) {
                return actual;
            }
            try {
                return Validador.convertirFechaHora(valor, "fecha y hora");
            } catch (IllegalArgumentException e) {
                error(e.getMessage());
            }
        }
    }

    public static boolean confirmar(String mensaje) {
        String respuesta = leer(mensaje + " (s/n): ");
        return respuesta.equalsIgnoreCase("s") || respuesta.equalsIgnoreCase("si")
                || respuesta.equalsIgnoreCase("sí");
    }

    public static void pausar() {
        leer("Presione ENTER para continuar...");
    }

    public static void titulo(String titulo) {
        System.out.println();
        System.out.println("==============================================");
        System.out.println("  " + titulo);
        System.out.println("==============================================");
    }

    public static void info(String mensaje) {
        System.out.println(mensaje);
    }

    public static void exito(String mensaje) {
        System.out.println("[OK] " + mensaje);
    }

    public static void error(String mensaje) {
        System.out.println("[ERROR] " + mensaje);
    }

    public static void imprimirLista(String titulo, List<? extends ModeloBase> registros,
            String[] encabezados) {
        if (registros.isEmpty()) {
            info("(No hay registros para mostrar).");
            return;
        }
        Tabla tabla = new Tabla(titulo, encabezados);
        for (ModeloBase registro : registros) {
            tabla.agregar(registro.toFila());
        }
        tabla.imprimir();
    }

    public static void imprimirTabla(Tabla tabla) {
        tabla.imprimir();
    }
}
