package com.sakila.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Métodos genéricos de apoyo para cálculos y colecciones.
 *
 * <p>Aquí se usan los <b>comodines</b> ({@code ?}) que pide el requerimiento:
 * {@code List<? extends Number>} acepta listas de enteros, decimales o
 * cualquier subclase de {@link Number}, mientras que
 * {@code List<? super T>} permite copiar hacia una lista de un tipo padre.
 * Así un mismo método sirve para varias listas sin duplicar código.</p>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @author Carlos Sanchez
 */
public final class Genericos {

    private Genericos() {
    }

    public static BigDecimal sumar(List<? extends Number> valores) {
        BigDecimal total = BigDecimal.ZERO;
        for (Number valor : valores) {
            if (valor != null) {
                total = total.add(new BigDecimal(valor.toString()));
            }
        }
        return total;
    }

    public static double promedio(List<? extends Number> valores) {
        if (valores == null || valores.isEmpty()) {
            return 0.0;
        }
        double suma = 0.0;
        for (Number valor : valores) {
            suma += valor.doubleValue();
        }
        return suma / valores.size();
    }

    public static <T> List<T> copiar(List<? extends T> origen) {
        List<T> copia = new ArrayList<>();
        copia.addAll(origen);
        return copia;
    }

    public static <T> void agregarTodos(List<? super T> destino, List<? extends T> origen) {
        destino.addAll(origen);
    }

    public static <K, V> Map<K, V> indexar(List<? extends V> valores,
            Function<? super V, ? extends K> obtenerClave) {
        Map<K, V> mapa = new java.util.HashMap<>();
        for (V valor : valores) {
            mapa.put(obtenerClave.apply(valor), valor);
        }
        return mapa;
    }

    public static String unir(List<?> valores, String separador) {
        StringBuilder texto = new StringBuilder();
        for (Object valor : valores) {
            if (texto.length() > 0) {
                texto.append(separador);
            }
            texto.append(valor);
        }
        return texto.toString();
    }

    public static boolean vacia(List<?> valores) {
        return valores == null || valores.isEmpty();
    }
}
