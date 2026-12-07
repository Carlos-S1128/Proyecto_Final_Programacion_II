package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa una ciudad de la tabla <b>city</b>. Cada ciudad pertenece a un país mediante la clave foránea <code>country_id</code>.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class City extends ModeloBase {

    public static final String TABLA = "city";

    public static final String[] ENCABEZADOS = {"ID", "Ciudad", "País (ID)", "Actualizado"};

    private int cityId;

    private String city;

    private int countryId;

    private LocalDateTime lastUpdate;

    public City() {
    }

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getCountryId() {
        return countryId;
    }

    public void setCountryId(int countryId) {
        this.countryId = countryId;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return cityId;
    }

    @Override
    public String getEtiqueta() {
        return getCity();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getCityId()),
            getCity() == null ? "" : getCity(),
            String.valueOf(getCountryId()),
            Validador.formatear(getLastUpdate())
        };
    }
}
