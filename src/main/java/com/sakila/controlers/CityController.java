package com.sakila.controlers;

import com.sakila.data.CityContext;
import com.sakila.data.DataException;
import com.sakila.models.City;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de ciudades.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CityController extends ControladorBase<City> {

    public CityController(Connection conexion) {
        super(new CityContext(conexion), "ciudades", "city");
    }

    public List<City> porPais(int countryId) throws DataException {
        return contexto.get("country_id", countryId);
    }

    public List<City> buscarPorNombre(String texto) throws DataException {
        return contexto.buscar(texto, "city");
    }
}
