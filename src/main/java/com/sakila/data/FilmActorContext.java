package com.sakila.data;

import com.sakila.models.FilmActor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>film_actor</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link FilmActor} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class FilmActorContext extends DataContext<FilmActor> {

    public FilmActorContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return FilmActor.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"actor_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return false;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "actor_id",
            "film_id",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(FilmActor entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("actor_id", entidad.getActorId());
        datos.put("film_id", entidad.getFilmId());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected FilmActor mapear(ResultSet rs) throws SQLException {
        FilmActor entidad = new FilmActor();
        entidad.setActorId(rs.getInt("actor_id"));
        entidad.setFilmId(rs.getInt("film_id"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(FilmActor entidad, int id) {
        // La clave es compuesta: no hay id generado.
    }

    @Override
    protected void validar(FilmActor entidad) throws DataException {
        super.validar(entidad);
        requeridoPositivo(entidad.getActorId(), "actorId");
        requeridoPositivo(entidad.getFilmId(), "filmId");
    }
}
