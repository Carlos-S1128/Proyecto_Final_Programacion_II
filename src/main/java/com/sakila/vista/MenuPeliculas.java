package com.sakila.vista;

import com.sakila.controlers.ActorController;
import com.sakila.controlers.CategoryController;
import com.sakila.controlers.FilmController;
import com.sakila.controlers.InventoryController;
import com.sakila.controlers.LanguageController;
import com.sakila.data.DataException;
import com.sakila.models.Film;
import com.sakila.reports.Tabla;
import com.sakila.util.Consola;

import java.util.List;

/**
 * Menú de gestión de películas, con sus actores, categorías e inventario.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuPeliculas {

    private final FilmController peliculas;

    private final ActorController actores;

    private final CategoryController categorias;

    private final InventoryController inventario;

    private final Formulario<Film> formulario;

    public MenuPeliculas(FilmController peliculas, ActorController actores,
            CategoryController categorias, InventoryController inventario,
            LanguageController idiomas) {
        this.peliculas = peliculas;
        this.actores = actores;
        this.categorias = categorias;
        this.inventario = inventario;
        this.formulario = Formularios.pelicula(idiomas);
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Películas");
            Consola.info("1. Listar todas");
            Consola.info("2. Buscar por título");
            Consola.info("3. Ver detalle (actores, categorías e inventario)");
            Consola.info("4. Crear película");
            Consola.info("5. Editar película");
            Consola.info("6. Eliminar película");
            Consola.info("7. Asignar actor");
            Consola.info("8. Quitar actor");
            Consola.info("9. Asignar categoría");
            Consola.info("10. Quitar categoría");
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
                        Consola.imprimirLista("Películas", peliculas.listar(),
                                formulario.encabezados());
                        break;
                    case 2:
                        buscar();
                        break;
                    case 3:
                        detalle();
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
                    case 7:
                        asignarActor();
                        break;
                    case 8:
                        quitarActor();
                        break;
                    case 9:
                        asignarCategoria();
                        break;
                    case 10:
                        quitarCategoria();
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

    private void buscar() throws DataException {
        String texto = Consola.leerObligatorio("Parte del título: ");
        List<Film> encontradas = peliculas.buscarPorTitulo(texto);
        Consola.imprimirLista("Resultados", encontradas, formulario.encabezados());
    }

    private void detalle() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        Film film = peliculas.buscar(filmId);
        if (film == null) {
            Consola.error("No existe la película con id " + filmId + ".");
            return;
        }
        Tabla datos = new Tabla("Datos de la película", Film.ENCABEZADOS);
        datos.agregar(film.toFila());
        datos.imprimir();
        Consola.info("Sinopsis: " + (film.getDescription() == null ? "(sin dato)"
                : film.getDescription()));
        Consola.info("Costo de reposición: " + film.getReplacementCost()
                + " | Contenido especial: " + (film.getSpecialFeatures() == null
                ? "(sin dato)" : film.getSpecialFeatures()));
        Consola.imprimirLista("Actores", peliculas.actoresDe(filmId),
                com.sakila.models.Actor.ENCABEZADOS);
        Consola.imprimirLista("Categorías", peliculas.categoriasDe(filmId),
                com.sakila.models.Category.ENCABEZADOS);
        Consola.imprimirLista("Copias en inventario", inventario.porPelicula(filmId),
                com.sakila.models.Inventory.ENCABEZADOS);
    }

    private void crear() throws DataException {
        Film film = formulario.nuevo();
        Film creada = peliculas.crear(film);
        Consola.exito("Película creada con id " + creada.getFilmId() + ".");
    }

    private void editar() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        Film film = peliculas.buscar(filmId);
        if (film == null) {
            Consola.error("No existe la película con id " + filmId + ".");
            return;
        }
        peliculas.actualizar(formulario.editar(film));
        Consola.exito("Película actualizada.");
    }

    private void eliminar() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        if (!Consola.confirmar("¿Eliminar la película " + filmId + "?")) {
            return;
        }
        if (peliculas.eliminar(filmId)) {
            Consola.exito("Película eliminada.");
        } else {
            Consola.error("No existe la película con id " + filmId + ".");
        }
    }

    private void asignarActor() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        Consola.imprimirLista("Actores disponibles", actores.listar(),
                com.sakila.models.Actor.ENCABEZADOS);
        int actorId = Consola.leerEntero("Id del actor: ");
        peliculas.asignarActor(filmId, actorId);
        Consola.exito("Actor asignado.");
    }

    private void quitarActor() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        Consola.imprimirLista("Actores de la película", peliculas.actoresDe(filmId),
                com.sakila.models.Actor.ENCABEZADOS);
        int actorId = Consola.leerEntero("Id del actor: ");
        if (peliculas.quitarActor(filmId, actorId)) {
            Consola.exito("Actor quitado de la película.");
        } else {
            Consola.error("No existía esa participación.");
        }
    }

    private void asignarCategoria() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        Consola.imprimirLista("Categorías disponibles", categorias.listar(),
                com.sakila.models.Category.ENCABEZADOS);
        int categoryId = Consola.leerEntero("Id de la categoría: ");
        peliculas.asignarCategoria(filmId, categoryId);
        Consola.exito("Categoría asignada.");
    }

    private void quitarCategoria() throws DataException {
        int filmId = Consola.leerEntero("Id de la película: ");
        Consola.imprimirLista("Categorías de la película", peliculas.categoriasDe(filmId),
                com.sakila.models.Category.ENCABEZADOS);
        int categoryId = Consola.leerEntero("Id de la categoría: ");
        if (peliculas.quitarCategoria(filmId, categoryId)) {
            Consola.exito("Categoría quitada de la película.");
        } else {
            Consola.error("No existía esa clasificación.");
        }
    }
}
