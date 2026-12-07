package com.sakila.vista;

import com.sakila.controlers.AddressController;
import com.sakila.controlers.CityController;
import com.sakila.controlers.CountryController;
import com.sakila.controlers.FilmController;
import com.sakila.controlers.LanguageController;
import com.sakila.controlers.StaffController;
import com.sakila.controlers.StoreController;
import com.sakila.data.DataException;
import com.sakila.models.Actor;
import com.sakila.models.Address;
import com.sakila.models.Category;
import com.sakila.models.City;
import com.sakila.models.Country;
import com.sakila.models.Customer;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Language;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import com.sakila.util.Consola;
import com.sakila.util.Validador;

import java.math.BigDecimal;
import java.util.List;

/**
 * Fábrica de formularios de consola para las entidades del sistema.
 *
 * <p>Cada formulario muestra los catálogos relacionados (países, ciudades,
 * tiendas, etc.) antes de pedir una clave foránea, para que el usuario sepa
 * qué identificadores puede escribir. Los formularios de edición muestran el
 * valor actual entre corchetes y conservan ese valor si se presiona ENTER.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Formularios {

    private Formularios() {
    }

    public static Formulario<Country> pais() {
        return new Formulario<Country>() {
            @Override
            public String titulo() {
                return "países";
            }

            @Override
            public String[] encabezados() {
                return Country.ENCABEZADOS;
            }

            @Override
            public Country nuevo() {
                Country pais = new Country();
                pais.setCountry(Consola.leerObligatorio("Nombre del país: "));
                return pais;
            }

            @Override
            public Country editar(Country actual) {
                actual.setCountry(Consola.leerDefecto("Nombre del país", actual.getCountry()));
                return actual;
            }
        };
    }

    public static Formulario<City> ciudad(CountryController paises) {
        return new Formulario<City>() {
            @Override
            public String titulo() {
                return "ciudades";
            }

            @Override
            public String[] encabezados() {
                return City.ENCABEZADOS;
            }

            @Override
            public City nuevo() {
                mostrarPaises(paises);
                City ciudad = new City();
                ciudad.setCity(Consola.leerObligatorio("Nombre de la ciudad: "));
                ciudad.setCountryId(Consola.leerEntero("Id del país: "));
                return ciudad;
            }

            @Override
            public City editar(City actual) {
                mostrarPaises(paises);
                actual.setCity(Consola.leerDefecto("Nombre de la ciudad", actual.getCity()));
                actual.setCountryId(Consola.leerEnteroDefecto("Id del país", actual.getCountryId()));
                return actual;
            }
        };
    }

    public static Formulario<Address> direccion(CityController ciudades) {
        return new Formulario<Address>() {
            @Override
            public String titulo() {
                return "direcciones";
            }

            @Override
            public String[] encabezados() {
                return Address.ENCABEZADOS;
            }

            @Override
            public Address nuevo() {
                mostrarCiudades(ciudades);
                Address direccion = new Address();
                direccion.setAddress(Consola.leerObligatorio("Calle y número: "));
                direccion.setAddress2(textoOpcional("Segunda línea (opcional): "));
                direccion.setDistrict(Consola.leerObligatorio("Distrito o sector: "));
                direccion.setCityId(Consola.leerEntero("Id de la ciudad: "));
                direccion.setPostalCode(textoOpcional("Código postal (opcional): "));
                direccion.setPhone(pedirTelefono(null));
                return direccion;
            }

            @Override
            public Address editar(Address actual) {
                mostrarCiudades(ciudades);
                actual.setAddress(Consola.leerDefecto("Calle y número", actual.getAddress()));
                actual.setAddress2(Consola.leerDefecto("Segunda línea", actual.getAddress2()));
                actual.setDistrict(Consola.leerDefecto("Distrito o sector", actual.getDistrict()));
                actual.setCityId(Consola.leerEnteroDefecto("Id de la ciudad", actual.getCityId()));
                actual.setPostalCode(Consola.leerDefecto("Código postal", actual.getPostalCode()));
                actual.setPhone(pedirTelefono(actual.getPhone()));
                return actual;
            }
        };
    }

    public static Formulario<Language> idioma() {
        return new Formulario<Language>() {
            @Override
            public String titulo() {
                return "idiomas";
            }

            @Override
            public String[] encabezados() {
                return Language.ENCABEZADOS;
            }

            @Override
            public Language nuevo() {
                Language idioma = new Language();
                idioma.setName(Consola.leerObligatorio("Nombre del idioma: "));
                return idioma;
            }

            @Override
            public Language editar(Language actual) {
                actual.setName(Consola.leerDefecto("Nombre del idioma", actual.getName()));
                return actual;
            }
        };
    }

    public static Formulario<Category> categoria() {
        return new Formulario<Category>() {
            @Override
            public String titulo() {
                return "categorías";
            }

            @Override
            public String[] encabezados() {
                return Category.ENCABEZADOS;
            }

            @Override
            public Category nuevo() {
                Category categoria = new Category();
                categoria.setName(Consola.leerObligatorio("Nombre de la categoría: "));
                return categoria;
            }

            @Override
            public Category editar(Category actual) {
                actual.setName(Consola.leerDefecto("Nombre de la categoría", actual.getName()));
                return actual;
            }
        };
    }

    public static Formulario<Actor> actor() {
        return new Formulario<Actor>() {
            @Override
            public String titulo() {
                return "actores";
            }

            @Override
            public String[] encabezados() {
                return Actor.ENCABEZADOS;
            }

            @Override
            public Actor nuevo() {
                Actor actor = new Actor();
                actor.setFirstName(Consola.leerObligatorio("Nombre del actor: "));
                actor.setLastName(Consola.leerObligatorio("Apellido del actor: "));
                return actor;
            }

            @Override
            public Actor editar(Actor actual) {
                actual.setFirstName(Consola.leerDefecto("Nombre", actual.getFirstName()));
                actual.setLastName(Consola.leerDefecto("Apellido", actual.getLastName()));
                return actual;
            }
        };
    }

    public static Formulario<Customer> cliente(StoreController tiendas,
            AddressController direcciones) {
        return new Formulario<Customer>() {
            @Override
            public String titulo() {
                return "clientes";
            }

            @Override
            public String[] encabezados() {
                return Customer.ENCABEZADOS;
            }

            @Override
            public Customer nuevo() {
                mostrarTiendas(tiendas);
                mostrarDirecciones(direcciones);
                Customer cliente = new Customer();
                cliente.setStoreId(Consola.leerEntero("Id de la tienda: "));
                cliente.setFirstName(Consola.leerObligatorio("Nombre del cliente: "));
                cliente.setLastName(Consola.leerObligatorio("Apellido del cliente: "));
                cliente.setEmail(pedirEmail(null));
                cliente.setAddressId(Consola.leerEntero("Id de la dirección: "));
                cliente.setDocumento(pedirDocumento(null));
                cliente.setActive(Consola.confirmar("¿El cliente está activo?"));
                return cliente;
            }

            @Override
            public Customer editar(Customer actual) {
                mostrarTiendas(tiendas);
                mostrarDirecciones(direcciones);
                actual.setStoreId(Consola.leerEnteroDefecto("Id de la tienda", actual.getStoreId()));
                actual.setFirstName(Consola.leerDefecto("Nombre", actual.getFirstName()));
                actual.setLastName(Consola.leerDefecto("Apellido", actual.getLastName()));
                actual.setEmail(pedirEmail(actual.getEmail()));
                actual.setAddressId(Consola.leerEnteroDefecto("Id de la dirección", actual.getAddressId()));
                actual.setDocumento(pedirDocumento(actual.getDocumento()));
                actual.setActive(Consola.confirmar("¿El cliente está activo?"));
                return actual;
            }
        };
    }

    public static Formulario<Staff> empleado(StoreController tiendas,
            AddressController direcciones) {
        return new Formulario<Staff>() {
            @Override
            public String titulo() {
                return "empleados";
            }

            @Override
            public String[] encabezados() {
                return Staff.ENCABEZADOS;
            }

            @Override
            public Staff nuevo() {
                mostrarTiendas(tiendas);
                mostrarDirecciones(direcciones);
                Staff empleado = new Staff();
                empleado.setFirstName(Consola.leerObligatorio("Nombre del empleado: "));
                empleado.setLastName(Consola.leerObligatorio("Apellido del empleado: "));
                empleado.setAddressId(Consola.leerEntero("Id de la dirección: "));
                empleado.setEmail(pedirEmail(null));
                empleado.setStoreId(Consola.leerEntero("Id de la tienda: "));
                empleado.setActive(Consola.confirmar("¿El empleado está activo?"));
                empleado.setUsername(Consola.leerObligatorio("Nombre de usuario: "));
                empleado.setPassword(textoOpcional("Contraseña (opcional): "));
                return empleado;
            }

            @Override
            public Staff editar(Staff actual) {
                mostrarTiendas(tiendas);
                mostrarDirecciones(direcciones);
                actual.setFirstName(Consola.leerDefecto("Nombre", actual.getFirstName()));
                actual.setLastName(Consola.leerDefecto("Apellido", actual.getLastName()));
                actual.setAddressId(Consola.leerEnteroDefecto("Id de la dirección", actual.getAddressId()));
                actual.setEmail(pedirEmail(actual.getEmail()));
                actual.setStoreId(Consola.leerEnteroDefecto("Id de la tienda", actual.getStoreId()));
                actual.setActive(Consola.confirmar("¿El empleado está activo?"));
                actual.setUsername(Consola.leerDefecto("Usuario", actual.getUsername()));
                actual.setPassword(Consola.leerDefecto("Contraseña", actual.getPassword()));
                return actual;
            }
        };
    }

    public static Formulario<Store> tienda(StaffController empleados,
            AddressController direcciones) {
        return new Formulario<Store>() {
            @Override
            public String titulo() {
                return "tiendas";
            }

            @Override
            public String[] encabezados() {
                return Store.ENCABEZADOS;
            }

            @Override
            public Store nuevo() {
                mostrarEmpleados(empleados);
                mostrarDirecciones(direcciones);
                Store tienda = new Store();
                tienda.setManagerStaffId(Consola.leerEntero("Id del empleado gerente: "));
                tienda.setAddressId(Consola.leerEntero("Id de la dirección: "));
                return tienda;
            }

            @Override
            public Store editar(Store actual) {
                mostrarEmpleados(empleados);
                mostrarDirecciones(direcciones);
                actual.setManagerStaffId(Consola.leerEnteroDefecto("Id del gerente",
                        actual.getManagerStaffId()));
                actual.setAddressId(Consola.leerEnteroDefecto("Id de la dirección",
                        actual.getAddressId()));
                return actual;
            }
        };
    }

    public static Formulario<Inventory> inventario(FilmController peliculas,
            StoreController tiendas) {
        return new Formulario<Inventory>() {
            @Override
            public String titulo() {
                return "inventario";
            }

            @Override
            public String[] encabezados() {
                return Inventory.ENCABEZADOS;
            }

            @Override
            public Inventory nuevo() {
                mostrarPeliculas(peliculas);
                mostrarTiendas(tiendas);
                Inventory copia = new Inventory();
                copia.setFilmId(Consola.leerEntero("Id de la película: "));
                copia.setStoreId(Consola.leerEntero("Id de la tienda: "));
                return copia;
            }

            @Override
            public Inventory editar(Inventory actual) {
                mostrarPeliculas(peliculas);
                mostrarTiendas(tiendas);
                actual.setFilmId(Consola.leerEnteroDefecto("Id de la película", actual.getFilmId()));
                actual.setStoreId(Consola.leerEnteroDefecto("Id de la tienda", actual.getStoreId()));
                return actual;
            }
        };
    }

    public static Formulario<Film> pelicula(LanguageController idiomas) {
        return new Formulario<Film>() {
            @Override
            public String titulo() {
                return "películas";
            }

            @Override
            public String[] encabezados() {
                return Film.ENCABEZADOS;
            }

            @Override
            public Film nuevo() {
                mostrarIdiomas(idiomas);
                Film pelicula = new Film();
                pelicula.setTitle(Consola.leerObligatorio("Título: "));
                pelicula.setDescription(textoOpcional("Sinopsis (opcional): "));
                pelicula.setReleaseYear(Consola.leerEnteroOpcional("Año de estreno (vacío = sin dato): ", null));
                pelicula.setLanguageId(Consola.leerEntero("Id del idioma: "));
                pelicula.setRentalDuration(Consola.leerEnteroDefecto("Días de renta", 3));
                pelicula.setRentalRate(Consola.leerMonto("Tarifa de renta: "));
                pelicula.setLength(Consola.leerEnteroOpcional("Duración en minutos (vacío = sin dato): ", null));
                pelicula.setReplacementCost(Consola.leerMontoDefecto("Costo de reposición",
                        new BigDecimal("19.99")));
                pelicula.setRating(rating("PG"));
                pelicula.setSpecialFeatures(textoOpcional("Contenido especial (opcional): "));
                return pelicula;
            }

            @Override
            public Film editar(Film actual) {
                mostrarIdiomas(idiomas);
                actual.setTitle(Consola.leerDefecto("Título", actual.getTitle()));
                actual.setDescription(Consola.leerDefecto("Sinopsis", actual.getDescription()));
                actual.setReleaseYear(Consola.leerEnteroOpcional("Año de estreno",
                        actual.getReleaseYear()));
                actual.setLanguageId(Consola.leerEnteroDefecto("Id del idioma",
                        actual.getLanguageId()));
                actual.setRentalDuration(Consola.leerEnteroDefecto("Días de renta",
                        actual.getRentalDuration()));
                actual.setRentalRate(Consola.leerMontoDefecto("Tarifa de renta",
                        actual.getRentalRate()));
                actual.setLength(Consola.leerEnteroOpcional("Duración en minutos",
                        actual.getLength()));
                actual.setReplacementCost(Consola.leerMontoDefecto("Costo de reposición",
                        actual.getReplacementCost()));
                actual.setRating(rating(actual.getRating()));
                actual.setSpecialFeatures(Consola.leerDefecto("Contenido especial",
                        actual.getSpecialFeatures()));
                return actual;
            }
        };
    }

    private static String textoOpcional(String mensaje) {
        String valor = Consola.leer(mensaje);
        return valor.isEmpty() ? null : valor;
    }

    private static String pedirTelefono(String actual) {
        while (true) {
            String valor = Consola.leerDefecto("Teléfono (809-555-0101)", actual);
            if (Validador.esTelefono(valor)) {
                return valor;
            }
            Consola.error("Formato inválido. Use 809-555-0101.");
        }
    }

    private static String pedirEmail(String actual) {
        while (true) {
            String valor = Consola.leerDefecto("Correo electrónico (opcional)", actual);
            if (valor == null || valor.isEmpty()) {
                return null;
            }
            if (Validador.esEmail(valor)) {
                return valor;
            }
            Consola.error("Formato de correo inválido.");
        }
    }

    private static String pedirDocumento(String actual) {
        while (true) {
            String valor = Consola.leerDefecto("Cédula (000-0000000-0, opcional)", actual);
            if (valor == null || valor.isEmpty()) {
                return null;
            }
            if (Validador.esCedula(valor)) {
                return valor;
            }
            Consola.error("Formato de cédula inválido.");
        }
    }

    private static String rating(String actual) {
        while (true) {
            String valor = Consola.leerDefecto("Clasificación (G, PG, PG-13, R, NC-17)",
                    actual == null ? "PG" : actual);
            if (valor == null || valor.isEmpty()) {
                return null;
            }
            switch (valor) {
                case "G":
                case "PG":
                case "PG-13":
                case "R":
                case "NC-17":
                    return valor;
                default:
                    Consola.error("Clasificación no válida.");
                    break;
            }
        }
    }

    private static void mostrarPaises(CountryController paises) {
        try {
            for (Country pais : paises.listar()) {
                Consola.info("  " + pais.getCountryId() + " - " + pais.getCountry());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }

    private static void mostrarCiudades(CityController ciudades) {
        try {
            for (City ciudad : ciudades.listar()) {
                Consola.info("  " + ciudad.getCityId() + " - " + ciudad.getCity());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }

    private static void mostrarTiendas(StoreController tiendas) {
        try {
            for (Store tienda : tiendas.listar()) {
                Consola.info("  " + tienda.getStoreId() + " - Tienda "
                        + tienda.getStoreId());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }

    private static void mostrarDirecciones(AddressController direcciones) {
        try {
            for (Address direccion : direcciones.listar()) {
                Consola.info("  " + direccion.getAddressId() + " - " + direccion.getAddress());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }

    private static void mostrarEmpleados(StaffController empleados) {
        try {
            for (Staff empleado : empleados.listar()) {
                Consola.info("  " + empleado.getStaffId() + " - "
                        + empleado.getFirstName() + " " + empleado.getLastName());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }

    private static void mostrarPeliculas(FilmController peliculas) {
        try {
            List<Film> lista = peliculas.listar();
            for (Film pelicula : lista) {
                Consola.info("  " + pelicula.getFilmId() + " - " + pelicula.getTitle());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }

    private static void mostrarIdiomas(LanguageController idiomas) {
        try {
            for (Language idioma : idiomas.listar()) {
                Consola.info("  " + idioma.getLanguageId() + " - " + idioma.getName());
            }
        } catch (DataException e) {
            Consola.error(e.getMessage());
        }
    }
}
