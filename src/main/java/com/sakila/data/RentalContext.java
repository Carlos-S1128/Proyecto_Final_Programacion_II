package com.sakila.data;

import com.sakila.models.Rental;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>rental</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Rental} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class RentalContext extends DataContext<Rental> {

    public RentalContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Rental.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"rental_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "rental_date",
            "inventory_id",
            "customer_id",
            "return_date",
            "staff_id",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Rental entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getRentalDate() == null) {
            entidad.setRentalDate(LocalDateTime.now());
        }
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("rental_id", entidad.getRentalId());
        datos.put("rental_date", entidad.getRentalDate());
        datos.put("inventory_id", entidad.getInventoryId());
        datos.put("customer_id", entidad.getCustomerId());
        datos.put("return_date", entidad.getReturnDate());
        datos.put("staff_id", entidad.getStaffId());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Rental mapear(ResultSet rs) throws SQLException {
        Rental entidad = new Rental();
        entidad.setRentalId(rs.getInt("rental_id"));
        entidad.setRentalDate(rs.getObject("rental_date", LocalDateTime.class));
        entidad.setInventoryId(rs.getInt("inventory_id"));
        entidad.setCustomerId(rs.getInt("customer_id"));
        entidad.setReturnDate(rs.getObject("return_date", LocalDateTime.class));
        entidad.setStaffId(rs.getInt("staff_id"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Rental entidad, int id) {
        entidad.setRentalId(id);
    }

    @Override
    protected void validar(Rental entidad) throws DataException {
        super.validar(entidad);
        requeridoPositivo(entidad.getInventoryId(), "inventoryId");
        requeridoPositivo(entidad.getCustomerId(), "customerId");
        requeridoPositivo(entidad.getStaffId(), "staffId");
        if (entidad.getRentalDate() == null) {
            throw new DataException("La fecha de renta es obligatoria.");
        }
        if (entidad.getReturnDate() != null && entidad.getReturnDate().isBefore(entidad.getRentalDate())) {
            throw new DataException("La fecha de devolución no puede ser anterior a la renta.");
        }
    }
}
