package com.sakila.data;

import com.sakila.models.City;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>city</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link City} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CityContext extends DataContext<City> {

    public CityContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return City.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"city_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "city",
            "country_id",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(City entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("city_id", entidad.getCityId());
        datos.put("city", entidad.getCity());
        datos.put("country_id", entidad.getCountryId());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected City mapear(ResultSet rs) throws SQLException {
        City entidad = new City();
        entidad.setCityId(rs.getInt("city_id"));
        entidad.setCity(rs.getString("city"));
        entidad.setCountryId(rs.getInt("country_id"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(City entidad, int id) {
        entidad.setCityId(id);
    }

    @Override
    protected void validar(City entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getCity(), "city");
        requeridoPositivo(entidad.getCountryId(), "countryId");
    }
}
