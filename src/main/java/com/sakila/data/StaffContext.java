package com.sakila.data;

import com.sakila.models.Staff;
import com.sakila.util.Validador;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>staff</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Staff} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class StaffContext extends DataContext<Staff> {

    public StaffContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Staff.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"staff_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "first_name",
            "last_name",
            "address_id",
            "email",
            "store_id",
            "active",
            "username",
            "password",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Staff entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("staff_id", entidad.getStaffId());
        datos.put("first_name", entidad.getFirstName());
        datos.put("last_name", entidad.getLastName());
        datos.put("address_id", entidad.getAddressId());
        datos.put("email", entidad.getEmail());
        datos.put("store_id", entidad.getStoreId());
        datos.put("active", entidad.isActive());
        datos.put("username", entidad.getUsername());
        datos.put("password", entidad.getPassword());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Staff mapear(ResultSet rs) throws SQLException {
        Staff entidad = new Staff();
        entidad.setStaffId(rs.getInt("staff_id"));
        entidad.setFirstName(rs.getString("first_name"));
        entidad.setLastName(rs.getString("last_name"));
        entidad.setAddressId(rs.getInt("address_id"));
        entidad.setEmail(rs.getString("email"));
        entidad.setStoreId(rs.getInt("store_id"));
        entidad.setActive(rs.getBoolean("active"));
        entidad.setUsername(rs.getString("username"));
        entidad.setPassword(rs.getString("password"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Staff entidad, int id) {
        entidad.setStaffId(id);
    }

    @Override
    protected void validar(Staff entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getFirstName(), "firstName");
        requeridoTexto(entidad.getLastName(), "lastName");
        requeridoPositivo(entidad.getAddressId(), "addressId");
        requeridoPositivo(entidad.getStoreId(), "storeId");
        requeridoTexto(entidad.getUsername(), "username");
        if (entidad.getEmail() != null && !entidad.getEmail().trim().isEmpty() && !Validador.esEmail(entidad.getEmail())) {
            throw new DataException("El correo electrónico no tiene un formato válido.");
        }
    }
}
