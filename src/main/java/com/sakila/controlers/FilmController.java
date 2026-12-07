package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.FilmContext;
import com.sakila.models.Actor;
import com.sakila.models.Category;
import com.sakila.models.Film;
import com.sakila.models.FilmActor;
import com.sakila.models.FilmCategory;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC para la gestión de películas y sus enlaces con actores y
 * categorías.
 *
 * <p>Además del CRUD heredado, resuelve las relaciones de muchos a muchos
 * usando los controladores de las tablas de enlace y las listas en memoria.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class FilmController extends ControladorBase<Film> {

    private final FilmActorController enlacesActor;

    private final FilmCategoryController enlacesCategoria;

    private final ActorController actores;

    private final CategoryController categorias;

    public FilmController(Connection conexion) {
        super(new FilmContext(conexion), "películas", "title", "description", "rating");
        this.enlacesActor = new FilmActorController(conexion);
        this.enlacesCategoria = new FilmCategoryController(conexion);
        this.actores = new ActorController(conexion);
        this.categorias = new CategoryController(conexion);
    }

    public List<Film> buscarPorTitulo(String texto) throws DataException {
        return contexto.buscar(texto, "title");
    }

    public List<Actor> actoresDe(int filmId) throws DataException {
        List<Actor> resultado = new ArrayList<>();
        for (FilmActor enlace : enlacesActor.porPelicula(filmId)) {
            Actor actor = actores.buscar(enlace.getActorId());
            if (actor != null) {
                resultado.add(actor);
            }
        }
        return resultado;
    }

    public List<Category> categoriasDe(int filmId) throws DataException {
        List<Category> resultado = new ArrayList<>();
        for (FilmCategory enlace : enlacesCategoria.porPelicula(filmId)) {
            Category categoria = categorias.buscar(enlace.getCategoryId());
            if (categoria != null) {
                resultado.add(categoria);
            }
        }
        return resultado;
    }

    public void asignarActor(int filmId, int actorId) throws DataException {
        if (buscar(filmId) == null) {
            throw new DataException("No existe la película con id " + filmId + ".");
        }
        if (actores.buscar(actorId) == null) {
            throw new DataException("No existe el actor con id " + actorId + ".");
        }
        enlacesActor.asignar(actorId, filmId);
    }

    public boolean quitarActor(int filmId, int actorId) throws DataException {
        return enlacesActor.quitar(actorId, filmId);
    }

    public void asignarCategoria(int filmId, int categoryId) throws DataException {
        if (buscar(filmId) == null) {
            throw new DataException("No existe la película con id " + filmId + ".");
        }
        if (categorias.buscar(categoryId) == null) {
            throw new DataException("No existe la categoría con id " + categoryId + ".");
        }
        enlacesCategoria.asignar(filmId, categoryId);
    }

    public boolean quitarCategoria(int filmId, int categoryId) throws DataException {
        return enlacesCategoria.quitar(filmId, categoryId);
    }

    public List<Film> porActor(int actorId) throws DataException {
        List<Film> resultado = new ArrayList<>();
        for (FilmActor enlace : enlacesActor.porActor(actorId)) {
            Film pelicula = contexto.get(enlace.getFilmId());
            if (pelicula != null) {
                resultado.add(pelicula);
            }
        }
        return resultado;
    }

    public List<Film> porCategoria(int categoryId) throws DataException {
        List<Film> resultado = new ArrayList<>();
        for (FilmCategory enlace : enlacesCategoria.porCategoria(categoryId)) {
            Film pelicula = contexto.get(enlace.getFilmId());
            if (pelicula != null) {
                resultado.add(pelicula);
            }
        }
        return resultado;
    }

    public FilmActorController getEnlacesActor() {
        return enlacesActor;
    }

    public FilmCategoryController getEnlacesCategoria() {
        return enlacesCategoria;
    }
}
