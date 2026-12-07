package com.sakila.data;

import com.sakila.models.Language;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>language</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Language} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class LanguageContext extends DataContext<Language> {

    public LanguageContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Language.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"language_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "name",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Language entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("language_id", entidad.getLanguageId());
        datos.put("name", entidad.getName());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Language mapear(ResultSet rs) throws SQLException {
        Language entidad = new Language();
        entidad.setLanguageId(rs.getInt("language_id"));
        entidad.setName(rs.getString("name"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Language entidad, int id) {
        entidad.setLanguageId(id);
    }

    @Override
    protected void validar(Language entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getName(), "name");
    }
}
