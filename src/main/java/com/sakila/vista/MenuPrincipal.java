package com.sakila.vista;

import com.sakila.controlers.ActorController;
import com.sakila.controlers.AddressController;
import com.sakila.controlers.CategoryController;
import com.sakila.controlers.CityController;
import com.sakila.controlers.CountryController;
import com.sakila.controlers.CustomerController;
import com.sakila.controlers.FilmController;
import com.sakila.controlers.InventoryController;
import com.sakila.controlers.LanguageController;
import com.sakila.controlers.PaymentController;
import com.sakila.controlers.RentalController;
import com.sakila.controlers.StaffController;
import com.sakila.controlers.StoreController;
import com.sakila.data.Conexion;
import com.sakila.data.DataException;
import com.sakila.reports.ServicioReportes;
import com.sakila.util.Consola;

import java.sql.Connection;

/**
 * Menú principal del sistema Sakila.
 *
 * <p>Construye los controladores una sola vez y los comparte con los menús
 * de cada módulo. Si se cambia la configuración de la base de datos, los
 * controladores se reconstruyen con la conexión nueva.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuPrincipal {

    private Connection conexion;

    private CountryController paises;

    private CityController ciudades;

    private AddressController direcciones;

    private LanguageController idiomas;

    private CategoryController categorias;

    private ActorController actores;

    private FilmController peliculas;

    private StoreController tiendas;

    private StaffController empleados;

    private CustomerController clientes;

    private InventoryController inventario;

    private RentalController rentas;

    private PaymentController pagos;

    private ServicioReportes reportes;

    public MenuPrincipal(Connection conexion) {
        this.conexion = conexion;
        crearControladores();
    }

    private void crearControladores() {
        this.paises = new CountryController(conexion);
        this.ciudades = new CityController(conexion);
        this.direcciones = new AddressController(conexion);
        this.idiomas = new LanguageController(conexion);
        this.categorias = new CategoryController(conexion);
        this.actores = new ActorController(conexion);
        this.peliculas = new FilmController(conexion);
        this.tiendas = new StoreController(conexion);
        this.empleados = new StaffController(conexion);
        this.clientes = new CustomerController(conexion);
        this.inventario = new InventoryController(conexion);
        this.rentas = new RentalController(conexion);
        this.pagos = new PaymentController(conexion);
        this.reportes = new ServicioReportes(conexion);
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("SISTEMA DE RENTA DE PELÍCULAS SAKILA");
            Consola.info(" 1. Catálogos (país, ciudad, dirección, idioma, categoría, actor)");
            Consola.info(" 2. Películas y sus actores/categorías");
            Consola.info(" 3. Clientes");
            Consola.info(" 4. Tiendas y empleados");
            Consola.info(" 5. Inventario");
            Consola.info(" 6. Rentas y devoluciones");
            Consola.info(" 7. Pagos y cobranzas");
            Consola.info(" 8. Reportes y estadísticas");
            Consola.info(" 9. Configuración de la base de datos");
            Consola.info("10. Acerca del proyecto");
            Consola.info(" 0. Salir");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        new MenuCatalogos(paises, ciudades, direcciones, idiomas, categorias,
                                actores).mostrar();
                        break;
                    case 2:
                        new MenuPeliculas(peliculas, actores, categorias, inventario,
                                idiomas).mostrar();
                        break;
                    case 3:
                        new MenuClientes(clientes, tiendas, direcciones).mostrar();
                        break;
                    case 4:
                        new MenuTiendas(tiendas, empleados, direcciones).mostrar();
                        break;
                    case 5:
                        new MenuInventario(inventario, peliculas, tiendas).mostrar();
                        break;
                    case 6:
                        new MenuRentas(rentas, clientes, inventario, peliculas).mostrar();
                        break;
                    case 7:
                        new MenuPagos(pagos, clientes).mostrar();
                        break;
                    case 8:
                        new MenuReportes(reportes).mostrar();
                        break;
                    case 9:
                        cambiarConfiguracion();
                        break;
                    case 10:
                        acercaDe();
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        Consola.error("Opción no válida.");
                        Consola.pausar();
                        break;
                }
            } catch (DataException e) {
                Consola.error(e.getMessage());
                Consola.pausar();
            }
        }
        Consola.info("Gracias por usar el sistema Sakila.");
    }

    private void cambiarConfiguracion() throws DataException {
        MenuConfiguracion menu = new MenuConfiguracion();
        if (menu.mostrar()) {
            this.conexion = Conexion.getInstancia().getConexion();
            crearControladores();
            Consola.exito("Controladores reconstruidos con la nueva conexión.");
        }
    }

    private void acercaDe() {
        Consola.titulo("Acerca del proyecto");
        Consola.info("Proyecto final de Programación II (INF514) - Java Programming");
        Consola.info("Universidad Autónoma de Santo Domingo (UASD)");
        Consola.info("Caso: ORM Data Manager de mysql.sakila DB");
        Consola.info("Autor: Carlos Sanchez  100545405");
        Consola.info("Arquitectura: MVC + ORM con JDBC, patrón Template Method");
        Consola.info("Base de datos objetivo: MySQL; demostración local con H2 en modo MySQL");
        Consola.info("Documentación: README.md, UML y Javadoc en docs/");
        Consola.pausar();
    }
}
