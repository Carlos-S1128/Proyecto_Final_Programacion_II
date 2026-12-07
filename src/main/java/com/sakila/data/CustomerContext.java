package com.sakila.data;

import com.sakila.models.Customer;
import com.sakila.util.Validador;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>customer</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Customer} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CustomerContext extends DataContext<Customer> {

    public CustomerContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Customer.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"customer_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "store_id",
            "first_name",
            "last_name",
            "email",
            "address_id",
            "documento",
            "active",
            "create_date",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Customer entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getCreateDate() == null) {
            entidad.setCreateDate(LocalDateTime.now());
        }
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("customer_id", entidad.getCustomerId());
        datos.put("store_id", entidad.getStoreId());
        datos.put("first_name", entidad.getFirstName());
        datos.put("last_name", entidad.getLastName());
        datos.put("email", entidad.getEmail());
        datos.put("address_id", entidad.getAddressId());
        datos.put("documento", entidad.getDocumento());
        datos.put("active", entidad.isActive());
        datos.put("create_date", entidad.getCreateDate());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Customer mapear(ResultSet rs) throws SQLException {
        Customer entidad = new Customer();
        entidad.setCustomerId(rs.getInt("customer_id"));
        entidad.setStoreId(rs.getInt("store_id"));
        entidad.setFirstName(rs.getString("first_name"));
        entidad.setLastName(rs.getString("last_name"));
        entidad.setEmail(rs.getString("email"));
        entidad.setAddressId(rs.getInt("address_id"));
        entidad.setDocumento(rs.getString("documento"));
        entidad.setActive(rs.getBoolean("active"));
        entidad.setCreateDate(rs.getObject("create_date", LocalDateTime.class));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Customer entidad, int id) {
        entidad.setCustomerId(id);
    }

    @Override
    protected void validar(Customer entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getFirstName(), "firstName");
        requeridoTexto(entidad.getLastName(), "lastName");
        requeridoPositivo(entidad.getStoreId(), "storeId");
        requeridoPositivo(entidad.getAddressId(), "addressId");
        if (entidad.getEmail() != null && !entidad.getEmail().trim().isEmpty() && !Validador.esEmail(entidad.getEmail())) {
            throw new DataException("El correo electrónico no tiene un formato válido.");
        }
        if (entidad.getDocumento() != null && !entidad.getDocumento().trim().isEmpty() && !Validador.esCedula(entidad.getDocumento())) {
            throw new DataException("La cédula debe tener el formato 000-0000000-0.");
        }
    }
}
