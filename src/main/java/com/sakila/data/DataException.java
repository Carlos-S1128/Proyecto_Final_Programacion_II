package com.sakila.data;

/**
 * Excepción propia de la capa de datos.
 *
 * <p>Permite envolver los errores de JDBC (SQLException) en un mensaje claro
 * en español, sin obligar a la consola a conocer los detalles del motor de
 * base de datos. Al ser una excepción verificada, el compilador obliga a
 * manejarla, lo que hace visible cualquier fallo de persistencia.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class DataException extends Exception {

    private static final long serialVersionUID = 1L;

    public DataException(String mensaje) {
        super(mensaje);
    }

    public DataException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
