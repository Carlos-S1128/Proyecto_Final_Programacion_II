package com.sakila.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Ejecuta los scripts SQL que crean y llenan la base de datos local.
 *
 * <p>El script se lee desde los recursos del proyecto (carpeta {@code db}) y
 * se divide en sentencias respetando las comillas simples, porque varios
 * textos contienen apóstrofes y puntos. No se usa ninguna herramienta
 * externa: es JDBC puro.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class ScriptSql {

    private ScriptSql() {
    }

    public static int ejecutar(Connection conexion, Reader lector) throws DataException {
        int ejecutadas = 0;
        StringBuilder sentencia = new StringBuilder();
        boolean enCadena = false;
        try (BufferedReader br = new BufferedReader(lector)) {
            int caracter;
            while ((caracter = br.read()) != -1) {
                char c = (char) caracter;
                if (enCadena) {
                    sentencia.append(c);
                    if (c == '\'') {
                        enCadena = false;
                    }
                    continue;
                }
                if (c == '\'') {
                    enCadena = true;
                    sentencia.append(c);
                } else if (c == '-' && br.markSupported()) {
                    // Se ignoran los comentarios de línea que empiezan con "--".
                    br.mark(2);
                    int siguiente = br.read();
                    if (siguiente == '-') {
                        int fin;
                        do {
                            fin = br.read();
                        } while (fin != -1 && fin != '\n');
                        sentencia.append('\n');
                    } else {
                        br.reset();
                        sentencia.append(c);
                    }
                } else if (c == ';') {
                    ejecutarSentencia(conexion, sentencia.toString());
                    ejecutadas++;
                    sentencia.setLength(0);
                } else {
                    sentencia.append(c);
                }
            }
            if (!sentencia.toString().trim().isEmpty()) {
                ejecutarSentencia(conexion, sentencia.toString());
                ejecutadas++;
            }
            return ejecutadas;
        } catch (IOException e) {
            throw new DataException("No se pudo leer el script SQL: " + e.getMessage(), e);
        }
    }

    private static void ejecutarSentencia(Connection conexion, String sql) throws DataException {
        String limpia = sql.trim();
        if (limpia.isEmpty()) {
            return;
        }
        try (Statement st = conexion.createStatement()) {
            st.execute(limpia);
        } catch (SQLException e) {
            String resumen = limpia.length() > 120 ? limpia.substring(0, 120) + "..." : limpia;
            throw new DataException("Error al ejecutar el script SQL cerca de: " + resumen
                    + System.lineSeparator() + e.getMessage(), e);
        }
    }
}
