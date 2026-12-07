package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa una tienda de la tabla <b>store</b>. Cada tienda tiene un gerente (empleado) y una dirección, y es la dueña del inventario físico de películas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Store extends ModeloBase {

    public static final String TABLA = "store";

    public static final String[] ENCABEZADOS = {"ID", "Gerente (ID)", "Dirección (ID)", "Actualizado"};

    private int storeId;

    private int managerStaffId;

    private int addressId;

    private LocalDateTime lastUpdate;

    public Store() {
    }

    public int getStoreId() {
        return storeId;
    }

    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }

    public int getManagerStaffId() {
        return managerStaffId;
    }

    public void setManagerStaffId(int managerStaffId) {
        this.managerStaffId = managerStaffId;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return storeId;
    }

    @Override
    public String getEtiqueta() {
        return "Tienda " + getStoreId();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getStoreId()),
            String.valueOf(getManagerStaffId()),
            String.valueOf(getAddressId()),
            Validador.formatear(getLastUpdate())
        };
    }
}
