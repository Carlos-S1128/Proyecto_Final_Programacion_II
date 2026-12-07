package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.StoreContext;
import com.sakila.models.Store;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de tiendas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class StoreController extends ControladorBase<Store> {

    public StoreController(Connection conexion) {
        super(new StoreContext(conexion), "tiendas");
    }

    public int cantidad() throws DataException {
        return (int) contar();
    }

    public List<Store> todas() throws DataException {
        return listar();
    }
}
