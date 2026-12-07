package com.sakila.controlers;

import com.sakila.data.DataException;
import com.sakila.data.LanguageContext;
import com.sakila.models.Language;

import java.sql.Connection;
import java.util.List;

/**
 * Controlador MVC para la gestión de idiomas.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class LanguageController extends ControladorBase<Language> {

    public LanguageController(Connection conexion) {
        super(new LanguageContext(conexion), "idiomas", "name");
    }

    public List<Language> buscarPorNombre(String texto) throws DataException {
        return contexto.buscar(texto, "name");
    }
}
