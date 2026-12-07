package com.sakila.reports;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

/**
 * Exporta una {@link Tabla} a un archivo JSON.
 *
 * <p>El JSON se arma a mano con {@link StringBuilder} para no depender de
 * librerías externas. Se genera un objeto con el título del reporte, la fecha
 * de exportación, los nombres de las columnas y un arreglo de filas; cada fila
 * es un objeto cuyas propiedades son los encabezados.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class ExportadorJson {

    public static final String CARPETA = "exportaciones";

    private ExportadorJson() {
    }

    public static String convertir(Tabla tabla) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"reporte\": ").append(texto(tabla.getTitulo())).append(",\n");
        json.append("  \"fechaExportacion\": ")
                .append(texto(LocalDateTime.now().toString())).append(",\n");
        json.append("  \"columnas\": [");
        String[] encabezados = tabla.getEncabezados();
        for (int i = 0; i < encabezados.length; i++) {
            if (i > 0) {
                json.append(", ");
            }
            json.append(texto(encabezados[i]));
        }
        json.append("],\n");
        json.append("  \"filas\": [\n");
        for (int f = 0; f < tabla.getFilas().size(); f++) {
            String[] fila = tabla.getFilas().get(f);
            json.append("    {");
            for (int i = 0; i < fila.length; i++) {
                if (i > 0) {
                    json.append(", ");
                }
                json.append(texto(encabezados[i])).append(": ").append(texto(fila[i]));
            }
            json.append('}');
            json.append(f == tabla.getFilas().size() - 1 ? "\n" : ",\n");
        }
        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    public static Path exportar(Tabla tabla) throws IOException {
        Path carpeta = Paths.get(CARPETA);
        Files.createDirectories(carpeta);
        String nombre = ExportadorCsv.nombreArchivo(tabla.getTitulo(), "json");
        Path destino = carpeta.resolve(nombre);
        try (Writer escritor = Files.newBufferedWriter(destino, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            escritor.write(convertir(tabla));
        }
        return destino;
    }

    private static String texto(String valor) {
        String texto = valor == null ? "" : valor;
        StringBuilder resultado = new StringBuilder("\"");
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            switch (c) {
                case '"':
                    resultado.append("\\\"");
                    break;
                case '\\':
                    resultado.append("\\\\");
                    break;
                case '\n':
                    resultado.append("\\n");
                    break;
                case '\r':
                    resultado.append("\\r");
                    break;
                case '\t':
                    resultado.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        resultado.append(String.format("\\u%04x", (int) c));
                    } else {
                        resultado.append(c);
                    }
                    break;
            }
        }
        return resultado.append('"').toString();
    }
}
