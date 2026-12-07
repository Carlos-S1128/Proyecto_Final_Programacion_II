package com.sakila.data;

import com.sakila.models.FilmCategory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>film_category</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link FilmCategory} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class FilmCategoryContext extends DataContext<FilmCategory> {

    public FilmCategoryContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return FilmCategory.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"film_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return false;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "film_id",
            "category_id",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(FilmCategory entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("film_id", entidad.getFilmId());
        datos.put("category_id", entidad.getCategoryId());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected FilmCategory mapear(ResultSet rs) throws SQLException {
        FilmCategory entidad = new FilmCategory();
        entidad.setFilmId(rs.getInt("film_id"));
        entidad.setCategoryId(rs.getInt("category_id"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(FilmCategory entidad, int id) {
        // La clave es compuesta: no hay id generado.
    }

    @Override
    protected void validar(FilmCategory entidad) throws DataException {
        super.validar(entidad);
        requeridoPositivo(entidad.getFilmId(), "filmId");
        requeridoPositivo(entidad.getCategoryId(), "categoryId");
    }
}
