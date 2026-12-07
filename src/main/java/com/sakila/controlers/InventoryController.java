package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.InventoryContext;
import com.sakila.models.Inventory;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión del inventario físico de películas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class InventoryController extends ControladorBase<Inventory> {

    public InventoryController(Connection conexion) {
        super(new InventoryContext(conexion), "inventario");
    }

    public List<Inventory> porPelicula(int filmId) throws DataException {
        return contexto.get("film_id", filmId);
    }

    public List<Inventory> porTienda(int storeId) throws DataException {
        return contexto.get("store_id", storeId);
    }

    public List<Inventory> porPeliculaYTienda(int filmId, int storeId) throws DataException {
        List<Inventory> copias = porPelicula(filmId);
        copias.removeIf(copia -> copia.getStoreId() != storeId);
        return copias;
    }
}
