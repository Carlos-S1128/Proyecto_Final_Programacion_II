package com.sakila.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra la conexión JDBC única del sistema.
 *
 * <p>Se implementa como singleton para que todos los contextos compartan la
 * misma conexión y para no estar abriendo y cerrando sesiones en cada
 * operación. La conexión se abre de forma perezosa: el primer contexto que la
 * necesite la crea.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Conexion {

    private static final Conexion INSTANCIA = new Conexion();

    private Connection conexion;

    private Configuracion configuracion;

    private Conexion() {
        this.configuracion = Configuracion.cargar();
    }

    public static Conexion getInstancia() {
        return INSTANCIA;
    }

    public Connection getConexion() throws DataException {
        if (conexion == null) {
            conectar();
        } else {
            try {
                if (conexion.isClosed()) {
                    conectar();
                }
            } catch (SQLException e) {
                conectar();
            }
        }
        return conexion;
    }

    public void conectar() throws DataException {
        String driver = configuracion.getDriver();
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new DataException("No se encontró el driver JDBC '" + driver
                    + "'. Verifique que los archivos .jar estén en la carpeta lib.", e);
        }
        try {
            conexion = DriverManager.getConnection(configuracion.getUrl(),
                    configuracion.getUsuario(), configuracion.getClave());
        } catch (SQLException e) {
            throw new DataException("No se pudo conectar a la base de datos." + System.lineSeparator()
                    + configuracion.getResumen() + System.lineSeparator()
                    + "Detalle: " + e.getMessage(), e);
        }
    }

    public void desconectar() {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            } finally {
                conexion = null;
            }
        }
    }

    public void recargar(Configuracion nueva) throws DataException {
        desconectar();
        this.configuracion = nueva;
        conectar();
    }

    public boolean estaConectada() {
        try {
            return conexion != null && !conexion.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public Configuracion getConfiguracion() {
        return configuracion;
    }
}
