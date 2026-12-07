package com.sakila.models;

import java.time.LocalDateTime;

/**
 * Clase padre de todos los modelos (tablas) del sistema Sakila.
 *
 * <p>Cada modelo representa una fila de una tabla de la base de datos y se
 * encarga de transportar los datos entre la capa de datos ({@code data}), los
 * controladores ({@code controlers}) y la vista de consola. Esta clase define
 * el contrato mínimo que necesitan las listas genéricas y los reportes:
 * un identificador, una etiqueta legible, los encabezados de la tabla y los
 * valores de la fila.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public abstract class ModeloBase {

    public ModeloBase() {
    }

    public abstract int getId();

    public abstract String getEtiqueta();

    public abstract LocalDateTime getLastUpdate();

    public abstract void setLastUpdate(LocalDateTime lastUpdate);

    public abstract String[] getEncabezados();

    public abstract String[] toFila();

    @Override
    public String toString() {
        return getEtiqueta();
    }
}
