package com.sakila.vista;

import com.sakila.controlers.AddressController;
import com.sakila.controlers.StaffController;
import com.sakila.controlers.StoreController;
import com.sakila.util.Consola;

/**
 * Menú de gestión de tiendas y empleados.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuTiendas {

    private final StoreController tiendas;

    private final StaffController empleados;

    private final AddressController direcciones;

    public MenuTiendas(StoreController tiendas, StaffController empleados,
            AddressController direcciones) {
        this.tiendas = tiendas;
        this.empleados = empleados;
        this.direcciones = direcciones;
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Tiendas y empleados");
            Consola.info("1. Tiendas");
            Consola.info("2. Empleados");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            switch (opcion) {
                case 1:
                    new MenuCrud<>(tiendas, Formularios.tienda(empleados, direcciones)).mostrar();
                    break;
                case 2:
                    new MenuCrud<>(empleados, Formularios.empleado(tiendas, direcciones)).mostrar();
                    break;
                case 0:
                    salir = true;
                    break;
                default:
                    Consola.error("Opción no válida.");
                    Consola.pausar();
                    break;
            }
        }
    }
}
