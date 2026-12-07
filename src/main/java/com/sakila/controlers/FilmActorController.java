package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.FilmActorContext;
import com.sakila.models.FilmActor;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador MVC de las participaciones actor-película (tabla de enlace).
 *
 * <p>La clave de esta tabla es compuesta, por eso la búsqueda y la eliminación
 * se hacen con los dos identificadores en un {@link Map}, en lugar de usar el
 * método heredado que recibe un solo id.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class FilmActorController extends ControladorBase<FilmActor> {

    public FilmActorController(Connection conexion) {
        super(new FilmActorContext(conexion), "participaciones de actores");
    }

    public List<FilmActor> porPelicula(int filmId) throws DataException {
        return contexto.get("film_id", filmId);
    }

    public List<FilmActor> porActor(int actorId) throws DataException {
        return contexto.get("actor_id", actorId);
    }

    public FilmActor buscar(int actorId, int filmId) throws DataException {
        return contexto.get(clave(actorId, filmId));
    }

    public FilmActor asignar(int actorId, int filmId) throws DataException {
        FilmActor enlace = new FilmActor();
        enlace.setActorId(actorId);
        enlace.setFilmId(filmId);
        return crear(enlace);
    }

    public boolean quitar(int actorId, int filmId) throws DataException {
        boolean eliminado = contexto.delete(clave(actorId, filmId));
        if (eliminado) {
            listar();
        }
        return eliminado;
    }

    private Map<String, Object> clave(int actorId, int filmId) {
        Map<String, Object> clave = new LinkedHashMap<>();
        clave.put("actor_id", actorId);
        clave.put("film_id", filmId);
        return clave;
    }
}
