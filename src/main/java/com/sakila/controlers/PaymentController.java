package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.PaymentContext;
import com.sakila.models.Payment;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador MVC para la gestión de pagos y cobranzas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class PaymentController extends ControladorBase<Payment> {

    public PaymentController(Connection conexion) {
        super(new PaymentContext(conexion), "pagos");
    }

    public Payment registrar(int customerId, int staffId, Integer rentalId, BigDecimal amount)
            throws DataException {
        Payment pago = new Payment();
        pago.setCustomerId(customerId);
        pago.setStaffId(staffId);
        pago.setRentalId(rentalId);
        pago.setAmount(amount);
        pago.setPaymentDate(LocalDateTime.now());
        return crear(pago);
    }

    public List<Payment> porCliente(int customerId) throws DataException {
        return contexto.get("customer_id", customerId);
    }

    public List<Payment> porRenta(int rentalId) throws DataException {
        return contexto.get("rental_id", rentalId);
    }

    public BigDecimal totalDeRenta(int rentalId) throws DataException {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment pago : porRenta(rentalId)) {
            total = total.add(pago.getAmount());
        }
        return total;
    }

    public BigDecimal totalDeCliente(int customerId) throws DataException {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment pago : porCliente(customerId)) {
            total = total.add(pago.getAmount());
        }
        return total;
    }
}
