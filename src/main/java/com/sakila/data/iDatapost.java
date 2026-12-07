package com.sakila.data;

import java.util.List;

/**
 * Interface que define el estándar CRUD (Create, Read, Update, Delete) para
 * todos los objetos de la base de datos Sakila.
 *
 * <p>El nombre {@code iDatapost} lo solicita el requerimiento del proyecto.
 * Los nombres de los métodos se inspiran en los verbos HTTP:</p>
 * <ul>
 *   <li>{@code post}: crear (INSERT).</li>
 *   <li>{@code get}: consultar (SELECT).</li>
 *   <li>{@code put}: actualizar (UPDATE).</li>
 *   <li>{@code delete}: eliminar (DELETE).</li>
 * </ul>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @param <T> tipo de modelo que administra la implementación
 * @author Carlos Sanchez
 */
public interface iDatapost<T> {

    /**
     * Inserta un registro nuevo en la tabla correspondiente.
     *
     * @param entidad objeto con los datos a guardar
     * @return la misma entidad, con el identificador generado si aplica
     * @throws DataException si se viola una regla de la base de datos o falla la conexión
     */
    T post(T entidad) throws DataException;

    /**
     * Actualiza un registro existente identificado por su clave primaria.
     *
     * @param entidad objeto con los datos nuevos
     * @return la entidad actualizada
     * @throws DataException si el registro no existe o se viola una regla de la base de datos
     */
    T put(T entidad) throws DataException;

    /**
     * Devuelve todos los registros de la tabla.
     *
     * @return lista con todos los registros (puede estar vacía)
     * @throws DataException si falla la consulta
     */
    List<T> get() throws DataException;

    /**
     * Busca un registro por su clave primaria simple.
     *
     * @param id valor de la clave primaria
     * @return el registro encontrado o {@code null} si no existe
     * @throws DataException si la tabla usa clave compuesta o falla la consulta
     */
    T get(int id) throws DataException;

    /**
     * Elimina un registro por su clave primaria simple.
     *
     * @param id valor de la clave primaria
     * @return {@code true} si se eliminó, {@code false} si no existía
     * @throws DataException si el registro tiene datos relacionados o falla la conexión
     */
    boolean delete(int id) throws DataException;
}
