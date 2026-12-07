package com.sakila.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa un pago o cobro de la tabla <b>payment</b>. Puede estar asociado a una renta y es la base de los reportes de cobranzas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Payment extends ModeloBase {

    public static final String TABLA = "payment";

    public static final String[] ENCABEZADOS = {"ID", "Cliente", "Empleado", "Renta", "Monto", "Fecha pago"};

    private int paymentId;

    private int customerId;

    private int staffId;

    private Integer rentalId;

    private BigDecimal amount;

    private LocalDateTime paymentDate;

    private LocalDateTime lastUpdate;

    public Payment() {
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public Integer getRentalId() {
        return rentalId;
    }

    public void setRentalId(Integer rentalId) {
        this.rentalId = rentalId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return paymentId;
    }

    @Override
    public String getEtiqueta() {
        return "Pago " + getPaymentId() + " - " + getAmount();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getPaymentId()),
            String.valueOf(getCustomerId()),
            String.valueOf(getStaffId()),
            String.valueOf(getRentalId()),
            getAmount() == null ? "" : getAmount().toPlainString(),
            Validador.formatear(getPaymentDate())
        };
    }
}
