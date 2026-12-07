package com.sakila.data;

import com.sakila.models.Inventory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>inventory</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Inventory} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class InventoryContext extends DataContext<Inventory> {

    public InventoryContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Inventory.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"inventory_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "film_id",
            "store_id",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Inventory entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("inventory_id", entidad.getInventoryId());
        datos.put("film_id", entidad.getFilmId());
        datos.put("store_id", entidad.getStoreId());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Inventory mapear(ResultSet rs) throws SQLException {
        Inventory entidad = new Inventory();
        entidad.setInventoryId(rs.getInt("inventory_id"));
        entidad.setFilmId(rs.getInt("film_id"));
        entidad.setStoreId(rs.getInt("store_id"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Inventory entidad, int id) {
        entidad.setInventoryId(id);
    }

    @Override
    protected void validar(Inventory entidad) throws DataException {
        super.validar(entidad);
        requeridoPositivo(entidad.getFilmId(), "filmId");
        requeridoPositivo(entidad.getStoreId(), "storeId");
    }
}
