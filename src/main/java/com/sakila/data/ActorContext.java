package com.sakila.data;

import com.sakila.models.Actor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>actor</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Actor} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class ActorContext extends DataContext<Actor> {

    public ActorContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Actor.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"actor_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "first_name",
            "last_name",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Actor entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("actor_id", entidad.getActorId());
        datos.put("first_name", entidad.getFirstName());
        datos.put("last_name", entidad.getLastName());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Actor mapear(ResultSet rs) throws SQLException {
        Actor entidad = new Actor();
        entidad.setActorId(rs.getInt("actor_id"));
        entidad.setFirstName(rs.getString("first_name"));
        entidad.setLastName(rs.getString("last_name"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Actor entidad, int id) {
        entidad.setActorId(id);
    }

    @Override
    protected void validar(Actor entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getFirstName(), "firstName");
        requeridoTexto(entidad.getLastName(), "lastName");
    }
}
