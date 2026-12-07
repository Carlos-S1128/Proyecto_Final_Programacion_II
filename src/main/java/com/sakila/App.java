package com.sakila;

import com.sakila.data.Conexion;
import com.sakila.data.DataException;
import com.sakila.data.InicializadorBD;
import com.sakila.vista.MenuPrincipal;

import java.sql.Connection;

/**
 * Punto de entrada del sistema de renta de películas Sakila.
 *
 * <p>Flujo de arranque:</p>
 * <ol>
 *   <li>Muestra el encabezado del proyecto.</li>
 *   <li>Abre la conexión con los datos de {@code config/db.properties}.</li>
 *   <li>Si es la primera ejecución en modo local, crea y llena la base H2
 *       con el script incluido.</li>
 *   <li>Inicia el menú principal.</li>
 *   <li>Al salir, cierra la conexión.</li>
 * </ol>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        mostrarBanner();
        try {
            Conexion conexion = Conexion.getInstancia();
            Connection cn = conexion.getConexion();
            InicializadorBD.preparar(cn);
            new MenuPrincipal(cn).mostrar();
        } catch (DataException e) {
            System.err.println();
            System.err.println("No se pudo iniciar el sistema: " + e.getMessage());
            System.err.println();
            System.err.println("Sugerencias:");
            System.err.println("  - Revise el archivo config/db.properties.");
            System.err.println("  - Para MySQL importe: mysql -u root -p < db/mysql_sakila.sql");
            System.err.println("  - Para el modo local borre la carpeta data y vuelva a ejecutar.");
            System.exit(1);
        } catch (IllegalStateException e) {
            System.out.println();
            System.out.println("Sesión finalizada.");
        } finally {
            Conexion.getInstancia().desconectar();
        }
    }

    private static void mostrarBanner() {
        System.out.println();
        System.out.println("  ##########################################################");
        System.out.println("  #                                                        #");
        System.out.println("  #        SAKILA - SISTEMA DE RENTA DE PELICULAS          #");
        System.out.println("  #        Proyecto Final de Programacion II (INF514)      #");
        System.out.println("  #        ORM Data Manager + MVC + Reportes               #");
        System.out.println("  #        Autor: Carlos Sanchez   100545405               #");
        System.out.println("  #                                                        #");
        System.out.println("  ##########################################################");
        System.out.println();
    }
}
