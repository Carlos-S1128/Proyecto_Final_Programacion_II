package com.sakila.data;

import com.sakila.models.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contexto de datos de la tabla <b>category</b>. Implementa el mapeo entre
 * las columnas de la base de datos y la clase {@link Category} y define las
 * validaciones propias de la entidad. Las operaciones CRUD las hereda de
 * {@link DataContext} y no pueden ser sobrescritas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class CategoryContext extends DataContext<Category> {

    public CategoryContext(java.sql.Connection conexion) {
        super(conexion);
    }

    @Override
    protected String tabla() {
        return Category.TABLA;
    }

    @Override
    protected String[] claves() {
        return new String[] {"category_id"};
    }

    @Override
    protected boolean claveAutoincremental() {
        return true;
    }

    @Override
    protected String[] columnas() {
        return new String[] {
            "name",
            "last_update"
        };
    }

    @Override
    protected Map<String, Object> valores(Category entidad) {
        Map<String, Object> datos = new LinkedHashMap<>();
        if (entidad.getLastUpdate() == null) {
            entidad.setLastUpdate(LocalDateTime.now());
        }
        datos.put("category_id", entidad.getCategoryId());
        datos.put("name", entidad.getName());
        datos.put("last_update", entidad.getLastUpdate());
        return datos;
    }

    @Override
    protected Category mapear(ResultSet rs) throws SQLException {
        Category entidad = new Category();
        entidad.setCategoryId(rs.getInt("category_id"));
        entidad.setName(rs.getString("name"));
        entidad.setLastUpdate(rs.getObject("last_update", LocalDateTime.class));
        return entidad;
    }

    @Override
    protected void asignarIdGenerado(Category entidad, int id) {
        entidad.setCategoryId(id);
    }

    @Override
    protected void validar(Category entidad) throws DataException {
        super.validar(entidad);
        requeridoTexto(entidad.getName(), "name");
    }
}
