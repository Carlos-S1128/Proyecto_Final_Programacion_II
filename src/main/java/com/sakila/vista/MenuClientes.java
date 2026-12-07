package com.sakila.vista;

import com.sakila.controlers.AddressController;
import com.sakila.controlers.CustomerController;
import com.sakila.controlers.StoreController;

/**
 * Menú de gestión de clientes.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuClientes {

    private final CustomerController clientes;

    private final StoreController tiendas;

    private final AddressController direcciones;

    public MenuClientes(CustomerController clientes, StoreController tiendas,
            AddressController direcciones) {
        this.clientes = clientes;
        this.tiendas = tiendas;
        this.direcciones = direcciones;
    }

    public void mostrar() {
        new MenuCrud<>(clientes, Formularios.cliente(tiendas, direcciones)).mostrar();
    }
}
