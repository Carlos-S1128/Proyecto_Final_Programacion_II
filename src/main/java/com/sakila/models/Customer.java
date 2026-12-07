package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa un cliente de la tabla <b>customer</b>. Guarda la tienda a la que está asociado, su dirección y su cédula o documento, la cual se valida con expresión regular.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Customer extends ModeloBase {

    public static final String TABLA = "customer";

    public static final String[] ENCABEZADOS = {"ID", "Tienda (ID)", "Nombre", "Apellido", "Email", "Documento", "Activo", "Alta"};

    private int customerId;

    private int storeId;

    private String firstName;

    private String lastName;

    private String email;

    private int addressId;

    private String documento;

    private boolean active;

    private LocalDateTime createDate;

    private LocalDateTime lastUpdate;

    public Customer() {
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getStoreId() {
        return storeId;
    }

    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return customerId;
    }

    @Override
    public String getEtiqueta() {
        return getCustomerId() + " - " + getFirstName() + " " + getLastName();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getCustomerId()),
            String.valueOf(getStoreId()),
            getFirstName() == null ? "" : getFirstName(),
            getLastName() == null ? "" : getLastName(),
            getEmail() == null ? "" : getEmail(),
            getDocumento() == null ? "" : getDocumento(),
            isActive() ? "Sí" : "No",
            Validador.formatear(getCreateDate())
        };
    }
}
