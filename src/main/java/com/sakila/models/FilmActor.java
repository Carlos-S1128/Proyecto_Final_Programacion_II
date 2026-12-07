package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa la tabla de enlace <b>film_actor</b>, que resuelve la relación de muchos a muchos entre películas y actores. Su clave primaria es compuesta: <code>actor_id</code> y <code>film_id</code>.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class FilmActor extends ModeloBase {

    public static final String TABLA = "film_actor";

    public static final String[] ENCABEZADOS = {"Actor (ID)", "Película (ID)", "Actualizado"};

    private int actorId;

    private int filmId;

    private LocalDateTime lastUpdate;

    public FilmActor() {
    }

    public int getActorId() {
        return actorId;
    }

    public void setActorId(int actorId) {
        this.actorId = actorId;
    }

    public int getFilmId() {
        return filmId;
    }

    public void setFilmId(int filmId) {
        this.filmId = filmId;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    @Override
    public int getId() {
        // La tabla usa clave compuesta y no tiene un id simple.
        return 0;
    }

    @Override
    public String getEtiqueta() {
        return "Actor " + getActorId() + " - Película " + getFilmId();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getActorId()),
            String.valueOf(getFilmId()),
            Validador.formatear(getLastUpdate())
        };
    }
}
