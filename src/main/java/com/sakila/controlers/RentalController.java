package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.FilmContext;
import com.sakila.data.InventoryContext;
import com.sakila.data.RentalContext;
import com.sakila.models.Customer;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Rental;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC para la gestión de rentas de películas.
 *
 * <p>Contiene la lógica del negocio de renta:</p>
 * <ul>
 *   <li>No permite rentar una copia que ya está prestada.</li>
 *   <li>Calcula el monto de la renta con la tarifa de la película.</li>
 *   <li>Registra la devolución y permite cobrarla en la misma transacción.</li>
 *   <li>Identifica las rentas vencidas para el reporte de aging.</li>
 * </ul>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class RentalController extends ControladorBase<Rental> {

    private final InventoryController inventario;

    private final CustomerController clientes;

    private final FilmContext peliculas;

    private final PaymentController pagos;

    public RentalController(Connection conexion) {
        super(new RentalContext(conexion), "rentas");
        this.inventario = new InventoryController(conexion);
        this.clientes = new CustomerController(conexion);
        this.peliculas = new FilmContext(conexion);
        this.pagos = new PaymentController(conexion);
    }

    public Rental rentar(int customerId, int inventoryId, int staffId) throws DataException {
        Inventory copia = inventario.buscar(inventoryId);
        if (copia == null) {
            throw new DataException("No existe la copia de inventario con id " + inventoryId + ".");
        }
        Customer cliente = clientes.buscar(customerId);
        if (cliente == null) {
            throw new DataException("No existe el cliente con id " + customerId + ".");
        }
        if (!cliente.isActive()) {
            throw new DataException("El cliente " + cliente.getEtiqueta() + " está inactivo.");
        }
        if (!estaDisponible(inventoryId)) {
            throw new DataException("La copia " + inventoryId
                    + " ya está rentada y no ha sido devuelta.");
        }
        Rental renta = new Rental();
        renta.setRentalDate(LocalDateTime.now());
        renta.setInventoryId(inventoryId);
        renta.setCustomerId(customerId);
        renta.setStaffId(staffId);
        return crear(renta);
    }

    public Rental rentarYCobrar(int customerId, int inventoryId, int staffId)
            throws DataException {
        Connection conexion = contexto.getConexion();
        boolean autocommit = true;
        try {
            autocommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            Rental renta = rentar(customerId, inventoryId, staffId);
            pagos.registrar(customerId, staffId, renta.getRentalId(), cargo(renta));
            conexion.commit();
            listar();
            pagos.listar();
            return renta;
        } catch (DataException e) {
            deshacer(conexion);
            throw e;
        } catch (SQLException e) {
            deshacer(conexion);
            throw new DataException("No se pudo completar la renta y el cobro: "
                    + e.getMessage(), e);
        } finally {
            restaurarAutocommit(conexion, autocommit);
        }
    }

    public BigDecimal devolver(int rentalId) throws DataException {
        Rental renta = contexto.get(rentalId);
        if (renta == null) {
            throw new DataException("No existe la renta con id " + rentalId + ".");
        }
        if (renta.getReturnDate() != null) {
            throw new DataException("La renta " + rentalId + " ya fue devuelta el "
                    + renta.getReturnDate() + ".");
        }
        renta.setReturnDate(LocalDateTime.now());
        renta.setLastUpdate(LocalDateTime.now());
        contexto.put(renta);
        listar();
        return cargo(renta);
    }

    public BigDecimal devolverYCobrar(int rentalId, int staffId) throws DataException {
        Connection conexion = contexto.getConexion();
        boolean autocommit = true;
        try {
            autocommit = conexion.getAutoCommit();
            conexion.setAutoCommit(false);
            BigDecimal monto = devolver(rentalId);
            Rental renta = contexto.get(rentalId);
            pagos.registrar(renta.getCustomerId(), staffId, rentalId, monto);
            conexion.commit();
            listar();
            pagos.listar();
            return monto;
        } catch (DataException e) {
            deshacer(conexion);
            throw e;
        } catch (SQLException e) {
            deshacer(conexion);
            throw new DataException("No se pudo completar la devolución y el cobro: "
                    + e.getMessage(), e);
        } finally {
            restaurarAutocommit(conexion, autocommit);
        }
    }

    public BigDecimal cargo(Rental renta) throws DataException {
        Inventory copia = inventario.buscar(renta.getInventoryId());
        if (copia == null) {
            return BigDecimal.ZERO;
        }
        Film pelicula = peliculas.get(copia.getFilmId());
        return pelicula == null || pelicula.getRentalRate() == null
                ? BigDecimal.ZERO : pelicula.getRentalRate();
    }

    public boolean estaDisponible(int inventoryId) throws DataException {
        for (Rental renta : contexto.get("inventory_id", inventoryId)) {
            if (renta.getReturnDate() == null) {
                return false;
            }
        }
        return true;
    }

    public List<Rental> activas() throws DataException {
        List<Rental> resultado = new ArrayList<>();
        for (Rental renta : listar()) {
            if (renta.getReturnDate() == null) {
                resultado.add(renta);
            }
        }
        return resultado;
    }

    public List<Rental> vencidas() throws DataException {
        List<Rental> resultado = new ArrayList<>();
        for (Rental renta : activas()) {
            if (diasAtraso(renta) > 0) {
                resultado.add(renta);
            }
        }
        return resultado;
    }

    public long diasTranscurridos(Rental renta) {
        if (renta.getRentalDate() == null) {
            return 0;
        }
        LocalDateTime fin = renta.getReturnDate() == null
                ? LocalDateTime.now() : renta.getReturnDate();
        return ChronoUnit.DAYS.between(renta.getRentalDate(), fin);
    }

    public long diasAtraso(Rental renta) throws DataException {
        if (renta.getReturnDate() != null) {
            return 0;
        }
        Inventory copia = inventario.buscar(renta.getInventoryId());
        if (copia == null) {
            return 0;
        }
        Film pelicula = peliculas.get(copia.getFilmId());
        if (pelicula == null) {
            return 0;
        }
        long transcurridos = diasTranscurridos(renta);
        return Math.max(0, transcurridos - pelicula.getRentalDuration());
    }

    public List<Rental> porCliente(int customerId) throws DataException {
        return contexto.get("customer_id", customerId);
    }

    public PaymentController getPagos() {
        return pagos;
    }

    private void deshacer(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException e) {
            System.err.println("No se pudo deshacer la transacción: " + e.getMessage());
        }
    }

    private void restaurarAutocommit(Connection conexion, boolean autocommit) {
        try {
            conexion.setAutoCommit(autocommit);
        } catch (SQLException e) {
            System.err.println("No se pudo restaurar el autocommit: " + e.getMessage());
        }
    }
}
