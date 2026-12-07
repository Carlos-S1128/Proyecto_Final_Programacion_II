package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa una dirección de la tabla <b>address</b>. Se usa para las tiendas, los empleados y los clientes. La ciudad se guarda como clave foránea.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Address extends ModeloBase {

    public static final String TABLA = "address";

    public static final String[] ENCABEZADOS = {"ID", "Dirección", "Distrito", "Ciudad (ID)", "Código postal", "Teléfono", "Actualizado"};

    private int addressId;

    private String address;

    private String address2;

    private String district;

    private int cityId;

    private String postalCode;

    private String phone;

    private LocalDateTime lastUpdate;

    public Address() {
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return addressId;
    }

    @Override
    public String getEtiqueta() {
        return getAddress() + " (" + getDistrict() + ")";
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getAddressId()),
            getAddress() == null ? "" : getAddress(),
            getDistrict() == null ? "" : getDistrict(),
            String.valueOf(getCityId()),
            getPostalCode() == null ? "" : getPostalCode(),
            getPhone() == null ? "" : getPhone(),
            Validador.formatear(getLastUpdate())
        };
    }
}
