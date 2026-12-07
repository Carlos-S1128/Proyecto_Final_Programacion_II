package com.sakila.reports;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Estructura genérica para un reporte tabular: título, encabezados y filas.
 *
 * <p>La usan los reportes para imprimirse en consola y para exportarse a CSV
 * o JSON. Al mantener las filas como arreglos de texto, el mismo reporte se
 * puede mostrar y exportar sin duplicar la lógica.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Tabla {

    private static final int ANCHO_MAXIMO = 38;

    private final String titulo;

    private final String[] encabezados;

    private final List<String[]> filas = new ArrayList<>();

    public Tabla(String titulo, String... encabezados) {
        this.titulo = titulo;
        this.encabezados = encabezados.clone();
    }

    public void agregar(String... valores) {
        if (valores.length != encabezados.length) {
            throw new IllegalArgumentException("La fila tiene " + valores.length
                    + " valores y se esperaban " + encabezados.length + ".");
        }
        filas.add(valores);
    }

    public String getTitulo() {
        return titulo;
    }

    public String[] getEncabezados() {
        return encabezados.clone();
    }

    public List<String[]> getFilas() {
        return filas;
    }

    public int tamanio() {
        return filas.size();
    }

    public void imprimir() {
        imprimir(System.out);
    }

    public void imprimir(PrintStream salida) {
        int columnas = encabezados.length;
        int[] anchos = new int[columnas];
        for (int i = 0; i < columnas; i++) {
            anchos[i] = encabezados[i].length();
        }
        for (String[] fila : filas) {
            for (int i = 0; i < columnas; i++) {
                anchos[i] = Math.max(anchos[i], fila[i].length());
            }
        }
        for (int i = 0; i < columnas; i++) {
            anchos[i] = Math.min(anchos[i], ANCHO_MAXIMO);
        }

        salida.println();
        salida.println("=== " + titulo + " ===");
        salida.println(separador(anchos));
        salida.print("| ");
        for (int i = 0; i < columnas; i++) {
            salida.print(ajustar(encabezados[i], anchos[i]));
            salida.print(i == columnas - 1 ? " |" : " | ");
        }
        salida.println();
        salida.println(separador(anchos));
        for (String[] fila : filas) {
            salida.print("| ");
            for (int i = 0; i < columnas; i++) {
                salida.print(ajustar(fila[i], anchos[i]));
                salida.print(i == columnas - 1 ? " |" : " | ");
            }
            salida.println();
        }
        salida.println(separador(anchos));
        salida.println("Filas: " + filas.size());
    }

    private String separador(int[] anchos) {
        StringBuilder linea = new StringBuilder("+");
        for (int ancho : anchos) {
            for (int i = 0; i < ancho + 2; i++) {
                linea.append('-');
            }
            linea.append('+');
        }
        return linea.toString();
    }

    private String ajustar(String texto, int ancho) {
        String valor = texto == null ? "" : texto;
        if (valor.length() > ancho) {
            valor = valor.substring(0, Math.max(0, ancho - 3)) + "...";
        }
        StringBuilder resultado = new StringBuilder(valor);
        while (resultado.length() < ancho) {
            resultado.append(' ');
        }
        return resultado.toString();
    }

    @Override
    public String toString() {
        return titulo + " (" + filas.size() + " filas)";
    }
}
