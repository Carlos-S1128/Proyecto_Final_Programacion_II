package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa la renta de una copia del inventario a un cliente (tabla <b>rental</b>). Si la fecha de devolución es nula, la película está fuera de la tienda y cuenta para el aging de cuentas por cobrar.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Rental extends ModeloBase {

    public static final String TABLA = "rental";

    public static final String[] ENCABEZADOS = {"ID", "Fecha renta", "Inventario", "Cliente", "Devolución", "Empleado"};

    private int rentalId;

    private LocalDateTime rentalDate;

    private int inventoryId;

    private int customerId;

    private LocalDateTime returnDate;

    private int staffId;

    private LocalDateTime lastUpdate;

    public Rental() {
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    public int getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(int inventoryId) {
        this.inventoryId = inventoryId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return rentalId;
    }

    @Override
    public String getEtiqueta() {
        return "Renta " + getRentalId() + " (cliente " + getCustomerId() + ")";
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getRentalId()),
            Validador.formatear(getRentalDate()),
            String.valueOf(getInventoryId()),
            String.valueOf(getCustomerId()),
            Validador.formatear(getReturnDate()),
            String.valueOf(getStaffId())
        };
    }
}
