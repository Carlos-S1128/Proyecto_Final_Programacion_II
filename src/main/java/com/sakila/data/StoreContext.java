package com.sakila.data;

import com.sakila.models.Store;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>store</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Store} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class StoreContext extends DataContext<Store> {

    public StoreContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Store.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"store_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "manager_staff_id",
            "address_id",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Store entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("store_id", entidad.getStoreId());
        datos.put("manager_staff_id", entidad.getManagerStaffId());
        datos.put("address_id", entidad.getAddressId());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Store mapear(ResultSet rs) throws SQLException {
        Store entidad = new Store();
        entidad.setStoreId(rs.getInt("store_id"));
        entidad.setManagerStaffId(rs.getInt("manager_staff_id"));
        entidad.setAddressId(rs.getInt("address_id"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Store entidad, int id) {
        entidad.setStoreId(id);
    }

    @Override
    protected void validar(Store entidad) throws DataException {
        super.validar(entidad);
        requeridoPositivo(entidad.getManagerStaffId(), "managerStaffId");
        requeridoPositivo(entidad.getAddressId(), "addressId");
    }
}
