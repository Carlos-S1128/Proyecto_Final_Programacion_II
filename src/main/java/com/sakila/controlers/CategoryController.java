package com.sakila.controlers;

import com.sakila.data.CategoryContext;
import com.sakila.data.DataException;
import com.sakila.models.Category;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de categorías de películas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CategoryController extends ControladorBase<Category> {

    public CategoryController(Connection conexion) {
        super(new CategoryContext(conexion), "categorías", "name");
    }

    public List<Category> buscarPorNombre(String texto) throws DataException {
        return contexto.buscar(texto, "name");
    }
}
