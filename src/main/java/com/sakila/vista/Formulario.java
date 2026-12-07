package com.sakila.vista;

import com.sakila.models.ModeloBase;

/**
 * Contrato que debe cumplir el formulario de consola de cada entidad.
 *
 * <p>Separa la captura de datos (vista) de la lógica de persistencia
 * (controlador), manteniendo el patrón MVC. Un mismo {@link MenuCrud} puede
 * usarse con formularios de distintas entidades.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @param <T> modelo que captura el formulario
 * @author Carlos Sanchez
 */
public interface Formulario<T extends ModeloBase> {

    /**
     * Devuelve el nombre de la entidad para los títulos.
     *
     * @return nombre de la entidad
     */
    String titulo();

    /**
     * Devuelve los encabezados de la tabla de listado.
     *
     * @return encabezados de las columnas
     */
    String[] encabezados();

    /**
     * Pide los datos de una entidad nueva.
     *
     * @return entidad con los datos capturados
     */
    T nuevo();

    /**
     * Pide los datos de una entidad existente, mostrando los valores actuales
     * como valores por defecto.
     *
     * @param actual entidad que se va a modificar
     * @return la misma entidad con los cambios
     */
    T editar(T actual);
}
