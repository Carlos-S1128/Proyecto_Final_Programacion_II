package com.sakila.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Prepara la base de datos local la primera vez que se ejecuta el programa.
 *
 * <p>Si la tabla {@code country} no existe o está vacía, se ejecuta el script
 * {@code db/h2_sakila.sql} incluido en el proyecto. Así el estudiante puede
 * demostrar el sistema sin instalar MySQL. Para MySQL se recomienda importar
 * el script {@code db/mysql_sakila.sql} con el cliente de MySQL.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class InicializadorBD {

    private InicializadorBD() {
    }

    public static void preparar(Connection conexion) throws DataException {
        Configuracion configuracion = Conexion.getInstancia().getConfiguracion();
        if (!configuracion.isInicializar() || tieneDatos(conexion)) {
            return;
        }
        if (!"h2".equalsIgnoreCase(configuracion.getMotor())) {
            System.err.println("La base de datos MySQL no tiene la tabla country.");
            System.err.println("Importe primero el script db/mysql_sakila.sql:");
            System.err.println("  mysql -u root -p < db/mysql_sakila.sql");
            return;
        }
        String script = configuracion.getScript();
        try (Reader lector = abrirScript(script)) {
            int sentencias = ScriptSql.ejecutar(conexion, lector);
            System.out.println("Base de datos local creada con " + sentencias
                    + " sentencias (" + script + ").");
        } catch (IOException e) {
            throw new DataException("No se encontró el script de datos '" + script
                    + "'. Verifique la carpeta db.", e);
        }
    }

    private static Reader abrirScript(String ruta) throws IOException {
        String recurso = ruta.startsWith("/") ? ruta : "/" + ruta;
        InputStream entrada = InicializadorBD.class.getResourceAsStream(recurso);
        if (entrada != null) {
            return new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        }
        Path archivo = Paths.get(ruta);
        if (Files.isReadable(archivo)) {
            return Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
        }
        throw new IOException("Recurso no encontrado: " + ruta);
    }

    private static boolean tieneDatos(Connection conexion) {
        try {
            if (!existeTabla(conexion, "country")) {
                return false;
            }
            try (Statement st = conexion.createStatement();
                    ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM country")) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean existeTabla(Connection conexion, String tabla) throws SQLException {
        DatabaseMetaData meta = conexion.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                if (tabla.equalsIgnoreCase(rs.getString("TABLE_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }
}
