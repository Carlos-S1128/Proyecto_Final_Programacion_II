package com.sakila.vista;

import com.sakila.controlers.ControladorBase;
import com.sakila.data.DataException;
import com.sakila.models.ModeloBase;
import com.sakila.util.Consola;

import java.util.List;

/**
 * Menú genérico de CRUD reutilizable por todas las entidades.
 *
 * <p>Ofrece listar, buscar, crear, editar y eliminar. La captura de datos se
 * delega en un {@link Formulario}, por lo que el menú no conoce los campos de
 * cada tabla.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @param <T> modelo que administra el menú
 * @author Carlos Sanchez
 */
public final class MenuCrud<T extends ModeloBase> {

    private final ControladorBase<T> controlador;

    private final Formulario<T> formulario;

    public MenuCrud(ControladorBase<T> controlador, Formulario<T> formulario) {
        this.controlador = controlador;
        this.formulario = formulario;
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Gestión de " + formulario.titulo());
            Consola.info("1. Listar");
            Consola.info("2. Buscar (por id o por texto)");
            Consola.info("3. Crear");
            Consola.info("4. Editar");
            Consola.info("5. Eliminar");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        listar();
                        break;
                    case 2:
                        buscar();
                        break;
                    case 3:
                        crear();
                        break;
                    case 4:
                        editar();
                        break;
                    case 5:
                        eliminar();
                        break;
                    case 0:
                        salir = true;
                        break;
                    default:
                        Consola.error("Opción no válida.");
                        break;
                }
            } catch (DataException e) {
                Consola.error(e.getMessage());
            } catch (IllegalArgumentException e) {
                Consola.error(e.getMessage());
            }
            if (!salir) {
                Consola.pausar();
            }
        }
    }

    private void listar() throws DataException {
        Consola.imprimirLista(formulario.titulo(), controlador.listar(), formulario.encabezados());
        Consola.info("Total: " + controlador.contar());
    }

    private void buscar() throws DataException {
        String texto = Consola.leerObligatorio("Escriba un id o parte del texto a buscar: ");
        List<T> resultados;
        try {
            int id = Integer.parseInt(texto);
            T encontrado = controlador.buscar(id);
            resultados = new java.util.ArrayList<>();
            if (encontrado != null) {
                resultados.add(encontrado);
            }
        } catch (NumberFormatException e) {
            resultados = controlador.buscarTexto(texto);
        }
        Consola.imprimirLista("Resultados", resultados, formulario.encabezados());
    }

    private void crear() throws DataException {
        T entidad = formulario.nuevo();
        T creada = controlador.crear(entidad);
        Consola.exito("Registro creado con id " + creada.getId() + ".");
    }

    private void editar() throws DataException {
        int id = Consola.leerEntero("Id del registro a editar: ");
        T actual = controlador.buscar(id);
        if (actual == null) {
            Consola.error("No existe un registro con id " + id + ".");
            return;
        }
        T modificado = formulario.editar(actual);
        controlador.actualizar(modificado);
        Consola.exito("Registro actualizado.");
    }

    private void eliminar() throws DataException {
        int id = Consola.leerEntero("Id del registro a eliminar: ");
        if (!Consola.confirmar("¿Seguro que desea eliminar el registro " + id + "?")) {
            Consola.info("Operación cancelada.");
            return;
        }
        if (controlador.eliminar(id)) {
            Consola.exito("Registro eliminado.");
        } else {
            Consola.error("No existe un registro con id " + id + ".");
        }
    }
}
