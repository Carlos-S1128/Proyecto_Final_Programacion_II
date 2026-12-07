package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.FilmCategoryContext;
import com.sakila.models.FilmCategory;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador MVC de las clasificaciones película-categoría (tabla de enlace).
 *
 * <p>Al igual que {@link FilmActorController}, usa una clave primaria
 * compuesta formada por {@code film_id} y {@code category_id}.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class FilmCategoryController extends ControladorBase<FilmCategory> {

    public FilmCategoryController(Connection conexion) {
        super(new FilmCategoryContext(conexion), "clasificaciones de películas");
    }

    public List<FilmCategory> porPelicula(int filmId) throws DataException {
        return contexto.get("film_id", filmId);
    }

    public List<FilmCategory> porCategoria(int categoryId) throws DataException {
        return contexto.get("category_id", categoryId);
    }

    public FilmCategory buscar(int filmId, int categoryId) throws DataException {
        return contexto.get(clave(filmId, categoryId));
    }

    public FilmCategory asignar(int filmId, int categoryId) throws DataException {
        FilmCategory enlace = new FilmCategory();
        enlace.setFilmId(filmId);
        enlace.setCategoryId(categoryId);
        return crear(enlace);
    }

    public boolean quitar(int filmId, int categoryId) throws DataException {
        boolean eliminado = contexto.delete(clave(filmId, categoryId));
        if (eliminado) {
            listar();
        }
        return eliminado;
    }

    private Map<String, Object> clave(int filmId, int categoryId) {
        Map<String, Object> clave = new LinkedHashMap<>();
        clave.put("film_id", filmId);
        clave.put("category_id", categoryId);
        return clave;
    }
}
