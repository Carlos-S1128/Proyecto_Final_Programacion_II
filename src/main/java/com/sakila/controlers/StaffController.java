package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.StaffContext;
import com.sakila.models.Staff;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de empleados.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class StaffController extends ControladorBase<Staff> {

    public StaffController(Connection conexion) {
        super(new StaffContext(conexion), "empleados", "first_name", "last_name", "email", "username");
    }

    public List<Staff> porTienda(int storeId) throws DataException {
        return contexto.get("store_id", storeId);
    }

    public List<Staff> buscarPorTexto(String texto) throws DataException {
        return buscarTexto(texto);
    }
}
