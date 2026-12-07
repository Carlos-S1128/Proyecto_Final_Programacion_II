package com.sakila.controlers;

import com.sakila.data.AddressContext;
import com.sakila.data.DataException;
import com.sakila.models.Address;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de direcciones.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class AddressController extends ControladorBase<Address> {

    public AddressController(Connection conexion) {
        super(new AddressContext(conexion), "direcciones", "address", "district", "phone", "postal_code");
    }

    public List<Address> porCiudad(int cityId) throws DataException {
        return contexto.get("city_id", cityId);
    }

    public List<Address> buscarPorTexto(String texto) throws DataException {
        return buscarTexto(texto);
    }
}
