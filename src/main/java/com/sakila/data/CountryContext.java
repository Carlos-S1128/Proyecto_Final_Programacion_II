package com.sakila.data;

import com.sakila.models.Country;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>country</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Country} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CountryContext extends DataContext<Country> {

    public CountryContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Country.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"country_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "country",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Country entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("country_id", entidad.getCountryId());
        datos.put("country", entidad.getCountry());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Country mapear(ResultSet rs) throws SQLException {
        Country entidad = new Country();
        entidad.setCountryId(rs.getInt("country_id"));
        entidad.setCountry(rs.getString("country"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Country entidad, int id) {
        entidad.setCountryId(id);
    }

    @Override
    protected void validar(Country entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getCountry(), "country");
    }
}
