package com.sakila.data;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Lee y guarda la configuración de conexión a la base de datos.
 *
 * <p>La configuración se almacena en {@code config/db.properties} para no
 * escribir la contraseña dentro del código fuente. Si el archivo no existe,
 * se crea con los valores del modo local (H2 en modo MySQL), de manera que el
 * proyecto se pueda ejecutar sin instalar un servidor. También se pueden
 * sobrescribir los valores con propiedades del sistema, por ejemplo
 * {@code -Dsakila.url=jdbc:h2:mem:prueba}.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Configuracion {

    public static final String RUTA_ARCHIVO = "config/db.properties";

    public static final String URL_H2 =
            "jdbc:h2:file:./data/sakila;MODE=MySQL;DATABASE_TO_LOWER=TRUE";

    public static final String URL_MYSQL =
            "jdbc:mysql://localhost:3306/sakila?useSSL=false&serverTimezone=UTC"
            + "&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";

    private final Properties propiedades;

    private Configuracion(Properties propiedades) {
        this.propiedades = propiedades;
    }

    public static Configuracion cargar() {
        Properties predeterminadas = new Properties();
        predeterminadas.setProperty("db.motor", "h2");
        predeterminadas.setProperty("db.url", URL_H2);
        predeterminadas.setProperty("db.usuario", "sa");
        predeterminadas.setProperty("db.clave", "");
        predeterminadas.setProperty("db.driver", "org.h2.Driver");
        predeterminadas.setProperty("db.inicializar", "true");
        predeterminadas.setProperty("db.script", "db/h2_sakila.sql");

        Properties cargadas = new Properties(predeterminadas);
        File archivo = new File(RUTA_ARCHIVO);
        if (archivo.isFile()) {
            try (InputStreamReader lector = new InputStreamReader(
                    new FileInputStream(archivo), StandardCharsets.UTF_8)) {
                cargadas.load(lector);
            } catch (IOException e) {
                System.err.println("No se pudo leer " + RUTA_ARCHIVO + ": " + e.getMessage());
            }
        } else {
            try {
                guardarArchivo(cargadas);
            } catch (IOException e) {
                System.err.println("No se pudo crear " + RUTA_ARCHIVO + ": " + e.getMessage());
            }
        }
        return new Configuracion(cargadas);
    }

    public static Configuracion guardar(String motor, String url, String usuario, String clave)
            throws IOException {
        Properties nuevas = new Properties();
        boolean esMysql = "mysql".equalsIgnoreCase(motor);
        nuevas.setProperty("db.motor", esMysql ? "mysql" : "h2");
        nuevas.setProperty("db.url", url);
        nuevas.setProperty("db.usuario", usuario);
        nuevas.setProperty("db.clave", clave);
        nuevas.setProperty("db.driver", esMysql ? "com.mysql.cj.jdbc.Driver" : "org.h2.Driver");
        nuevas.setProperty("db.inicializar", "true");
        nuevas.setProperty("db.script", esMysql ? "db/mysql_sakila.sql" : "db/h2_sakila.sql");
        guardarArchivo(nuevas);
        return new Configuracion(nuevas);
    }

    private static void guardarArchivo(Properties props) throws IOException {
        File archivo = new File(RUTA_ARCHIVO);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta);
        }
        Properties completas = new Properties();
        for (String nombre : props.stringPropertyNames()) {
            completas.setProperty(nombre, props.getProperty(nombre));
        }
        try (FileOutputStream salida = new FileOutputStream(archivo);
                OutputStreamWriter escritor = new OutputStreamWriter(
                        salida, StandardCharsets.UTF_8)) {
            completas.store(escritor,
                    "Configuracion del proyecto final Sakila - Programacion II");
        }
    }

    private String leer(String clave) {
        String sistema = System.getProperty(clave);
        if (sistema != null) {
            return sistema;
        }
        return propiedades.getProperty(clave, "");
    }

    public String getMotor() {
        return leer("db.motor");
    }

    public String getUrl() {
        return leer("db.url");
    }

    public String getUsuario() {
        return leer("db.usuario");
    }

    public String getClave() {
        return leer("db.clave");
    }

    public String getDriver() {
        return leer("db.driver");
    }

    public boolean isInicializar() {
        return Boolean.parseBoolean(leer("db.inicializar"));
    }

    public String getScript() {
        return leer("db.script");
    }

    public String getResumen() {
        return "Motor: " + getMotor() + System.lineSeparator()
                + "URL: " + getUrl() + System.lineSeparator()
                + "Usuario: " + getUsuario();
    }
}
