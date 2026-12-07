package com.sakila.data;

import com.sakila.models.ModeloBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Clase padre abstracta e híbrida de todos los repositorios (contextos) de
 * datos. Contiene métodos concretos que el hijo <b>no puede sobrescribir</b>
 * ({@code final}) y métodos abstractos que cada hijo debe implementar.
 *
 * <p>Se aplica el patrón de diseño <b>Template Method</b>: esta clase define
 * el esqueleto de las operaciones CRUD (armar el SQL, preparar los
 * parámetros, ejecutar y traducir los errores) y delega en las clases hijas
 * los detalles propios de cada tabla (nombre, columnas, mapeo de filas).</p>
 *
 * <p>Reglas que se respetan en esta clase:</p>
 * <ul>
 *   <li><b>Clave primaria:</b> si es autoincrementable se omite del INSERT y
 *       se recupera con {@code getGeneratedKeys()}; si es compuesta se
 *       incluye completa y se usa en el WHERE del UPDATE y DELETE.</li>
 *   <li><b>Claves foráneas:</b> las restricciones de la base de datos se
 *       conservan y sus errores se traducen a mensajes entendibles.</li>
 *   <li><b>Inyección SQL:</b> los valores siempre viajan como parámetros
 *       ({@code ?}) y los nombres de columna se validan con una expresión
 *       regular antes de armar el SQL.</li>
 * </ul>
 *
 * <p>Copyright (c) 2026 Carlos Sanchez. Todos los derechos reservados.</p>
 *
 * @param <T> modelo de la tabla que administra este contexto
 * @author Carlos Sanchez
 */
public abstract class DataContext<T extends ModeloBase> implements iDatapost<T> {

    /** Patrón para validar nombres de tabla y de columna. */
    private static final Pattern IDENTIFICADOR = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    /** Conexión activa que comparten todos los contextos. */
    protected final Connection conexion;

    /**
     * Crea el contexto con una conexión abierta.
     *
     * @param conexion conexión JDBC activa
     * @throws IllegalArgumentException si la conexión es nula
     */
    protected DataContext(Connection conexion) {
        if (conexion == null) {
            throw new IllegalArgumentException("La conexión no puede ser nula.");
        }
        this.conexion = conexion;
    }

    /**
     * Devuelve el nombre físico de la tabla en la base de datos.
     *
     * @return nombre de la tabla
     */
    protected abstract String tabla();

    /**
     * Devuelve las columnas que forman la clave primaria.
     *
     * @return arreglo con los nombres de las columnas de la clave
     */
    protected abstract String[] claves();

    /**
     * Indica si la clave primaria es un entero autoincrementable generado
     * por la base de datos.
     *
     * @return {@code true} si el motor genera el identificador
     */
    protected abstract boolean claveAutoincremental();

    /**
     * Devuelve las columnas que se incluyen en el INSERT. Cuando la clave es
     * autoincrementable no debe incluirse; cuando es compuesta sí se incluye.
     *
     * @return arreglo con las columnas insertables
     */
    protected abstract String[] columnas();

    /**
     * Convierte la entidad en un mapa {@code columna -> valor} para los
     * INSERT y UPDATE.
     *
     * @param entidad objeto con los datos
     * @return mapa ordenado con los valores de las columnas
     */
    protected abstract Map<String, Object> valores(T entidad);

    /**
     * Construye una entidad a partir de la fila actual del ResultSet.
     *
     * @param rs ResultSet posicionado en la fila
     * @return la entidad con todos sus campos
     * @throws SQLException si falla la lectura de alguna columna
     */
    protected abstract T mapear(ResultSet rs) throws SQLException;

    /**
     * Escribe en la entidad el identificador generado por la base de datos.
     *
     * @param entidad entidad recién insertada
     * @param id identificador generado
     */
    protected abstract void asignarIdGenerado(T entidad, int id);

    /**
     * Valida las reglas de negocio y los datos obligatorios antes de guardar.
     * Las clases hijas pueden sobrescribirlo.
     *
     * @param entidad entidad a validar
     * @throws DataException si algún dato no es válido
     */
    protected void validar(T entidad) throws DataException {
        if (entidad == null) {
            throw new DataException("La entidad de la tabla " + tabla() + " no puede ser nula.");
        }
    }

