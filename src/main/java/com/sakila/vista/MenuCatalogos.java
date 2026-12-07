package com.sakila.vista;

import com.sakila.controlers.ActorController;
import com.sakila.controlers.AddressController;
import com.sakila.controlers.CategoryController;
import com.sakila.controlers.CityController;
import com.sakila.controlers.CountryController;
import com.sakila.controlers.LanguageController;
import com.sakila.util.Consola;

/**
 * Menú de catálogos geográficos y de clasificación: países, ciudades,
 * direcciones, idiomas, categorías y actores.
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuCatalogos {

    private final CountryController paises;

    private final CityController ciudades;

    private final AddressController direcciones;

    private final LanguageController idiomas;

    private final CategoryController categorias;

    private final ActorController actores;

    public MenuCatalogos(CountryController paises, CityController ciudades,
            AddressController direcciones, LanguageController idiomas,
            CategoryController categorias, ActorController actores) {
        this.paises = paises;
        this.ciudades = ciudades;
        this.direcciones = direcciones;
        this.idiomas = idiomas;
        this.categorias = categorias;
        this.actores = actores;
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Catálogos");
            Consola.info("1. Países");
            Consola.info("2. Ciudades");
            Consola.info("3. Direcciones");
            Consola.info("4. Idiomas");
            Consola.info("5. Categorías");
            Consola.info("6. Actores");
            Consola.info("0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            switch (opcion) {
                case 1:
                    new MenuCrud<>(paises, Formularios.pais()).mostrar();
                    break;
                case 2:
                    new MenuCrud<>(ciudades, Formularios.ciudad(paises)).mostrar();
                    break;
                case 3:
                    new MenuCrud<>(direcciones, Formularios.direccion(ciudades)).mostrar();
                    break;
                case 4:
                    new MenuCrud<>(idiomas, Formularios.idioma()).mostrar();
                    break;
                case 5:
                    new MenuCrud<>(categorias, Formularios.categoria()).mostrar();
                    break;
                case 6:
                    new MenuCrud<>(actores, Formularios.actor()).mostrar();
                    break;
                case 0:
                    salir = true;
                    break;
                default:
                    Consola.error("Opción no válida.");
                    Consola.pausar();
                    break;
            }
        }
    }
}
