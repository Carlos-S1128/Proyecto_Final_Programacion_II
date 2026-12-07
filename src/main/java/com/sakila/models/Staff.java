package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa un empleado de la tabla <b>staff</b>. Cada empleado trabaja en una tienda y tiene una dirección. El nombre de usuario se valida con expresiones regulares en la consola.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Staff extends ModeloBase {

    public static final String TABLA = "staff";

    public static final String[] ENCABEZADOS = {"ID", "Nombre", "Apellido", "Email", "Tienda (ID)", "Activo", "Usuario"};

    private int staffId;

    private String firstName;

    private String lastName;

    private int addressId;

    private String email;

    private int storeId;

    private boolean active;

    private String username;

    private String password;

    private LocalDateTime lastUpdate;

    public Staff() {
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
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

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getStoreId() {
        return storeId;
    }

    public void setStoreId(int storeId) {
        this.storeId = storeId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return staffId;
    }

    @Override
    public String getEtiqueta() {
        return getFirstName() + " " + getLastName();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getStaffId()),
            getFirstName() == null ? "" : getFirstName(),
            getLastName() == null ? "" : getLastName(),
            getEmail() == null ? "" : getEmail(),
            String.valueOf(getStoreId()),
            isActive() ? "Sí" : "No",
            getUsername() == null ? "" : getUsername()
        };
    }
}
