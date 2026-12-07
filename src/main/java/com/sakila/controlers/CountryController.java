package com.sakila.controlers;

import com.sakila.data.CountryContext;
import com.sakila.data.DataException;
import com.sakila.models.Country;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de países.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CountryController extends ControladorBase<Country> {

    public CountryController(Connection conexion) {
        super(new CountryContext(conexion), "países", "country");
    }

    public List<Country> buscarPorNombre(String texto) throws DataException {
        return contexto.buscar(texto, "country");
    }
}
