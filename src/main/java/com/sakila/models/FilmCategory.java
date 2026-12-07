package com.sakila.models;

import java.time.LocalDateTime;
import com.sakila.util.Validador;

/**
 * Representa la tabla de enlace <b>film_category</b>, que resuelve la relación de muchos a muchos entre películas y categorías. Su clave primaria es compuesta: <code>film_id</code> y <code>category_id</code>.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class FilmCategory extends ModeloBase {

    public static final String TABLA = "film_category";

    public static final String[] ENCABEZADOS = {"Película (ID)", "Categoría (ID)", "Actualizado"};

    private int filmId;

    private int categoryId;

    private LocalDateTime lastUpdate;

    public FilmCategory() {
    }

    public int getFilmId() {
        return filmId;
    }

    public void setFilmId(int filmId) {
        this.filmId = filmId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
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
        return "Película " + getFilmId() + " - Categoría " + getCategoryId();
    }

    @Override
    public String[] getEncabezados() {
        return ENCABEZADOS;
    }

    @Override
    public String[] toFila() {
        return new String[] {
            String.valueOf(getFilmId()),
            String.valueOf(getCategoryId()),
            Validador.formatear(getLastUpdate())
        };
    }
}
