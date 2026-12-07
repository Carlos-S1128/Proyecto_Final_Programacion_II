package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa un idioma de la tabla <b>language</b>. Las películas tienen un idioma principal y, opcionalmente, uno original.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Language extends ModeloBase {

    public static final String TABLA = "language";

    public static final String[] ENCABEZADOS = {"ID", "Idioma", "Actualizado"};

    private int languageId;

    private String name;

    private LocalDateTime lastUpdate;

    public Language() {
    }

    public int getLanguageId() {
        return languageId;
    }

    public void setLanguageId(int languageId) {
        this.languageId = languageId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return languageId;
    }

    @Override
    public String getEtiqueta() {
        return getName();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getLanguageId()),
            getName() == null ? "" : getName(),
            Validador.formatear(getLastUpdate())
        };
    }
}