    /**
     * Inserta un registro nuevo.
     *
     * @param entidad datos a guardar
     * @return la entidad con su identificador generado
     * @throws DataException si la validación o el INSERT fallan
     */
    @Override
    public final T post(T entidad) throws DataException {
        validar(entidad);
        Map<String, Object> datos = valores(entidad);
        String[] columnas = columnas();
        StringBuilder sql = new StringBuilder("INSERT INTO ")
                .append(tabla()).append(" (")
                .append(String.join(", ", columnas))
                .append(") VALUES (");
        for (int i = 0; i < columnas.length; i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append('?');
        }
        sql.append(')');

        try (PreparedStatement ps = conexion.prepareStatement(sql.toString(),
                Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < columnas.length; i++) {
                asignarParametro(ps, i + 1, datos.get(columnas[i]));
            }
            ps.executeUpdate();
            if (claveAutoincremental()) {
                try (ResultSet generadas = ps.getGeneratedKeys()) {
                    if (generadas.next()) {
                        asignarIdGenerado(entidad, generadas.getInt(1));
                    }
                }
            }
            return entidad;
        } catch (SQLException e) {
            throw traducir(e, "insertar");
        }
    }

    /**
     * Actualiza un registro existente usando su clave primaria.
     *
     * @param entidad datos nuevos
     * @return la entidad actualizada
     * @throws DataException si el registro no existe o el UPDATE falla
     */
    @Override
    public final T put(T entidad) throws DataException {
        validar(entidad);
        Map<String, Object> datos = valores(entidad);
        List<String> actualizables = new ArrayList<>();
        for (String columna : columnas()) {
            if (!esClave(columna)) {
                actualizables.add(columna);
            }
        }
        if (actualizables.isEmpty()) {
            throw new DataException("La tabla " + tabla() + " no tiene columnas actualizables.");
        }

        StringBuilder sql = new StringBuilder("UPDATE ").append(tabla()).append(" SET ");
        for (int i = 0; i < actualizables.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append(actualizables.get(i)).append(" = ?");
        }
        sql.append(" WHERE ").append(condicionClaves());

        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            int indice = 1;
            for (String columna : actualizables) {
                asignarParametro(ps, indice++, datos.get(columna));
            }
            for (String clave : claves()) {
                asignarParametro(ps, indice++, datos.get(clave));
            }
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DataException("No existe el registro de " + tabla()
                        + " con la clave indicada; no se actualizó nada.");
            }
            return entidad;
        } catch (SQLException e) {
            throw traducir(e, "actualizar");
        }
    }

    /**
     * Busca un registro por su clave primaria simple.
     *
     * @param id valor de la clave
     * @return el registro o {@code null}
     * @throws DataException si la tabla usa clave compuesta o falla la consulta
     */
    @Override
    public final T get(int id) throws DataException {
        if (claves().length != 1) {
            throw new DataException("La tabla " + tabla() + " usa clave compuesta; "
                    + "utilice get(Map) con los valores de sus claves.");
        }
        Map<String, Object> clave = new LinkedHashMap<>();
        clave.put(claves()[0], id);
        return get(clave);
    }

    /**
     * Busca un registro por una clave formada por uno o varios valores.
     *
     * @param clave mapa columna -> valor de la clave
     * @return el registro o {@code null} si no existe
     * @throws DataException si la clave está vacía o falla la consulta
     */
    public final T get(Map<String, Object> clave) throws DataException {
        if (clave == null || clave.isEmpty()) {
            throw new DataException("Debe indicar la clave para buscar en " + tabla() + ".");
        }
        StringBuilder sql = new StringBuilder("SELECT * FROM ").append(tabla())
                .append(" WHERE ").append(condicionColumnas(clave.keySet()));
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            int indice = 1;
            for (Object valor : clave.values()) {
                asignarParametro(ps, indice++, valor);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw traducir(e, "consultar");
        }
    }

    /**
     * Devuelve todos los registros ordenados por la clave primaria.
     *
     * @return lista de registros
     * @throws DataException si falla la consulta
     */
    @Override
    public final List<T> get() throws DataException {
        String sql = "SELECT * FROM " + tabla() + " ORDER BY " + String.join(", ", claves());
        return consultar(sql, new Object[0]);
    }

    /**
     * Sobrecarga de {@code get} que busca por una columna y un valor.
     *
     * @param columna nombre de la columna (se valida)
     * @param valor valor buscado
     * @return lista de coincidencias
     * @throws DataException si la columna no es válida o falla la consulta
     */
    public final List<T> get(String columna, Object valor) throws DataException {
        validarIdentificador(columna);
        String sql = "SELECT * FROM " + tabla() + " WHERE " + columna + " = ? ORDER BY "
                + String.join(", ", claves());
        return consultar(sql, new Object[]{valor});
    }

    /**
     * Sobrecarga de {@code get} que realiza una búsqueda de texto con
     * {@code LIKE} sobre varias columnas.
     *
     * @param texto texto a buscar (se le agregan comodines)
     * @param columnas columnas de texto donde buscar
     * @return lista de coincidencias
     * @throws DataException si alguna columna no es válida o falla la consulta
     */
    public final List<T> buscar(String texto, String... columnas) throws DataException {
        if (texto == null || texto.trim().isEmpty() || columnas.length == 0) {
            return get();
        }
        for (String columna : columnas) {
            validarIdentificador(columna);
        }
        StringBuilder sql = new StringBuilder("SELECT * FROM ").append(tabla()).append(" WHERE ");
        for (int i = 0; i < columnas.length; i++) {
            if (i > 0) {
                sql.append(" OR ");
            }
            sql.append(columnas[i]).append(" LIKE ?");
        }
        sql.append(" ORDER BY ").append(String.join(", ", claves()));
        Object[] parametros = new Object[columnas.length];
        for (int i = 0; i < columnas.length; i++) {
            parametros[i] = "%" + texto.trim() + "%";
        }
        return consultar(sql.toString(), parametros);
    }

    /**
     * Elimina un registro por su clave primaria simple.
     *
     * @param id valor de la clave
     * @return {@code true} si se eliminó
     * @throws DataException si la tabla usa clave compuesta, tiene datos
     *         relacionados o falla la conexión
     */
    @Override
    public final boolean delete(int id) throws DataException {
        if (claves().length != 1) {
            throw new DataException("La tabla " + tabla() + " usa clave compuesta; "
                    + "utilice delete(Map) con los valores de sus claves.");
        }
        Map<String, Object> clave = new LinkedHashMap<>();
        clave.put(claves()[0], id);
        return delete(clave);
    }

    /**
     * Elimina un registro usando una clave compuesta o simple.
     *
     * @param clave mapa columna -> valor de la clave
     * @return {@code true} si se eliminó
     * @throws DataException si la clave está vacía, hay datos relacionados
     *         o falla la conexión
     */
    public final boolean delete(Map<String, Object> clave) throws DataException {
        if (clave == null || clave.isEmpty()) {
            throw new DataException("Debe indicar la clave para eliminar de " + tabla() + ".");
        }
        String sql = "DELETE FROM " + tabla() + " WHERE " + condicionColumnas(clave.keySet());
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            int indice = 1;
            for (Object valor : clave.values()) {
                asignarParametro(ps, indice++, valor);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw traducir(e, "eliminar");
        }
    }

    /**
     * Cuenta los registros de la tabla.
     *
     * @return total de registros
     * @throws DataException si falla la consulta
     */
    public final long contar() throws DataException {
        String sql = "SELECT COUNT(*) FROM " + tabla();
        try (PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw traducir(e, "contar");
        }
    }

    /**
     * Devuelve la conexión que usa este contexto. Se necesita para manejar
     * transacciones que afectan a más de una tabla (por ejemplo, renta + pago).
     *
     * @return conexión JDBC compartida
     */
    public final Connection getConexion() {
        return conexion;
    }

    /**
     * Indica si existe un registro con la clave indicada.
     *
     * @param id valor de la clave
     * @return {@code true} si existe
     * @throws DataException si falla la consulta
     */
    public final boolean existe(int id) throws DataException {
        return get(id) != null;
    }

    /**
     * Lanza una excepción si un texto obligatorio está vacío.
     *
     * @param valor texto a revisar
     * @param campo nombre del campo para el mensaje
     * @throws DataException si el texto es nulo o está en blanco
     */
    protected static void requeridoTexto(String valor, String campo) throws DataException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DataException("El campo '" + campo + "' es obligatorio.");
        }
    }

    /**
     * Lanza una excepción si un número identificador no es positivo.
     *
     * @param valor número a revisar
     * @param campo nombre del campo para el mensaje
     * @throws DataException si el valor es nulo o menor o igual a cero
     */
    protected static void requeridoPositivo(Integer valor, String campo) throws DataException {
        if (valor == null || valor <= 0) {
            throw new DataException("El campo '" + campo + "' debe ser mayor que cero.");
        }
    }

    /**
     * Ejecuta una consulta SELECT que devuelve filas de la tabla.
     *
     * @param sql sentencia SQL con parámetros
     * @param parametros valores de los parámetros
     * @return lista de entidades mapeadas
     * @throws DataException si falla la consulta
     */
    private List<T> consultar(String sql, Object[] parametros) throws DataException {
        List<T> lista = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                asignarParametro(ps, i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw traducir(e, "consultar");
        }
    }

    /**
     * Arma la condición {@code col = ? AND ...} para un conjunto de columnas.
     *
     * @param columnas nombres de las columnas
     * @return fragmento SQL
     * @throws DataException si alguna columna no es válida
     */
    private String condicionColumnas(Iterable<String> columnas) throws DataException {
        StringBuilder condicion = new StringBuilder();
        for (String columna : columnas) {
            validarIdentificador(columna);
            if (condicion.length() > 0) {
                condicion.append(" AND ");
            }
            condicion.append(columna).append(" = ?");
        }
        return condicion.toString();
    }

    /**
     * Arma la condición de la clave primaria para el UPDATE y DELETE.
     *
     * @return fragmento SQL con las columnas de la clave
     * @throws DataException si la clave está mal definida
     */
    private String condicionClaves() throws DataException {
        List<String> lista = new ArrayList<>();
        for (String clave : claves()) {
            lista.add(clave);
        }
        return condicionColumnas(lista);
    }

    /**
     * Indica si una columna pertenece a la clave primaria.
     *
     * @param columna nombre de la columna
     * @return {@code true} si es parte de la clave
     */
    private boolean esClave(String columna) {
        for (String clave : claves()) {
            if (clave.equalsIgnoreCase(columna)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Asigna un valor a un parámetro del PreparedStatement, aceptando nulos.
     *
     * @param ps sentencia preparada
     * @param indice posición del parámetro (inicia en 1)
     * @param valor valor a asignar
     * @throws SQLException si el driver rechaza el valor
     */
    private static void asignarParametro(PreparedStatement ps, int indice, Object valor)
            throws SQLException {
        if (valor == null) {
            ps.setObject(indice, null);
        } else {
            ps.setObject(indice, valor);
        }
    }

    /**
     * Valida que un nombre de tabla o columna solo contenga letras, números
     * y guiones bajos. Evita inyección SQL en los nombres dinámicos.
     *
     * @param identificador nombre a validar
     * @throws DataException si el nombre no es válido
     */
    protected static void validarIdentificador(String identificador) throws DataException {
        if (identificador == null || !IDENTIFICADOR.matcher(identificador).matches()) {
            throw new DataException("Nombre de columna no válido: " + identificador);
        }
    }

    /**
     * Traduce un error de JDBC a un mensaje entendible para el usuario.
     *
     * @param e excepción original
     * @param accion operación que se estaba realizando
     * @return excepción de datos con el mensaje traducido
     */
    private DataException traducir(SQLException e, String accion) {
        String estado = e.getSQLState() == null ? "" : e.getSQLState();
        boolean integridad = e instanceof SQLIntegrityConstraintViolationException
                || estado.startsWith("23");
        String mensaje;
        if (integridad) {
            if ("eliminar".equals(accion)) {
                mensaje = "No se puede eliminar el registro de " + tabla()
                        + " porque tiene datos relacionados (clave foránea).";
            } else {
                mensaje = "No se pudo " + accion + " en " + tabla()
                        + ": se viola una regla de integridad (clave duplicada, "
                        + "dato obligatorio o referencia inexistente).";
            }
        } else {
            mensaje = "Error al " + accion + " en la tabla " + tabla() + ": " + e.getMessage();
        }
        return new DataException(mensaje, e);
    }

}
