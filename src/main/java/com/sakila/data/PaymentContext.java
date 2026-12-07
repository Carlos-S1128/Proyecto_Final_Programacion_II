package com.sakila.data;

import com.sakila.models.Payment;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>payment</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Payment} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class PaymentContext extends DataContext<Payment> {

    public PaymentContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Payment.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"payment_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "customer_id",
            "staff_id",
            "rental_id",
            "amount",
            "payment_date",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Payment entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getPaymentDate() == null) {
            entidad.setPaymentDate(LocalDateTime.now());
        }
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("payment_id", entidad.getPaymentId());
        datos.put("customer_id", entidad.getCustomerId());
        datos.put("staff_id", entidad.getStaffId());
        datos.put("rental_id", entidad.getRentalId());
        datos.put("amount", entidad.getAmount());
        datos.put("payment_date", entidad.getPaymentDate());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Payment mapear(ResultSet rs) throws SQLException {
        Payment entidad = new Payment();
        entidad.setPaymentId(rs.getInt("payment_id"));
        entidad.setCustomerId(rs.getInt("customer_id"));
        entidad.setStaffId(rs.getInt("staff_id"));
        entidad.setRentalId(rs.getObject("rental_id", Integer.class));
        entidad.setAmount(rs.getBigDecimal("amount"));
        entidad.setPaymentDate(rs.getObject("payment_date", LocalDateTime.class));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Payment entidad, int id) {
        entidad.setPaymentId(id);
    }

    @Override
    protected void validar(Payment entidad) throws DataException {
        super.validar(entidad);
        requeridoPositivo(entidad.getCustomerId(), "customerId");
        requeridoPositivo(entidad.getStaffId(), "staffId");
        if (entidad.getRentalId() != null && entidad.getRentalId() <= 0) {
            throw new DataException("La renta asociada no es válida.");
        }
        if (entidad.getAmount() == null || entidad.getAmount().signum() <= 0) {
            throw new DataException("El monto del pago debe ser mayor que cero.");
        }
    }
}
