package com.sakila.vista;

import com.sakila.controlers.FilmController;
import com.sakila.controlers.InventoryController;
import com.sakila.controlers.StoreController;
import com.sakila.data.DataException;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.util.Consola;

import java.util.List;

/**
 * Menú de gestión del inventario físico de películas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuInventario {

    private final InventoryController inventario;

    private final FilmController peliculas;

    private final StoreController tiendas;

    private final Formulario<Inventory> formulario;

    public MenuInventario(InventoryController inventario, FilmController peliculas,
            StoreController tiendas) {
        this.inventario = inventario;
        this.peliculas = peliculas;
        this.tiendas = tiendas;
        this.formulario = Formularios.inventario(peliculas, tiendas);
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Inventario de películas");
            Consola.info("1. Listar todo");
            Consola.info("2. Listar por película");
            Consola.info("3. Listar por tienda");
            Consola.info("4. Crear copia");
            Consola.info("5. Editar copia");
            Consola.info("6. Eliminar copia");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        Consola.imprimirLista("Inventario", inventario.listar(),
                                formulario.encabezados());
                        break;
                    case 2:
                        listarPorPelicula();
                        break;
                    case 3:
                        listarPorTienda();
                        break;
                    case 4:
                        crear();
                        break;
                    case 5:
                        editar();
                        break;
                    case 6:
                        eliminar();
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        Consola.error("Opción no válida.");
                        break;
                }
            } catch (DataException e) {
                Consola.error(e.getMessage());
            }
            if (!salir) {
                Consola.pausar();
            }
        }
    }

    private void listarPorPelicula() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        List<Inventory> copias = inventario.porPelicula(filmId);
        Consola.imprimirLista("Copias de la película " + filmId, copias,
                formulario.encabezados());
    }

    private void listarPorTienda() throws DataException {
        int storeId = Consola.leerEntero("Id de la tienda: ");
        Consola.imprimirLista("Copias de la tienda " + storeId,
                inventario.porTienda(storeId), formulario.encabezados());
    }

    private void crear() throws DataException {
        Inventory copia = formulario.nuevo();
        Inventory creada = inventario.crear(copia);
        Consola.exito("Copia creada con id " + creada.getInventoryId() + ".");
        mostrarPelicula(creada.getFilmId());
    }

    private void editar() throws DataException {
        int id = Consola.leerEntero("Id de la copia: ");
        Inventory copia = inventario.buscar(id);
        if (copia == null) {
            Consola.error("No existe la copia con id " + id + ".");
            return;
        }
        inventario.actualizar(formulario.editar(copia));
        Consola.exito("Copia actualizada.");
    }

    private void eliminar() throws DataException {
        int id = Consola.leerEntero("Id de la copia: ");
        if (!Consola.confirmar("¿Eliminar la copia " + id + "?")) {
            return;
        }
        if (inventario.eliminar(id)) {
            Consola.exito("Copia eliminada.");
        } else {
            Consola.error("No existe la copia con id " + id + ".");
        }
    }

    private void mostrarPelicula(int filmId) throws DataException {
        Film film = peliculas.buscar(filmId);
        if (film != null) {
            Consola.info("Película: " + film.getTitle());
        }
    }
}
