package com.sakila.controlers;

import com.sakila.data.CustomerContext;
import com.sakila.data.DataException;
import com.sakila.models.Customer;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de clientes.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CustomerController extends ControladorBase<Customer> {

    public CustomerController(Connection conexion) {
        super(new CustomerContext(conexion), "clientes",
                "first_name", "last_name", "email", "documento");
    }

    public List<Customer> porTienda(int storeId) throws DataException {
        return contexto.get("store_id", storeId);
    }

    public List<Customer> porDocumento(String documento) throws DataException {
        return contexto.get("documento", documento);
    }

    public Customer porCorreo(String correo) throws DataException {
        List<Customer> encontrados = contexto.get("email", correo);
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }
}
