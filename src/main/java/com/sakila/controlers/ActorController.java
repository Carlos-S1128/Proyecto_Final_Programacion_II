package com.sakila.controlers;

import com.sakila.data.ActorContext;
import com.sakila.data.DataException;
import com.sakila.models.Actor;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de actores.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class ActorController extends ControladorBase<Actor> {

    public ActorController(Connection conexion) {
        super(new ActorContext(conexion), "actores", "first_name", "last_name");
    }

    public List<Actor> buscarPorNombre(String texto) throws DataException {
        return buscarTexto(texto);
    }
}
