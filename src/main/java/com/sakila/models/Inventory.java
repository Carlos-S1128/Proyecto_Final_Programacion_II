package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa una copia física de una película en una tienda (tabla <b>inventory</b>). Es la unidad que se renta y se devuelve.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Inventory extends ModeloBase {

    public static final String TABLA = "inventory";

    public static final String[] ENCABEZADOS = {"ID", "Película (ID)", "Tienda (ID)", "Actualizado"};

    private int inventoryId;

    private int filmId;

    private int storeId;

    private LocalDateTime lastUpdate;

    public Inventory() {
    }

    public int getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(int inventoryId) {
        this.inventoryId = inventoryId;
    }

    public int getFilmId() {
        return filmId;
    }

    public void setFilmId(int filmId) {
        this.filmId = filmId;
    }

    public int getStoreId() {
        return storeId;
    }

    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return inventoryId;
    }

    @Override
    public String getEtiqueta() {
        return "Inventario " + getInventoryId() + " (película " + getFilmId() + ")";
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getInventoryId()),
            String.valueOf(getFilmId()),
            String.valueOf(getStoreId()),
            Validador.formatear(getLastUpdate())
        };
    }
}
