package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa un actor o actriz de la tabla <b>actor</b>. Su relación con las películas es de muchos a muchos y se guarda en <code>film_actor</code>.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class Actor extends ModeloBase {

    public static final String TABLA = "actor";

    public static final String[] ENCABEZADOS = {"ID", "Nombre", "Apellido", "Actualizado"};

    private int actorId;

    private String firstName;

    private String lastName;

    private LocalDateTime lastUpdate;

    public Actor() {
    }

    public int getActorId() {
        return actorId;
    }

    public void setActorId(int actorId) {
        this.actorId = actorId;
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

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        return actorId;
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
            String.valueOf(getActorId()),
            getFirstName() == null ? "" : getFirstName(),
            getLastName() == null ? "" : getLastName(),
            Validador.formatear(getLastUpdate())
        };
    }
}
