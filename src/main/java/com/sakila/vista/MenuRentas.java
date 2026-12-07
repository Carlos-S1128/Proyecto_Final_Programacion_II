package com.sakila.vista;

import com.sakila.controlers.CustomerController;
import com.sakila.controlers.FilmController;
import com.sakila.controlers.InventoryController;
import com.sakila.controlers.RentalController;
import com.sakila.data.DataException;
import com.sakila.models.Customer;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Rental;
import com.sakila.reports.Tabla;
import com.sakila.util.Consola;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Menú de gestión de rentas y devoluciones de películas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuRentas {

    private final RentalController rentas;

    private final CustomerController clientes;

    private final InventoryController inventario;

    private final FilmController peliculas;

    public MenuRentas(RentalController rentas, CustomerController clientes,
            InventoryController inventario, FilmController peliculas) {
        this.rentas = rentas;
        this.clientes = clientes;
        this.inventario = inventario;
        this.peliculas = peliculas;
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Rentas de películas");
            Consola.info("1. Rentar y cobrar (transacción)");
            Consola.info("2. Rentar sin cobrar");
            Consola.info("3. Devolver y cobrar (transacción)");
            Consola.info("4. Devolver sin cobrar");
            Consola.info("5. Listar todas las rentas");
            Consola.info("6. Listar rentas activas");
            Consola.info("7. Listar rentas vencidas");
            Consola.info("8. Historial por cliente");
            Consola.info("9. Eliminar renta");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        rentar(true);
                        break;
                    case 2:
                        rentar(false);
                        break;
                    case 3:
                        devolver(true);
                        break;
                    case 4:
                        devolver(false);
                        break;
                    case 5:
                        listarTodas();
                        break;
                    case 6:
                        listarActivas();
                        break;
                    case 7:
                        listarVencidas();
                        break;
                    case 8:
                        historial();
                        break;
                    case 9:
                        eliminar();
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        Consola.error("Opción no válida.");
                        break;
                }
            } catch (DataException e) {
                Consola.error(e.getMessage());
            }
            if (!salir) {
                Consola.pausar();
            }
        }
    }

    private void rentar(boolean cobrar) throws DataException {
        Consola.imprimirLista("Clientes", clientes.listar(), Customer.ENCABEZADOS);
        int customerId = Consola.leerEntero("Id del cliente: ");
        mostrarCopiasDisponibles();
        int inventoryId = Consola.leerEntero("Id de la copia a rentar: ");
        int staffId = Consola.leerEnteroDefecto("Id del empleado", 1);
        Rental renta;
        if (cobrar) {
            renta = rentas.rentarYCobrar(customerId, inventoryId, staffId);
            Consola.exito("Renta " + renta.getRentalId() + " registrada y cobrada por "
                    + rentas.cargo(renta) + ".");
        } else {
            renta = rentas.rentar(customerId, inventoryId, staffId);
            Consola.exito("Renta " + renta.getRentalId() + " registrada. Cobro pendiente: "
                    + rentas.cargo(renta) + ".");
        }
    }

    private void devolver(boolean cobrar) throws DataException {
        Consola.imprimirLista("Rentas activas", rentas.activas(), Rental.ENCABEZADOS);
        int rentalId = Consola.leerEntero("Id de la renta a devolver: ");
        BigDecimal monto;
        if (cobrar) {
            int staffId = Consola.leerEnteroDefecto("Id del empleado que cobra", 1);
            monto = rentas.devolverYCobrar(rentalId, staffId);
            Consola.exito("Devolución registrada y cobrada por " + monto + ".");
        } else {
            monto = rentas.devolver(rentalId);
            Consola.exito("Devolución registrada. Pendiente de cobro: " + monto + ".");
        }
    }

    private void listarTodas() throws DataException {
        Consola.imprimirLista("Rentas", rentas.listar(), Rental.ENCABEZADOS);
    }

    private void listarActivas() throws DataException {
        Consola.imprimirLista("Rentas activas", rentas.activas(), Rental.ENCABEZADOS);
    }

    private void listarVencidas() throws DataException {
        List<Rental> vencidas = rentas.vencidas();
        Tabla tabla = new Tabla("Rentas vencidas", "Renta", "Cliente", "Inventario",
                "Fecha renta", "Días de atraso");
        for (Rental renta : vencidas) {
            tabla.agregar(String.valueOf(renta.getRentalId()),
                    String.valueOf(renta.getCustomerId()),
                    String.valueOf(renta.getInventoryId()),
                    com.sakila.util.Validador.formatear(renta.getRentalDate()),
                    String.valueOf(rentas.diasAtraso(renta)));
        }
        tabla.imprimir();
    }

    private void historial() throws DataException {
        int customerId = Consola.leerEntero("Id del cliente: ");
        Consola.imprimirLista("Rentas del cliente " + customerId,
                rentas.porCliente(customerId), Rental.ENCABEZADOS);
    }

    private void eliminar() throws DataException {
        int rentalId = Consola.leerEntero("Id de la renta: ");
        if (!Consola.confirmar("¿Eliminar la renta " + rentalId + "?")) {
            return;
        }
        if (rentas.eliminar(rentalId)) {
            Consola.exito("Renta eliminada.");
        } else {
            Consola.error("No existe la renta con id " + rentalId + ".");
        }
    }

    private void mostrarCopiasDisponibles() throws DataException {
        Set<Integer> ocupadas = new HashSet<>();
        for (Rental renta : rentas.activas()) {
            ocupadas.add(renta.getInventoryId());
        }
        Consola.info("Copias disponibles:");
        for (Inventory copia : inventario.listar()) {
            if (ocupadas.contains(copia.getInventoryId())) {
                continue;
            }
            Film film = peliculas.buscar(copia.getFilmId());
            Consola.info("  " + copia.getInventoryId() + " - "
                    + (film == null ? "Película " + copia.getFilmId() : film.getTitle())
                    + " - Tienda " + copia.getStoreId());
        }
    }
}
