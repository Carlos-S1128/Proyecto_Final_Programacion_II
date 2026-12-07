package com.sakila.data;

import com.sakila.models.Address;
import com.sakila.util.Validador;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>address</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Address} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class AddressContext extends DataContext<Address> {

    public AddressContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Address.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"address_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "address",
            "address2",
            "district",
            "city_id",
            "postal_code",
            "phone",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Address entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("address_id", entidad.getAddressId());
        datos.put("address", entidad.getAddress());
        datos.put("address2", entidad.getAddress2());
        datos.put("district", entidad.getDistrict());
        datos.put("city_id", entidad.getCityId());
        datos.put("postal_code", entidad.getPostalCode());
        datos.put("phone", entidad.getPhone());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Address mapear(ResultSet rs) throws SQLException {
        Address entidad = new Address();
        entidad.setAddressId(rs.getInt("address_id"));
        entidad.setAddress(rs.getString("address"));
        entidad.setAddress2(rs.getString("address2"));
        entidad.setDistrict(rs.getString("district"));
        entidad.setCityId(rs.getInt("city_id"));
        entidad.setPostalCode(rs.getString("postal_code"));
        entidad.setPhone(rs.getString("phone"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Address entidad, int id) {
        entidad.setAddressId(id);
    }

    @Override
    protected void validar(Address entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getAddress(), "address");
        requeridoTexto(entidad.getDistrict(), "district");
        requeridoPositivo(entidad.getCityId(), "cityId");
        requeridoTexto(entidad.getPhone(), "phone");
        if (!Validador.esTelefono(entidad.getPhone())) {
            throw new DataException("El teléfono debe tener el formato 809-555-0101.");
        }
    }
}
