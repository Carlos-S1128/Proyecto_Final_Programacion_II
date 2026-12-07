package com.sakila.data;

import com.sakila.models.Film;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>film</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Film} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class FilmContext extends DataContext<Film> {

    public FilmContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Film.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"film_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "title",
            "description",
            "release_year",
            "language_id",
            "original_language_id",
            "rental_duration",
            "rental_rate",
            "length",
            "replacement_cost",
            "rating",
            "special_features",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Film entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("film_id", entidad.getFilmId());
        datos.put("title", entidad.getTitle());
        datos.put("description", entidad.getDescription());
        datos.put("release_year", entidad.getReleaseYear());
        datos.put("language_id", entidad.getLanguageId());
        datos.put("original_language_id", entidad.getOriginalLanguageId());
        datos.put("rental_duration", entidad.getRentalDuration());
        datos.put("rental_rate", entidad.getRentalRate());
        datos.put("length", entidad.getLength());
        datos.put("replacement_cost", entidad.getReplacementCost());
        datos.put("rating", entidad.getRating());
        datos.put("special_features", entidad.getSpecialFeatures());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Film mapear(ResultSet rs) throws SQLException {
        Film entidad = new Film();
        entidad.setFilmId(rs.getInt("film_id"));
        entidad.setTitle(rs.getString("title"));
        entidad.setDescription(rs.getString("description"));
        entidad.setReleaseYear(rs.getObject("release_year", Integer.class));
        entidad.setLanguageId(rs.getInt("language_id"));
        entidad.setOriginalLanguageId(rs.getObject("original_language_id", Integer.class));
        entidad.setRentalDuration(rs.getInt("rental_duration"));
        entidad.setRentalRate(rs.getBigDecimal("rental_rate"));
        entidad.setLength(rs.getObject("length", Integer.class));
        entidad.setReplacementCost(rs.getBigDecimal("replacement_cost"));
        entidad.setRating(rs.getString("rating"));
        entidad.setSpecialFeatures(rs.getString("special_features"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Film entidad, int id) {
        entidad.setFilmId(id);
    }

    @Override
    protected void validar(Film entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getTitle(), "title");
        requeridoPositivo(entidad.getLanguageId(), "languageId");
        if (entidad.getRentalDuration() <= 0) {
            throw new DataException("Los días de renta deben ser mayores que cero.");
        }
        if (entidad.getRentalRate() == null || entidad.getRentalRate().signum() <= 0) {
            throw new DataException("La tarifa de renta debe ser mayor que cero.");
        }
        if (entidad.getReplacementCost() == null || entidad.getReplacementCost().signum() <= 0) {
            throw new DataException("El costo de reposición debe ser mayor que cero.");
        }
        if (entidad.getReleaseYear() != null && (entidad.getReleaseYear() < 1900 || entidad.getReleaseYear() > 2100)) {
            throw new DataException("El año de estreno debe estar entre 1900 y 2100.");
        }
    }
}
