package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa un país de la tabla <b>country</b>. Es el nivel más alto de la jerarquía geográfica del sistema: país, ciudad, dirección.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Country extends ModeloBase {

    public static final String TABLA = "country";

    public static final String[] ENCABEZADOS = {"ID", "País", "Actualizado"};

    private int countryId;

    private String country;

    private LocalDateTime lastUpdate;

    public Country() {
    }

    public int getCountryId() {
        return countryId;
    }

    public void setCountryId(int countryId) {
        this.countryId = countryId;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return countryId;
    }

    @Override
    public String getEtiqueta() {
        return getCountry();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getCountryId()),
            getCountry() == null ? "" : getCountry(),
            Validador.formatear(getLastUpdate())
        };
    }
}
