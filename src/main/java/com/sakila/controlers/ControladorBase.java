package com.sakila.controlers;

import com.sakila.data.DataContext;
import com.sakila.data.DataException;
import com.sakila.models.ModeloBase;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador padre del patrón MVC para todos los objetos del modelo.
 *
 * <p>Mantiene una lista en memoria ({@link ArrayList}) con los registros de la
 * tabla y ofrece las operaciones de gestión: listar, buscar, crear, actualizar
 * y eliminar. La lista se recarga desde la base de datos después de cada
 * cambio para que la vista siempre muestre datos actualizados.</p>
 *
 * <p>Además construye un {@link HashMap} que permite buscar un registro por
 * su identificador sin recorrer la lista, cumpliendo con el uso de colecciones
 * genéricas que pide el proyecto.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @param <T> modelo que administra el controlador
 * @author Carlos Sanchez
 */
public abstract class ControladorBase<T extends ModeloBase> {

    protected final DataContext<T> contexto;

    private final String nombreEntidad;

    private final String[] columnasBusqueda;

    private final List<T> lista = new ArrayList<>();

    protected ControladorBase(DataContext<T> contexto, String nombreEntidad,
            String... columnasBusqueda) {
        this.contexto = contexto;
        this.nombreEntidad = nombreEntidad;
        this.columnasBusqueda = columnasBusqueda;
    }

    public List<T> listar() throws DataException {
        lista.clear();
        lista.addAll(contexto.get());
        return lista;
    }

    public List<T> getLista() {
        return lista;
    }

    public T buscar(int id) throws DataException {
        return contexto.get(id);
    }

    public List<T> buscarTexto(String texto) throws DataException {
        if (texto == null || texto.trim().isEmpty()) {
            return listar();
        }
        return contexto.buscar(texto, columnasBusqueda);
    }

    public T crear(T entidad) throws DataException {
        entidad.setLastUpdate(LocalDateTime.now());
        T creada = contexto.post(entidad);
        refrescar();
        return creada;
    }

    public T actualizar(T entidad) throws DataException {
        entidad.setLastUpdate(LocalDateTime.now());
        T actualizada = contexto.put(entidad);
        refrescar();
        return actualizada;
    }

    public boolean eliminar(int id) throws DataException {
        boolean eliminado = contexto.delete(id);
        if (eliminado) {
            refrescar();
        }
        return eliminado;
    }

    public long contar() throws DataException {
        return contexto.contar();
    }

    public Map<Integer, T> mapaPorId() throws DataException {
        listar();
        Map<Integer, T> mapa = new HashMap<>();
        for (T registro : lista) {
            mapa.put(registro.getId(), registro);
        }
        return mapa;
    }

    private void refrescar() {
        try {
            listar();
        } catch (DataException e) {
            System.err.println("Advertencia: no se pudo refrescar " + nombreEntidad
                    + ": " + e.getMessage());
        }
    }

    public String getNombreEntidad() {
        return nombreEntidad;
    }

    public String[] getColumnasBusqueda() {
        return columnasBusqueda;
    }
}
