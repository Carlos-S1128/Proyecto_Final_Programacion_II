package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa una categoría de película de la tabla <b>category</b> (acción, comedia, drama, etc.).
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Category extends ModeloBase {

    public static final String TABLA = "category";

    public static final String[] ENCABEZADOS = {"ID", "Categoría", "Actualizado"};

    private int categoryId;

    private String name;

    private LocalDateTime lastUpdate;

    public Category() {
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return categoryId;
    }

    @Override
    public String getEtiqueta() {
        return getName();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getCategoryId()),
            getName() == null ? "" : getName(),
            Validador.formatear(getLastUpdate())
        };
    }
}
