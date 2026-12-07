package com.sakila.reports;

import com.sakila.controlers.ActorController;
import com.sakila.controlers.AddressController;
import com.sakila.controlers.CategoryController;
import com.sakila.controlers.CityController;
import com.sakila.controlers.CountryController;
import com.sakila.controlers.CustomerController;
import com.sakila.controlers.FilmActorController;
import com.sakila.controlers.FilmCategoryController;
import com.sakila.controlers.FilmController;
import com.sakila.controlers.InventoryController;
import com.sakila.controlers.LanguageController;
import com.sakila.controlers.PaymentController;
import com.sakila.controlers.RentalController;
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
import com.sakila.models.FilmActor;
import com.sakila.models.FilmCategory;
import com.sakila.models.Inventory;
import com.sakila.models.ModeloBase;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import com.sakila.models.Store;
import com.sakila.util.Genericos;
import com.sakila.util.Validador;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Servicio de reportes y estadísticas del sistema Sakila.
 *
 * <p>Los cálculos se hacen en memoria con las listas de los controladores y
 * con {@link HashMap}, {@link ArrayList}, {@link HashSet} y comodines
 * genéricos, tal como pide el requerimiento. Cada método devuelve una
 * {@link Tabla} que la consola puede imprimir y exportar a CSV o JSON.</p>
 *
 * <p>Reportes incluidos:</p>
 * <ul>
 *   <li>Listado de cualquier tabla.</li>
 *   <li>Resumen general, inventario por tienda y disponibilidad.</li>
 *   <li>Actores y las películas en las que participan.</li>
 *   <li>Rentas y pagos agrupados por tienda, ciudad, país y cliente.</li>
 *   <li>Aging de cuentas por cobrar y su detalle.</li>
 *   <li>Películas y categorías más rentadas, ingresos por mes.</li>
 * </ul>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class ServicioReportes {

    public static final String[][] TABLAS = {
        {"country", "Países"},
        {"city", "Ciudades"},
        {"address", "Direcciones"},
        {"language", "Idiomas"},
        {"category", "Categorías"},
        {"actor", "Actores"},
        {"film", "Películas"},
        {"film_actor", "Actores por película"},
        {"film_category", "Categorías por película"},
        {"store", "Tiendas"},
        {"staff", "Empleados"},
        {"customer", "Clientes"},
        {"inventory", "Inventario"},
        {"rental", "Rentas"},
        {"payment", "Pagos"},
    };

    private final CountryController paises;

    private final CityController ciudades;

    private final AddressController direcciones;

    private final StoreController tiendas;

    private final StaffController empleados;

    private final CustomerController clientes;

    private final FilmController peliculas;

    private final InventoryController inventario;

    private final RentalController rentas;

    private final PaymentController pagos;

    private final ActorController actores;

    private final CategoryController categorias;

    private final LanguageController idiomas;

    private final FilmActorController enlacesActor;

    private final FilmCategoryController enlacesCategoria;

    private Map<Integer, Country> mapaPaises = new HashMap<>();

    private Map<Integer, City> mapaCiudades = new HashMap<>();

    private Map<Integer, Address> mapaDirecciones = new HashMap<>();

    private Map<Integer, Store> mapaTiendas = new HashMap<>();

    private Map<Integer, Staff> mapaEmpleados = new HashMap<>();

    private Map<Integer, Customer> mapaClientes = new HashMap<>();

    private Map<Integer, Film> mapaPeliculas = new HashMap<>();

    private Map<Integer, Inventory> mapaInventario = new HashMap<>();

    private Map<Integer, Category> mapaCategorias = new HashMap<>();

    private Map<Integer, BigDecimal> pagosPorRenta = new HashMap<>();

    private Map<Integer, List<Integer>> categoriasPorPelicula = new HashMap<>();

    public ServicioReportes(Connection conexion) {
        this.paises = new CountryController(conexion);
        this.ciudades = new CityController(conexion);
        this.direcciones = new AddressController(conexion);
        this.tiendas = new StoreController(conexion);
        this.empleados = new StaffController(conexion);
        this.clientes = new CustomerController(conexion);
        this.peliculas = new FilmController(conexion);
        this.inventario = new InventoryController(conexion);
        this.rentas = new RentalController(conexion);
        this.pagos = new PaymentController(conexion);
        this.actores = new ActorController(conexion);
        this.categorias = new CategoryController(conexion);
        this.idiomas = new LanguageController(conexion);
        this.enlacesActor = new FilmActorController(conexion);
        this.enlacesCategoria = new FilmCategoryController(conexion);
    }

    public Tabla listarTabla(String clave) throws DataException {
        switch (clave) {
            case "country":
                return tablaDe("Listado de países", paises.listar(), Country.ENCABEZADOS);
            case "city":
                return tablaDe("Listado de ciudades", ciudades.listar(), City.ENCABEZADOS);
            case "address":
                return tablaDe("Listado de direcciones", direcciones.listar(), Address.ENCABEZADOS);
            case "language":
                return tablaDe("Listado de idiomas", idiomas.listar(),
                        com.sakila.models.Language.ENCABEZADOS);
            case "category":
                return tablaDe("Listado de categorías", categorias.listar(), Category.ENCABEZADOS);
            case "actor":
                return tablaDe("Listado de actores", actores.listar(), Actor.ENCABEZADOS);
            case "film":
                return tablaDe("Listado de películas", peliculas.listar(), Film.ENCABEZADOS);
            case "film_actor":
                return tablaDe("Actores por película", enlacesActor.listar(),
                        FilmActor.ENCABEZADOS);
            case "film_category":
                return tablaDe("Categorías por película", enlacesCategoria.listar(),
                        FilmCategory.ENCABEZADOS);
            case "store":
                return tablaDe("Listado de tiendas", tiendas.listar(), Store.ENCABEZADOS);
            case "staff":
                return tablaDe("Listado de empleados", empleados.listar(), Staff.ENCABEZADOS);
            case "customer":
                return tablaDe("Listado de clientes", clientes.listar(), Customer.ENCABEZADOS);
            case "inventory":
                return tablaDe("Listado de inventario", inventario.listar(),
                        Inventory.ENCABEZADOS);
            case "rental":
                return tablaDe("Listado de rentas", rentas.listar(),
                        com.sakila.models.Rental.ENCABEZADOS);
            case "payment":
                return tablaDe("Listado de pagos", pagos.listar(), Payment.ENCABEZADOS);
            default:
                throw new IllegalArgumentException("Tabla desconocida: " + clave);
        }
    }

    private Tabla tablaDe(String titulo, List<? extends ModeloBase> registros,
            String[] encabezados) {
        Tabla tabla = new Tabla(titulo, encabezados);
        for (ModeloBase registro : registros) {
            tabla.agregar(registro.toFila());
        }
        return tabla;
    }

    public Tabla inventarioPorTienda() throws DataException {
        cargarCatalogos();
        List<Inventory> copias = inventario.getLista();
        Tabla tabla = new Tabla("Inventario por tienda", "Tienda", "Copias",
                "Películas distintas", "Valor de reposición", "Tarifa promedio",
                "Rentas activas");
        BigDecimal valorTotal = BigDecimal.ZERO;
        int copiasTotal = 0;
        for (Store tienda : tiendas.getLista()) {
            int cantidad = 0;
            Set<Integer> peliculasDistintas = new HashSet<>();
            BigDecimal valor = BigDecimal.ZERO;
            List<BigDecimal> tarifas = new ArrayList<>();
            for (Inventory copia : copias) {
                if (copia.getStoreId() != tienda.getStoreId()) {
                    continue;
                }
                cantidad++;
                peliculasDistintas.add(copia.getFilmId());
                Film film = mapaPeliculas.get(copia.getFilmId());
                if (film != null) {
                    if (film.getReplacementCost() != null) {
                        valor = valor.add(film.getReplacementCost());
                    }
                    if (film.getRentalRate() != null) {
                        tarifas.add(film.getRentalRate());
                    }
                }
            }
            int activas = rentasActivasEnTienda(tienda.getStoreId());
            valorTotal = valorTotal.add(valor);
            copiasTotal += cantidad;
            tabla.agregar("Tienda " + tienda.getStoreId(), String.valueOf(cantidad),
                    String.valueOf(peliculasDistintas.size()), monto(valor),
                    monto(BigDecimal.valueOf(Genericos.promedio(tarifas))),
                    String.valueOf(activas));
        }
        tabla.agregar("TOTAL", String.valueOf(copiasTotal),
                String.valueOf(peliculasEnInventario()), monto(valorTotal),
                monto(tarifaPromedio()), String.valueOf(rentas.activas().size()));
        return tabla;
    }

    public Tabla resumenInventario() throws DataException {
        cargarCatalogos();
        int copias = inventario.getLista().size();
        int activas = rentas.activas().size();
        Tabla tabla = new Tabla("Resumen del inventario", "Indicador", "Valor");
        tabla.agregar("Copias en inventario", String.valueOf(copias));
        tabla.agregar("Películas distintas en inventario",
                String.valueOf(peliculasEnInventario()));
        tabla.agregar("Copias rentadas actualmente", String.valueOf(activas));
        tabla.agregar("Copias disponibles", String.valueOf(copias - activas));
        tabla.agregar("Disponibilidad",
                porcentaje(copias == 0 ? 0 : (copias - activas) * 100.0 / copias));
        tabla.agregar("Valor total de reposición", monto(valorInventario()));
        tabla.agregar("Tarifa promedio de renta", monto(tarifaPromedio()));
        return tabla;
    }

    public Tabla actoresYPeliculas() throws DataException {
        cargarCatalogos();
        Map<Integer, Integer> conteo = new HashMap<>();
        Map<Integer, List<String>> titulos = new HashMap<>();
        for (FilmActor enlace : enlacesActor.listar()) {
            conteo.merge(enlace.getActorId(), 1, Integer::sum);
            Film film = mapaPeliculas.get(enlace.getFilmId());
            if (film != null) {
                titulos.computeIfAbsent(enlace.getActorId(), k -> new ArrayList<>())
                        .add(film.getTitle());
            }
        }
        List<Actor> lista = new ArrayList<>(actores.getLista());
        lista.sort((a, b) -> Integer.compare(
                conteo.getOrDefault(b.getActorId(), 0),
                conteo.getOrDefault(a.getActorId(), 0)));
        Tabla tabla = new Tabla("Actores y películas en las que participa",
                "Actor", "Películas", "Títulos");
        List<Integer> cantidades = new ArrayList<>();
        for (Actor actor : lista) {
            int cantidad = conteo.getOrDefault(actor.getActorId(), 0);
            cantidades.add(cantidad);
            List<String> pelis = titulos.getOrDefault(actor.getActorId(), new ArrayList<>());
            tabla.agregar(actor.getEtiqueta(), String.valueOf(cantidad),
                    resumirTitulos(pelis));
        }
        tabla.agregar("PROMEDIO", String.format(Locale.US, "%.2f",
                Genericos.promedio(cantidades)), "");
        return tabla;
    }

    public Tabla peliculasDeActor(int actorId) throws DataException {
        cargarCatalogos();
        Actor actor = actores.buscar(actorId);
        if (actor == null) {
            throw new DataException("No existe el actor con id " + actorId + ".");
        }
        Tabla tabla = new Tabla("Películas de " + actor.getEtiqueta(),
                "ID", "Película", "Categorías", "Rentas");
        Map<Integer, Integer> rentasPorPelicula = new HashMap<>();
        for (Rental renta : rentas.getLista()) {
            Inventory copia = mapaInventario.get(renta.getInventoryId());
            if (copia != null) {
                rentasPorPelicula.merge(copia.getFilmId(), 1, Integer::sum);
            }
        }
        for (FilmActor enlace : enlacesActor.porActor(actorId)) {
            Film film = mapaPeliculas.get(enlace.getFilmId());
            if (film == null) {
                continue;
            }
            tabla.agregar(String.valueOf(film.getFilmId()), film.getTitle(),
                    categoriasDePelicula(film.getFilmId()),
                    String.valueOf(rentasPorPelicula.getOrDefault(film.getFilmId(), 0)));
        }
        return tabla;
    }

    public Tabla rentasPorTienda() throws DataException {
        return agruparRentas("Rentas por tienda", "Tienda", this::nombreTiendaDeRenta);
    }

    public Tabla rentasPorCiudad() throws DataException {
        return agruparRentas("Rentas por ciudad", "Ciudad", this::nombreCiudadDeRenta);
    }

    public Tabla rentasPorPais() throws DataException {
        return agruparRentas("Rentas por país", "País", this::nombrePaisDeRenta);
    }

    public Tabla rentasPorCliente() throws DataException {
        return agruparRentas("Rentas por cliente", "Cliente", this::nombreClienteDeRenta);
    }

    private Tabla agruparRentas(String titulo, String columna,
            Function<Rental, String> grupo) throws DataException {
        cargarCatalogos();
        Map<String, Acumulado> acumulados = new HashMap<>();
        for (Rental renta : rentas.listar()) {
            String clave = grupo.apply(renta);
            Acumulado acumulado = acumulados.computeIfAbsent(clave, k -> new Acumulado());
            acumulado.cantidad++;
            acumulado.monto = acumulado.monto.add(tarifaDeRenta(renta));
        }
        return tablaAgrupada(titulo, columna, "Rentas", "Monto facturado", acumulados);
    }

    public Tabla pagosPorTienda() throws DataException {
        return agruparPagos("Pagos por tienda", "Tienda", this::nombreTiendaDePago);
    }

    public Tabla pagosPorCiudad() throws DataException {
        return agruparPagos("Pagos por ciudad", "Ciudad", this::nombreCiudadDePago);
    }

    public Tabla pagosPorPais() throws DataException {
        return agruparPagos("Pagos por país", "País", this::nombrePaisDePago);
    }

    public Tabla pagosPorCliente() throws DataException {
        return agruparPagos("Pagos por cliente", "Cliente", this::nombreClienteDePago);
    }

    private Tabla agruparPagos(String titulo, String columna,
            Function<Payment, String> grupo) throws DataException {
        cargarCatalogos();
        Map<String, Acumulado> acumulados = new HashMap<>();
        for (Payment pago : pagos.listar()) {
            String clave = grupo.apply(pago);
            Acumulado acumulado = acumulados.computeIfAbsent(clave, k -> new Acumulado());
            acumulado.cantidad++;
            acumulado.monto = acumulado.monto.add(pago.getAmount());
        }
        return tablaAgrupada(titulo, columna, "Pagos", "Total cobrado", acumulados);
    }

    private Tabla tablaAgrupada(String titulo, String columna, String etiquetaCantidad,
            String etiquetaMonto, Map<String, Acumulado> acumulados) {
        List<Map.Entry<String, Acumulado>> entradas = new ArrayList<>(acumulados.entrySet());
        entradas.sort((a, b) -> b.getValue().monto.compareTo(a.getValue().monto));
        Tabla tabla = new Tabla(titulo, columna, etiquetaCantidad, etiquetaMonto, "Promedio");
        int totalCantidad = 0;
        BigDecimal totalMonto = BigDecimal.ZERO;
        for (Map.Entry<String, Acumulado> entrada : entradas) {
            Acumulado valor = entrada.getValue();
            totalCantidad += valor.cantidad;
            totalMonto = totalMonto.add(valor.monto);
            tabla.agregar(entrada.getKey(), String.valueOf(valor.cantidad),
                    monto(valor.monto), monto(valor.promedio()));
        }
        tabla.agregar("TOTAL", String.valueOf(totalCantidad), monto(totalMonto),
                monto(totalCantidad == 0 ? BigDecimal.ZERO
                        : totalMonto.divide(BigDecimal.valueOf(totalCantidad), 2,
                                RoundingMode.HALF_UP)));
        return tabla;
    }

    public Tabla agingCartera() throws DataException {
        cargarCatalogos();
        String[] rangos = {"0 - 7 días", "8 - 30 días", "31 - 60 días", "61 - 90 días",
            "Más de 90 días"};
        int[] cantidades = new int[rangos.length];
        BigDecimal[] saldos = {BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ZERO};
        BigDecimal total = BigDecimal.ZERO;
        int totalRentas = 0;
        for (Rental renta : rentas.getLista()) {
            BigDecimal saldo = saldoPendiente(renta);
            if (saldo.signum() <= 0 || renta.getRentalDate() == null) {
                continue;
            }
            long dias = ChronoUnit.DAYS.between(renta.getRentalDate(), LocalDateTime.now());
            int indice = rangoAging(dias);
            cantidades[indice]++;
            saldos[indice] = saldos[indice].add(saldo);
            total = total.add(saldo);
            totalRentas++;
        }
        Tabla tabla = new Tabla("Aging de cuentas por cobrar", "Rango (días)",
                "Rentas", "Saldo pendiente", "% del total");
        for (int i = 0; i < rangos.length; i++) {
            double porcentaje = total.signum() == 0 ? 0
                    : saldos[i].doubleValue() * 100.0 / total.doubleValue();
            tabla.agregar(rangos[i], String.valueOf(cantidades[i]), monto(saldos[i]),
                    porcentaje(porcentaje));
        }
        tabla.agregar("TOTAL", String.valueOf(totalRentas), monto(total), "100.0%");
        return tabla;
    }

    public Tabla cuentasPorCobrar() throws DataException {
        cargarCatalogos();
        List<Rental> pendientes = new ArrayList<>();
        for (Rental renta : rentas.getLista()) {
            if (saldoPendiente(renta).signum() > 0) {
                pendientes.add(renta);
            }
        }
        pendientes.sort((a, b) -> Long.compare(diasDeRenta(b), diasDeRenta(a)));
        Tabla tabla = new Tabla("Cuentas por cobrar - detalle", "Renta", "Cliente",
                "Película", "Tienda", "Fecha renta", "Días", "Esperado", "Pagado", "Saldo");
        BigDecimal totalEsperado = BigDecimal.ZERO;
        BigDecimal totalPagado = BigDecimal.ZERO;
        BigDecimal totalSaldo = BigDecimal.ZERO;
        for (Rental renta : pendientes) {
            BigDecimal esperado = tarifaDeRenta(renta);
            BigDecimal pagado = pagosPorRenta.getOrDefault(renta.getRentalId(), BigDecimal.ZERO);
            BigDecimal saldo = saldoPendiente(renta);
            Inventory copia = mapaInventario.get(renta.getInventoryId());
            Film film = copia == null ? null : mapaPeliculas.get(copia.getFilmId());
            tabla.agregar(String.valueOf(renta.getRentalId()),
                    nombreCliente(renta.getCustomerId()),
                    film == null ? "" : film.getTitle(),
                    nombreTiendaDeRenta(renta),
                    Validador.formatear(renta.getRentalDate()),
                    String.valueOf(diasDeRenta(renta)),
                    monto(esperado), monto(pagado), monto(saldo));
            totalEsperado = totalEsperado.add(esperado);
            totalPagado = totalPagado.add(pagado);
            totalSaldo = totalSaldo.add(saldo);
        }
        tabla.agregar("TOTAL", "", "", "", "", "",
                monto(totalEsperado), monto(totalPagado), monto(totalSaldo));
        return tabla;
    }

    public Tabla peliculasMasRentadas() throws DataException {
        cargarCatalogos();
        Map<Integer, Integer> conteo = new HashMap<>();
        Map<Integer, BigDecimal> ingresos = new HashMap<>();
        for (Rental renta : rentas.getLista()) {
            Inventory copia = mapaInventario.get(renta.getInventoryId());
            if (copia == null) {
                continue;
            }
            conteo.merge(copia.getFilmId(), 1, Integer::sum);
            ingresos.merge(copia.getFilmId(), tarifaDeRenta(renta), BigDecimal::add);
        }
        List<Map.Entry<Integer, Integer>> entradas = new ArrayList<>(conteo.entrySet());
        entradas.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        Tabla tabla = new Tabla("Películas más rentadas", "ID", "Película", "Rentas",
                "Ingresos");
        for (Map.Entry<Integer, Integer> entrada : entradas) {
            Film film = mapaPeliculas.get(entrada.getKey());
            tabla.agregar(String.valueOf(entrada.getKey()),
                    film == null ? "" : film.getTitle(),
                    String.valueOf(entrada.getValue()),
                    monto(ingresos.getOrDefault(entrada.getKey(), BigDecimal.ZERO)));
        }
        return tabla;
    }

    public Tabla categoriasMasRentadas() throws DataException {
        cargarCatalogos();
        Map<Integer, Integer> conteo = new HashMap<>();
        Map<Integer, BigDecimal> ingresos = new HashMap<>();
        for (Rental renta : rentas.getLista()) {
            Inventory copia = mapaInventario.get(renta.getInventoryId());
            if (copia == null) {
                continue;
            }
            List<Integer> categoriasPelicula = categoriasPorPelicula
                    .getOrDefault(copia.getFilmId(), new ArrayList<>());
            for (Integer categoriaId : categoriasPelicula) {
                conteo.merge(categoriaId, 1, Integer::sum);
                ingresos.merge(categoriaId, tarifaDeRenta(renta), BigDecimal::add);
            }
        }
        List<Map.Entry<Integer, Integer>> entradas = new ArrayList<>(conteo.entrySet());
        entradas.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        Tabla tabla = new Tabla("Categorías más rentadas", "Categoría", "Rentas",
                "Ingresos");
        for (Map.Entry<Integer, Integer> entrada : entradas) {
            Category categoria = mapaCategorias.get(entrada.getKey());
            tabla.agregar(categoria == null ? String.valueOf(entrada.getKey())
                    : categoria.getName(), String.valueOf(entrada.getValue()),
                    monto(ingresos.getOrDefault(entrada.getKey(), BigDecimal.ZERO)));
        }
        return tabla;
    }

    public Tabla ingresosPorMes() throws DataException {
        cargarCatalogos();
        Map<YearMonth, Acumulado> acumulados = new HashMap<>();
        for (Payment pago : pagos.getLista()) {
            if (pago.getPaymentDate() == null) {
                continue;
            }
            YearMonth mes = YearMonth.from(pago.getPaymentDate());
            Acumulado acumulado = acumulados.computeIfAbsent(mes, k -> new Acumulado());
            acumulado.cantidad++;
            acumulado.monto = acumulado.monto.add(pago.getAmount());
        }
        List<Map.Entry<YearMonth, Acumulado>> entradas =
                new ArrayList<>(acumulados.entrySet());
        entradas.sort(Map.Entry.comparingByKey());
        Tabla tabla = new Tabla("Ingresos por mes", "Mes", "Pagos", "Total cobrado",
                "Promedio");
        for (Map.Entry<YearMonth, Acumulado> entrada : entradas) {
            Acumulado valor = entrada.getValue();
            tabla.agregar(entrada.getKey().toString(), String.valueOf(valor.cantidad),
                    monto(valor.monto), monto(valor.promedio()));
        }
        return tabla;
    }

    public Tabla resumenGeneral() throws DataException {
        cargarCatalogos();
        int clientesActivos = 0;
        for (Customer cliente : clientes.getLista()) {
            if (cliente.isActive()) {
                clientesActivos++;
            }
        }
        List<Rental> todasLasRentas = rentas.getLista();
        List<Rental> activas = rentas.activas();
        List<BigDecimal> montosPagos = new ArrayList<>();
        for (Payment pago : pagos.getLista()) {
            montosPagos.add(pago.getAmount());
        }
        BigDecimal cartera = BigDecimal.ZERO;
        for (Rental renta : todasLasRentas) {
            cartera = cartera.add(saldoPendiente(renta));
        }
        BigDecimal ingresos = Genericos.sumar(montosPagos);
        Tabla tabla = new Tabla("Resumen general del negocio", "Indicador", "Valor");
        tabla.agregar("Clientes registrados", String.valueOf(clientes.getLista().size()));
        tabla.agregar("Clientes activos", String.valueOf(clientesActivos));
        tabla.agregar("Películas registradas", String.valueOf(peliculas.getLista().size()));
        tabla.agregar("Copias en inventario", String.valueOf(inventario.getLista().size()));
        tabla.agregar("Tiendas", String.valueOf(tiendas.getLista().size()));
        tabla.agregar("Empleados", String.valueOf(empleados.getLista().size()));
        tabla.agregar("Rentas registradas", String.valueOf(todasLasRentas.size()));
        tabla.agregar("Rentas activas", String.valueOf(activas.size()));
        tabla.agregar("Rentas devueltas",
                String.valueOf(todasLasRentas.size() - activas.size()));
        tabla.agregar("Rentas vencidas", String.valueOf(rentas.vencidas().size()));
        tabla.agregar("Ingresos cobrados", monto(ingresos));
        tabla.agregar("Cartera pendiente", monto(cartera));
        tabla.agregar("Pago promedio", monto(BigDecimal.valueOf(
                Genericos.promedio(montosPagos))));
        tabla.agregar("Tarifa promedio de renta", monto(tarifaPromedio()));
        tabla.agregar("Películas rentadas distintas",
                String.valueOf(peliculasRentadasDistintas()));
        tabla.agregar("Tasa de devolución", porcentaje(todasLasRentas.isEmpty() ? 0
                : (todasLasRentas.size() - activas.size()) * 100.0 / todasLasRentas.size()));
        tabla.agregar("Promedio de rentas por cliente",
                String.format(Locale.US, "%.2f", clientes.getLista().isEmpty() ? 0
                        : (double) todasLasRentas.size() / clientes.getLista().size()));
        return tabla;
    }

    private void cargarCatalogos() throws DataException {
        mapaPaises = Genericos.indexar(paises.listar(), Country::getCountryId);
        mapaCiudades = Genericos.indexar(ciudades.listar(), City::getCityId);
        mapaDirecciones = Genericos.indexar(direcciones.listar(), Address::getAddressId);
        mapaTiendas = Genericos.indexar(tiendas.listar(), Store::getStoreId);
        mapaEmpleados = Genericos.indexar(empleados.listar(), Staff::getStaffId);
        mapaClientes = Genericos.indexar(clientes.listar(), Customer::getCustomerId);
        mapaPeliculas = Genericos.indexar(peliculas.listar(), Film::getFilmId);
        mapaInventario = Genericos.indexar(inventario.listar(), Inventory::getInventoryId);
        mapaCategorias = Genericos.indexar(categorias.listar(), Category::getCategoryId);
        actores.listar();
        idiomas.listar();
        enlacesActor.listar();
        enlacesCategoria.listar();
        rentas.listar();
        pagos.listar();

        pagosPorRenta = new HashMap<>();
        for (Payment pago : pagos.getLista()) {
            if (pago.getRentalId() != null) {
                pagosPorRenta.merge(pago.getRentalId(), pago.getAmount(), BigDecimal::add);
            }
        }
        categoriasPorPelicula = new HashMap<>();
        for (FilmCategory enlace : enlacesCategoria.getLista()) {
            categoriasPorPelicula
                    .computeIfAbsent(enlace.getFilmId(), k -> new ArrayList<>())
                    .add(enlace.getCategoryId());
        }
    }

    private BigDecimal saldoPendiente(Rental renta) {
        BigDecimal esperado = tarifaDeRenta(renta);
        BigDecimal pagado = pagosPorRenta.getOrDefault(renta.getRentalId(), BigDecimal.ZERO);
        BigDecimal saldo = esperado.subtract(pagado);
        return saldo.signum() < 0 ? BigDecimal.ZERO : saldo;
    }

    private BigDecimal tarifaDeRenta(Rental renta) {
        Inventory copia = mapaInventario.get(renta.getInventoryId());
        if (copia == null) {
            return BigDecimal.ZERO;
        }
        Film film = mapaPeliculas.get(copia.getFilmId());
        return film == null || film.getRentalRate() == null
                ? BigDecimal.ZERO : film.getRentalRate();
    }

    private long diasDeRenta(Rental renta) {
        if (renta.getRentalDate() == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(renta.getRentalDate(), LocalDateTime.now());
    }

    private int rangoAging(long dias) {
        if (dias <= 7) {
            return 0;
        }
        if (dias <= 30) {
            return 1;
        }
        if (dias <= 60) {
            return 2;
        }
        if (dias <= 90) {
            return 3;
        }
        return 4;
    }

    private String nombreCliente(int customerId) {
        Customer cliente = mapaClientes.get(customerId);
        return cliente == null ? "Cliente " + customerId
                : cliente.getFirstName() + " " + cliente.getLastName();
    }

    private String nombreTiendaDeRenta(Rental renta) {
        Inventory copia = mapaInventario.get(renta.getInventoryId());
        if (copia == null) {
            return "Sin tienda";
        }
        Store tienda = mapaTiendas.get(copia.getStoreId());
        return tienda == null ? "Tienda " + copia.getStoreId()
                : "Tienda " + tienda.getStoreId();
    }

    private String nombreCiudadDeRenta(Rental renta) {
        return ciudadDeCliente(renta.getCustomerId());
    }

    private String nombrePaisDeRenta(Rental renta) {
        return paisDeCliente(renta.getCustomerId());
    }

    private String nombreClienteDeRenta(Rental renta) {
        return nombreCliente(renta.getCustomerId());
    }

    private String nombreTiendaDePago(Payment pago) {
        Staff empleado = mapaEmpleados.get(pago.getStaffId());
        if (empleado == null) {
            return "Sin tienda";
        }
        Store tienda = mapaTiendas.get(empleado.getStoreId());
        return tienda == null ? "Tienda " + empleado.getStoreId()
                : "Tienda " + tienda.getStoreId();
    }

    private String nombreCiudadDePago(Payment pago) {
        return ciudadDeCliente(pago.getCustomerId());
    }

    private String nombrePaisDePago(Payment pago) {
        return paisDeCliente(pago.getCustomerId());
    }

    private String nombreClienteDePago(Payment pago) {
        return nombreCliente(pago.getCustomerId());
    }

    private String ciudadDeCliente(int customerId) {
        Customer cliente = mapaClientes.get(customerId);
        if (cliente == null) {
            return "Sin ciudad";
        }
        Address direccion = mapaDirecciones.get(cliente.getAddressId());
        if (direccion == null) {
            return "Sin ciudad";
        }
        City ciudad = mapaCiudades.get(direccion.getCityId());
        return ciudad == null ? "Sin ciudad" : ciudad.getCity();
    }

    private String paisDeCliente(int customerId) {
        Customer cliente = mapaClientes.get(customerId);
        if (cliente == null) {
            return "Sin país";
        }
        Address direccion = mapaDirecciones.get(cliente.getAddressId());
        if (direccion == null) {
            return "Sin país";
        }
        City ciudad = mapaCiudades.get(direccion.getCityId());
        if (ciudad == null) {
            return "Sin país";
        }
        Country pais = mapaPaises.get(ciudad.getCountryId());
        return pais == null ? "Sin país" : pais.getCountry();
    }

    private int rentasActivasEnTienda(int storeId) throws DataException {
        int contador = 0;
        for (Rental renta : rentas.activas()) {
            Inventory copia = mapaInventario.get(renta.getInventoryId());
            if (copia != null && copia.getStoreId() == storeId) {
                contador++;
            }
        }
        return contador;
    }

    private int peliculasEnInventario() {
        Set<Integer> distintas = new HashSet<>();
        for (Inventory copia : mapaInventario.values()) {
            distintas.add(copia.getFilmId());
        }
        return distintas.size();
    }

    private BigDecimal valorInventario() {
        BigDecimal total = BigDecimal.ZERO;
        for (Inventory copia : mapaInventario.values()) {
            Film film = mapaPeliculas.get(copia.getFilmId());
            if (film != null && film.getReplacementCost() != null) {
                total = total.add(film.getReplacementCost());
            }
        }
        return total;
    }

    private BigDecimal tarifaPromedio() throws DataException {
        List<BigDecimal> tarifas = new ArrayList<>();
        for (Film film : peliculas.getLista()) {
            if (film.getRentalRate() != null) {
                tarifas.add(film.getRentalRate());
            }
        }
        return BigDecimal.valueOf(Genericos.promedio(tarifas));
    }

    private int peliculasRentadasDistintas() {
        Set<Integer> distintas = new HashSet<>();
        for (Rental renta : rentas.getLista()) {
            Inventory copia = mapaInventario.get(renta.getInventoryId());
            if (copia != null) {
                distintas.add(copia.getFilmId());
            }
        }
        return distintas.size();
    }

    private String resumirTitulos(List<String> titulos) {
        if (titulos.isEmpty()) {
            return "";
        }
        List<String> primeros = titulos.size() > 3 ? titulos.subList(0, 3) : titulos;
        String texto = String.join(", ", primeros);
        return titulos.size() > 3 ? texto + " (+" + (titulos.size() - 3) + ")" : texto;
    }

    private String categoriasDePelicula(int filmId) {
        List<String> nombres = new ArrayList<>();
        for (Integer categoriaId : categoriasPorPelicula
                .getOrDefault(filmId, new ArrayList<>())) {
            Category categoria = mapaCategorias.get(categoriaId);
            if (categoria != null) {
                nombres.add(categoria.getName());
            }
        }
        return String.join(", ", nombres);
    }

    private String monto(BigDecimal valor) {
        BigDecimal seguro = valor == null ? BigDecimal.ZERO : valor;
        return seguro.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String porcentaje(double valor) {
        return String.format(Locale.US, "%.1f%%", valor);
    }

    private static final class Acumulado {

        private int cantidad;

        private BigDecimal monto = BigDecimal.ZERO;

        private BigDecimal promedio() {
            return cantidad == 0 ? BigDecimal.ZERO
                    : monto.divide(BigDecimal.valueOf(cantidad), 2, RoundingMode.HALF_UP);
        }
    }
}
