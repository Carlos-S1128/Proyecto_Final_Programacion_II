package com.sakila.vista;

import com.sakila.data.DataException;
import com.sakila.reports.ExportadorCsv;
import com.sakila.reports.ExportadorJson;
import com.sakila.reports.ServicioReportes;
import com.sakila.reports.Tabla;
import com.sakila.util.Consola;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Menú de reportes y estadísticas.
 *
 * <p>Permite imprimir cualquier reporte y exportarlo a CSV o JSON. La opción
 * de exportar todo genera un archivo de cada reporte en la carpeta
 * {@code exportaciones}.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class MenuReportes {

    private final ServicioReportes servicio;

    public MenuReportes(ServicioReportes servicio) {
        this.servicio = servicio;
    }

    public void mostrar() {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("Reportes y estadísticas");
            Consola.info(" 1. Listado por tabla");
            Consola.info(" 2. Resumen general del negocio");
            Consola.info(" 3. Inventario por tienda");
            Consola.info(" 4. Resumen del inventario");
            Consola.info(" 5. Actores y películas en las que participan");
            Consola.info(" 6. Películas de un actor");
            Consola.info(" 7. Rentas por tienda");
            Consola.info(" 8. Rentas por ciudad");
            Consola.info(" 9. Rentas por país");
            Consola.info("10. Rentas por cliente");
            Consola.info("11. Pagos por tienda");
            Consola.info("12. Pagos por ciudad");
            Consola.info("13. Pagos por país");
            Consola.info("14. Pagos por cliente");
            Consola.info("15. Aging de cuentas por cobrar");
            Consola.info("16. Detalle de cuentas por cobrar");
            Consola.info("17. Películas más rentadas");
            Consola.info("18. Categorías más rentadas");
            Consola.info("19. Ingresos por mes");
            Consola.info("20. Exportar todos los reportes (CSV y JSON)");
            Consola.info(" 0. Volver");
            int opcion;
            try {
                opcion = Consola.leerEntero("Opción: ");
            } catch (IllegalStateException e) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        listadoPorTabla();
                        break;
                    case 2:
                        presentar(servicio.resumenGeneral());
                        break;
                    case 3:
                        presentar(servicio.inventarioPorTienda());
                        break;
                    case 4:
                        presentar(servicio.resumenInventario());
                        break;
                    case 5:
                        presentar(servicio.actoresYPeliculas());
                        break;
                    case 6:
                        presentar(servicio.peliculasDeActor(
                                Consola.leerEntero("Id del actor: ")));
                        break;
                    case 7:
                        presentar(servicio.rentasPorTienda());
                        break;
                    case 8:
                        presentar(servicio.rentasPorCiudad());
                        break;
                    case 9:
                        presentar(servicio.rentasPorPais());
                        break;
                    case 10:
                        presentar(servicio.rentasPorCliente());
                        break;
                    case 11:
                        presentar(servicio.pagosPorTienda());
                        break;
                    case 12:
                        presentar(servicio.pagosPorCiudad());
                        break;
                    case 13:
                        presentar(servicio.pagosPorPais());
                        break;
                    case 14:
                        presentar(servicio.pagosPorCliente());
                        break;
                    case 15:
                        presentar(servicio.agingCartera());
                        break;
                    case 16:
                        presentar(servicio.cuentasPorCobrar());
                        break;
                    case 17:
                        presentar(servicio.peliculasMasRentadas());
                        break;
                    case 18:
                        presentar(servicio.categoriasMasRentadas());
                        break;
                    case 19:
                        presentar(servicio.ingresosPorMes());
                        break;
                    case 20:
                        exportarTodo();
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
            } catch (IOException e) {
                Consola.error("No se pudo exportar: " + e.getMessage());
            }
            if (!salir) {
                Consola.pausar();
            }
        }
    }

    private void listadoPorTabla() throws DataException, IOException {
        for (int i = 0; i < ServicioReportes.TABLAS.length; i++) {
            Consola.info((i + 1) + ". " + ServicioReportes.TABLAS[i][1]);
        }
        int opcion = Consola.leerEntero("Tabla: ");
        if (opcion < 1 || opcion > ServicioReportes.TABLAS.length) {
            Consola.error("Opción no válida.");
            return;
        }
        presentar(servicio.listarTabla(ServicioReportes.TABLAS[opcion - 1][0]));
    }

    private void presentar(Tabla tabla) throws IOException {
        tabla.imprimir();
        if (Consola.confirmar("¿Exportar este reporte a CSV?")) {
            Path archivo = ExportadorCsv.exportar(tabla);
            Consola.exito("Exportado a " + archivo.toAbsolutePath());
        }
        if (Consola.confirmar("¿Exportar este reporte a JSON?")) {
            Path archivo = ExportadorJson.exportar(tabla);
            Consola.exito("Exportado a " + archivo.toAbsolutePath());
        }
    }

    private void exportarTodo() throws DataException, IOException {
        List<Tabla> tablas = new ArrayList<>();
        for (String[] tabla : ServicioReportes.TABLAS) {
            tablas.add(servicio.listarTabla(tabla[0]));
        }
        tablas.add(servicio.resumenGeneral());
        tablas.add(servicio.inventarioPorTienda());
        tablas.add(servicio.resumenInventario());
        tablas.add(servicio.actoresYPeliculas());
        tablas.add(servicio.rentasPorTienda());
        tablas.add(servicio.rentasPorCiudad());
        tablas.add(servicio.rentasPorPais());
        tablas.add(servicio.rentasPorCliente());
        tablas.add(servicio.pagosPorTienda());
        tablas.add(servicio.pagosPorCiudad());
        tablas.add(servicio.pagosPorPais());
        tablas.add(servicio.pagosPorCliente());
        tablas.add(servicio.agingCartera());
        tablas.add(servicio.cuentasPorCobrar());
        tablas.add(servicio.peliculasMasRentadas());
        tablas.add(servicio.categoriasMasRentadas());
        tablas.add(servicio.ingresosPorMes());
        int archivos = 0;
        for (Tabla tabla : tablas) {
            ExportadorCsv.exportar(tabla);
            ExportadorJson.exportar(tabla);
            archivos += 2;
        }
        Consola.exito("Se exportaron " + archivos + " archivos (CSV y JSON) en la carpeta "
                + ExportadorCsv.CARPETA + ".");
    }
}
