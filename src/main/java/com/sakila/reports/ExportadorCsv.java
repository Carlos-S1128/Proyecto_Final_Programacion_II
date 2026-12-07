package com.sakila.reports;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Exporta una {@link Tabla} a un archivo CSV.
 *
 * <p>El archivo se escribe en UTF-8 con marca BOM para que Excel reconozca las
 * tildes y la eñe. Los valores que contienen comas, comillas o saltos de línea
 * se encierran entre comillas y las comillas internas se duplican, según el
 * estándar RFC 4180.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class ExportadorCsv {

    public static final String CARPETA = "exportaciones";

    private static final DateTimeFormatter SELLO =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ExportadorCsv() {
    }

    public static String convertir(Tabla tabla) {
        StringBuilder csv = new StringBuilder();
        String[] encabezados = tabla.getEncabezados();
        for (int i = 0; i < encabezados.length; i++) {
            if (i > 0) {
                csv.append(',');
            }
            csv.append(escapar(encabezados[i]));
        }
        csv.append("\r\n");
        for (String[] fila : tabla.getFilas()) {
            for (int i = 0; i < fila.length; i++) {
                if (i > 0) {
                    csv.append(',');
                }
                csv.append(escapar(fila[i]));
            }
            csv.append("\r\n");
        }
        return csv.toString();
    }

    public static Path exportar(Tabla tabla) throws IOException {
        Path carpeta = Paths.get(CARPETA);
        Files.createDirectories(carpeta);
        String nombre = nombreArchivo(tabla.getTitulo(), "csv");
        Path destino = carpeta.resolve(nombre);
        try (Writer escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            escritor.write('\uFEFF');
            escritor.write(convertir(tabla));
        }
        return destino;
    }

    private static String escapar(String valor) {
        String texto = valor == null ? "" : valor;
        boolean necesitaComillas = texto.indexOf(',') >= 0
                || texto.indexOf('"') >= 0
                || texto.indexOf('\n') >= 0
                || texto.indexOf('\r') >= 0;
        if (!necesitaComillas) {
            return texto;
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    public static String nombreArchivo(String titulo, String extension) {
        String sinAcentos = Normalizer.normalize(titulo, Normalizer.Form.NFD)
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
        String base = sinAcentos.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (base.isEmpty()) {
            base = "reporte";
        }
        return base + "_" + LocalDateTime.now().format(SELLO) + "." + extension;
    }
}
