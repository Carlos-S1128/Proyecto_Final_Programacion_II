package com.sakila;

import com.sakila.controlers.*;
import com.sakila.data.*;
import com.sakila.models.*;
import com.sakila.reports.*;
import com.sakila.util.Validador;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;

/**
 * Prueba de humo del sistema completo contra una base H2 en memoria.
 *
 * <p>Verifica los 63 puntos principales: conteos iniciales, expresiones
 * regulares, CRUD, claves foráneas, claves compuestas, rentas, devoluciones,
 * transacciones, reportes y exportaciones. Se ejecuta con {@code ./test.sh}.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public class PruebaSistema {

    private static int pruebas = 0;

    public static void main(String[] args) throws Exception {
        Connection cn = Conexion.getInstancia().getConexion();
        InicializadorBD.preparar(cn);

        CountryController paises = new CountryController(cn);
        CityController ciudades = new CityController(cn);
        AddressController direcciones = new AddressController(cn);
        LanguageController idiomas = new LanguageController(cn);
        CategoryController categorias = new CategoryController(cn);
        ActorController actores = new ActorController(cn);
        FilmController peliculas = new FilmController(cn);
        StoreController tiendas = new StoreController(cn);
        StaffController empleados = new StaffController(cn);
        CustomerController clientes = new CustomerController(cn);
        InventoryController inventario = new InventoryController(cn);
        RentalController rentas = new RentalController(cn);
        PaymentController pagos = new PaymentController(cn);

        igual(paises.contar(), 20, "países iniciales");
        igual(ciudades.contar(), 30, "ciudades iniciales");
        igual(peliculas.contar(), 24, "películas iniciales");
        igual(inventario.contar(), 45, "copias de inventario");
        igual(rentas.contar(), 34, "rentas iniciales");
        igual(pagos.contar(), 28, "pagos iniciales");
        igual(clientes.contar(), 14, "clientes iniciales");

        // ---------------- validaciones con expresiones regulares ----------------
        comprobar(Validador.esFecha("2026-11-27"), "fecha válida");
        comprobar(!Validador.esFecha("2026-02-31"), "fecha imposible rechazada");
        comprobar(Validador.esCedula("001-1234567-8"), "cédula válida");
        comprobar(!Validador.esCedula("00112345678"), "cédula sin guiones rechazada");
        comprobar(Validador.esTelefono("809-555-0101"), "teléfono válido");
        comprobar(Validador.esEmail("carlos@uasd.edu.do"), "correo válido");
        comprobar(Validador.esSsn("123-45-6789"), "SSN válido");

        // ---------------- CRUD país ----------------
        Country pais = new Country();
        pais.setCountry("Atlántida");
        Country paisCreado = paises.crear(pais);
        comprobar(paisCreado.getCountryId() > 20, "id autoincremental del país");
        comprobar("Atlántida".equals(paises.buscar(paisCreado.getCountryId()).getCountry()),
                "país recuperado por id");
        paisCreado.setCountry("Atlántida Norte");
        paises.actualizar(paisCreado);
        comprobar("Atlántida Norte".equals(paises.buscar(paisCreado.getCountryId()).getCountry()),
                "país actualizado");
        List<Country> porNombre = paises.buscarPorNombre("Atlántida");
        igual(porNombre.size(), 1, "búsqueda de texto de país");

        try {
            paises.eliminar(1);
            fallar("debía impedir eliminar un país con ciudades");
        } catch (DataException esperada) {
            comprobar(esperada.getMessage().contains("relacionados"),
                    "mensaje de clave foránea al eliminar");
        }

        // ---------------- ciudad, dirección y cliente ----------------
        City ciudad = new City();
        ciudad.setCity("Ciudad Prueba");
        ciudad.setCountryId(1);
        City ciudadCreada = ciudades.crear(ciudad);
        comprobar(ciudadCreada.getCityId() > 30, "id autoincremental de ciudad");

        Address direccion = new Address();
        direccion.setAddress("Calle de Prueba 123");
        direccion.setDistrict("Sector Prueba");
        direccion.setCityId(ciudadCreada.getCityId());
        direccion.setPhone("809-555-9999");
        Address direccionCreada = direcciones.crear(direccion);
        comprobar(direccionCreada.getAddressId() > 0, "dirección creada");

        Address invalida = new Address();
        invalida.setAddress("Calle Mala");
        invalida.setDistrict("Sector");
        invalida.setCityId(ciudadCreada.getCityId());
        invalida.setPhone("abc");
        try {
            direcciones.crear(invalida);
            fallar("debía rechazar un teléfono inválido");
        } catch (DataException esperada) {
            comprobar(esperada.getMessage().contains("teléfono"),
                    "validación de teléfono en el contexto");
        }

        Customer cliente = new Customer();
        cliente.setStoreId(1);
        cliente.setFirstName("Juan");
        cliente.setLastName("Pérez");
        cliente.setEmail("juan.perez@correo.com");
        cliente.setAddressId(direccionCreada.getAddressId());
        cliente.setDocumento("015-1234567-8");
        cliente.setActive(true);
        Customer clienteCreado = clientes.crear(cliente);
        comprobar(clienteCreado.getCustomerId() > 14, "cliente creado");
        comprobar(clienteCreado.getCreateDate() != null, "fecha de alta automática");
        comprobar(clientes.porDocumento("015-1234567-8").size() == 1,
                "búsqueda de cliente por cédula");

        // ---------------- película y enlaces ----------------
        Film pelicula = new Film();
        pelicula.setTitle("PELÍCULA DE PRUEBA");
        pelicula.setDescription("Película para probar el ORM.");
        pelicula.setReleaseYear(2026);
        pelicula.setLanguageId(1);
        pelicula.setRentalDuration(3);
        pelicula.setRentalRate(new BigDecimal("2.50"));
        pelicula.setLength(100);
        pelicula.setReplacementCost(new BigDecimal("15.00"));
        pelicula.setRating("PG");
        Film peliculaCreada = peliculas.crear(pelicula);
        comprobar(peliculaCreada.getFilmId() > 24, "película creada");

        peliculas.asignarActor(peliculaCreada.getFilmId(), 1);
        peliculas.asignarCategoria(peliculaCreada.getFilmId(), 1);
        igual(peliculas.actoresDe(peliculaCreada.getFilmId()).size(), 1,
                "actor asignado a la película");
        igual(peliculas.categoriasDe(peliculaCreada.getFilmId()).size(), 1,
                "categoría asignada a la película");
        try {
            peliculas.asignarActor(peliculaCreada.getFilmId(), 1);
            fallar("debía rechazar un enlace repetido");
        } catch (DataException esperada) {
            comprobar(true, "clave compuesta duplicada rechazada");
        }
        comprobar(peliculas.quitarActor(peliculaCreada.getFilmId(), 1),
                "actor quitado de la película");
        peliculas.asignarActor(peliculaCreada.getFilmId(), 1);

        List<Film> delActor = peliculas.porActor(1);
        comprobar(!delActor.isEmpty(), "películas por actor");

        // ---------------- inventario y rentas ----------------
        Inventory copia = new Inventory();
        copia.setFilmId(peliculaCreada.getFilmId());
        copia.setStoreId(1);
        Inventory copiaCreada = inventario.crear(copia);
        comprobar(copiaCreada.getInventoryId() > 45, "copia de inventario creada");

        Rental renta = rentas.rentar(clienteCreado.getCustomerId(),
                copiaCreada.getInventoryId(), 1);
        comprobar(renta.getRentalId() > 34, "renta creada");
        comprobar(!rentas.estaDisponible(copiaCreada.getInventoryId()),
                "la copia queda no disponible");
        igual(rentas.cargo(renta), new BigDecimal("2.50"), "cargo según tarifa");

        try {
            rentas.rentar(clienteCreado.getCustomerId(), copiaCreada.getInventoryId(), 1);
            fallar("debía impedir rentar una copia ya prestada");
        } catch (DataException esperada) {
            comprobar(esperada.getMessage().contains("rentada"),
                    "copia prestada no se renta dos veces");
        }

        BigDecimal monto = rentas.devolverYCobrar(renta.getRentalId(), 1);
        igual(monto, new BigDecimal("2.50"), "devolución y cobro");
        comprobar(rentas.estaDisponible(copiaCreada.getInventoryId()),
                "la copia vuelve a estar disponible");
        igual(pagos.porRenta(renta.getRentalId()).size(), 1, "pago asociado a la renta");

        Inventory copia2 = new Inventory();
        copia2.setFilmId(peliculaCreada.getFilmId());
        copia2.setStoreId(2);
        Inventory copiaCreada2 = inventario.crear(copia2);
        Rental renta2 = rentas.rentarYCobrar(clienteCreado.getCustomerId(),
                copiaCreada2.getInventoryId(), 2);
        igual(pagos.porRenta(renta2.getRentalId()).size(), 1,
                "renta y pago en una transacción");
        comprobar(rentas.activas().size() >= 1, "rentas activas");
        comprobar(!rentas.vencidas().isEmpty(), "el aging encuentra rentas vencidas");

        // ---------------- reportes ----------------
        ServicioReportes reportes = new ServicioReportes(cn);
        comprobar(reportes.resumenGeneral().tamanio() >= 10, "resumen general");
        comprobar(reportes.inventarioPorTienda().tamanio() == 3, "inventario por tienda");
        comprobar(reportes.actoresYPeliculas().tamanio() > 0, "actores y películas");
        comprobar(reportes.rentasPorTienda().tamanio() > 0, "rentas por tienda");
        comprobar(reportes.rentasPorCiudad().tamanio() > 0, "rentas por ciudad");
        comprobar(reportes.rentasPorPais().tamanio() > 0, "rentas por país");
        comprobar(reportes.rentasPorCliente().tamanio() > 0, "rentas por cliente");
        comprobar(reportes.pagosPorTienda().tamanio() > 0, "pagos por tienda");
        comprobar(reportes.pagosPorCiudad().tamanio() > 0, "pagos por ciudad");
        comprobar(reportes.pagosPorPais().tamanio() > 0, "pagos por país");
        comprobar(reportes.pagosPorCliente().tamanio() > 0, "pagos por cliente");
        comprobar(reportes.agingCartera().tamanio() == 6, "aging con cinco rangos y total");
        comprobar(reportes.cuentasPorCobrar().tamanio() > 1, "detalle de cartera");
        comprobar(reportes.peliculasMasRentadas().tamanio() > 0, "películas más rentadas");
        comprobar(reportes.categoriasMasRentadas().tamanio() > 0, "categorías más rentadas");
        comprobar(reportes.ingresosPorMes().tamanio() > 0, "ingresos por mes");

        Tabla resumen = reportes.resumenGeneral();
        resumen.imprimir();
        reportes.agingCartera().imprimir();
        reportes.rentasPorTienda().imprimir();

        Path csv = ExportadorCsv.exportar(resumen);
        Path json = ExportadorJson.exportar(resumen);
        comprobar(Files.size(csv) > 0, "archivo CSV generado");
        comprobar(Files.size(json) > 0, "archivo JSON generado");
        String textoJson = new String(Files.readAllBytes(json), StandardCharsets.UTF_8);
        comprobar(textoJson.contains("\"reporte\""), "JSON con estructura esperada");
        comprobar(Files.readAllLines(csv).size() > 1, "CSV con filas");

        // ---------------- limpieza de las pruebas ----------------
        for (Payment pago : pagos.porRenta(renta.getRentalId())) {
            pagos.eliminar(pago.getPaymentId());
        }
        for (Payment pago : pagos.porRenta(renta2.getRentalId())) {
            pagos.eliminar(pago.getPaymentId());
        }
        rentas.eliminar(renta.getRentalId());
        rentas.eliminar(renta2.getRentalId());
        inventario.eliminar(copiaCreada2.getInventoryId());
        inventario.eliminar(copiaCreada.getInventoryId());
        peliculas.quitarCategoria(peliculaCreada.getFilmId(), 1);
        peliculas.quitarActor(peliculaCreada.getFilmId(), 1);
        peliculas.eliminar(peliculaCreada.getFilmId());
        clientes.eliminar(clienteCreado.getCustomerId());
        direcciones.eliminar(direccionCreada.getAddressId());
        ciudades.eliminar(ciudadCreada.getCityId());
        paises.eliminar(paisCreado.getCountryId());
        comprobar(paises.contar() == 20, "datos de prueba eliminados");

        System.out.println();
        System.out.println("TODAS LAS PRUEBAS PASARON: " + pruebas);
    }

    private static void comprobar(boolean condicion, String mensaje) {
        pruebas++;
        if (!condicion) {
            fallar(mensaje);
        }
        System.out.println("OK " + pruebas + ": " + mensaje);
    }

    private static void igual(Object actual, Object esperado, String mensaje) {
        boolean ok = actual == null ? esperado == null : actual.toString().equals(esperado.toString());
        comprobar(ok, mensaje + " (" + actual + ")");
    }

    private static void fallar(String mensaje) {
        throw new IllegalStateException("FALLO: " + mensaje);
    }
}
