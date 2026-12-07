package com.sakila.vista;

import com.sakila.data.Conexion;
import com.sakila.data.Configuracion;
import com.sakila.data.DataException;
import com.sakila.data.InicializadorBD;
import com.sakila.util.Consola;

import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Menú para ver y cambiar la configuración de la base de datos.
 *
 * <p>Permite trabajar con el modo local (H2 en modo MySQL) o con un servidor
 * MySQL. Antes de guardar una configuración MySQL se prueba la conexión, para
 * no dejar el sistema apuntando a una base que no responde.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuConfiguracion {

    public MenuConfiguracion() {
    }

    public boolean mostrar() {
        boolean reiniciar = false;
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Configuración de la base de datos");
            Consola.info("1. Ver configuración actual");
            Consola.info("2. Configurar MySQL");
            Consola.info("3. Volver al modo local (H2)");
            Consola.info("4. Probar la conexión");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return reiniciar;
            }
            switch (opcion) {
                case 1:
                    ver();
                    break;
                case 2:
                    reiniciar = configurarMysql() || reiniciar;
                    break;
                case 3:
                    reiniciar = modoLocal() || reiniciar;
                    break;
                case 4:
                    probar();
                    break;
                case 0:
                    salir = true;
                    break;
                default:
                    Consola.error("Opción no válida.");
                    break;
            }
            if (!salir) {
                Consola.pausar();
            }
        }
        return reiniciar;
    }

    private void ver() {
        Configuracion configuracion = Conexion.getInstancia().getConfiguracion();
        Consola.info(configuracion.getResumen());
        Consola.info("Archivo: " + Configuracion.RUTA_ARCHIVO);
        Consola.info("Datos locales: " + Paths.get("data").toAbsolutePath());
        Consola.info("Exportaciones: " + Paths.get("exportaciones").toAbsolutePath());
    }

    private boolean configurarMysql() {
        String host = Consola.leerDefecto("Servidor", "localhost");
        String puerto = Consola.leerDefecto("Puerto", "3306");
        String baseDatos = Consola.leerDefecto("Base de datos", "sakila");
        String usuario = Consola.leerDefecto("Usuario", "root");
        String clave = Consola.leer("Contraseña: ");
        String url = "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
                + "&characterEncoding=UTF-8";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection prueba = DriverManager.getConnection(url, usuario, clave)) {
                if (!prueba.isValid(3)) {
                    throw new SQLException("El servidor no respondió a la prueba de conexión.");
                }
                Consola.exito("Conexión MySQL verificada.");
            }
            Configuracion nueva = Configuracion.guardar("mysql", url, usuario, clave);
            Conexion.getInstancia().recargar(nueva);
            // A partir de aquí la conexión ya cambió, aunque la base no tenga
            // todavía las tablas; los controladores deben reconstruirse.
            InicializadorBD.preparar(Conexion.getInstancia().getConexion());
            Consola.exito("Configuración MySQL guardada.");
            return true;
        } catch (ClassNotFoundException e) {
            Consola.error("No se encontró el driver MySQL en la carpeta lib.");
        } catch (SQLException e) {
            Consola.error("No se pudo conectar a MySQL: " + e.getMessage());
            Consola.info("Verifique que el servidor esté encendido y que exista la base "
                    + "de datos. Puede crearla con: mysql -u root -p < db/mysql_sakila.sql");
        } catch (IOException e) {
            Consola.error("No se pudo guardar la configuración: " + e.getMessage());
        } catch (DataException e) {
            Consola.error(e.getMessage());
            return Conexion.getInstancia().estaConectada();
        }
        return false;
    }

    private boolean modoLocal() {
        try {
            Configuracion nueva = Configuracion.guardar("h2", Configuracion.URL_H2,
                    "sa", "");
            Conexion.getInstancia().recargar(nueva);
            InicializadorBD.preparar(Conexion.getInstancia().getConexion());
            Consola.exito("Modo local H2 activado.");
            return true;
        } catch (IOException e) {
            Consola.error("No se pudo guardar la configuración: " + e.getMessage());
        } catch (DataException e) {
            Consola.error(e.getMessage());
            return Conexion.getInstancia().estaConectada();
        }
        return false;
    }

    private void probar() {
        try {
            Connection conexion = Conexion.getInstancia().getConexion();
            Consola.exito("Conexión activa: " + conexion.getMetaData().getURL());
        } catch (DataException e) {
            Consola.error(e.getMessage());
        } catch (SQLException e) {
            Consola.error("La conexión no responde: " + e.getMessage());
        }
    }

}
