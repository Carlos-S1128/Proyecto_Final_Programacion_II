# Manual de usuario — Sistema Sakila

Este manual explica paso a paso cómo usar el sistema de consola.

---

## 1. Antes de empezar

1. Verifique que tiene Java instalado:

   ```bash
   java -version
   ```

   Debe mostrar Java 11 o superior.

2. Compile el proyecto (solo la primera vez o si cambia el código):

   ```bash
   ./build.sh
   ```

3. Ejecute el sistema:

   ```bash
   ./run.sh
   ```

La primera ejecución crea la carpeta `data/` y la base local con los datos de
ejemplo. No es necesario instalar MySQL para la demostración.

---

## 2. Pantalla principal

```
==============================================
  SISTEMA DE RENTA DE PELÍCULAS SAKILA
==============================================
 1. Catálogos (país, ciudad, dirección, idioma, categoría, actor)
 2. Películas y sus actores/categorías
 3. Clientes
 4. Tiendas y empleados
 5. Inventario
 6. Rentas y devoluciones
 7. Pagos y cobranzas
 8. Reportes y estadísticas
 9. Configuración de la base de datos
10. Acerca del proyecto
 0. Salir
Opción:
```

Escriba el número de la opción y presione **ENTER**. En los formularios, los
valores entre corchetes `[...]` son los valores actuales; si presiona ENTER se
conservan. Las fechas se escriben como `aaaa-MM-dd` y las fechas con hora como
`aaaa-MM-dd HH:mm`.

---

## 3. Catálogos (opción 1)

Permite administrar países, ciudades, direcciones, idiomas, categorías y actores.

Cada entidad abre un menú con:

```
1. Listar
2. Buscar (por id o por texto)
3. Crear
4. Editar
5. Eliminar
0. Volver
```

Ejemplo para crear un país:

1. Elija `1. Países`.
2. Elija `3. Crear`.
3. Escriba `República Dominicana`.

Al crear una ciudad o una dirección, el sistema muestra primero los países o
ciudades disponibles con su id, para que sepa qué clave foránea escribir.

Al crear una dirección, el teléfono se valida con la expresión regular
`(\+?\d{1,3}[- ]?)?\d{3}-\d{3}-\d{4}`. Ejemplo válido: `809-555-0101`.

---

## 4. Películas (opción 2)

Opciones:

```
1. Listar todas
2. Buscar por título
3. Ver detalle (actores, categorías e inventario)
4. Crear película
5. Editar película
6. Eliminar película
7. Asignar actor
8. Quitar actor
9. Asignar categoría
10. Quitar categoría
0. Volver
```

### Ver el detalle de una película

Elija `3`, escriba el id (por ejemplo `1`) y el sistema muestra:

- Los datos de la película.
- Sus actores.
- Sus categorías.
- Sus copias en inventario (con tienda y fecha de actualización).

### Asignar un actor

Elija `7`, escriba el id de la película, revise la lista de actores que aparece
y escriba el id del actor. Si el actor ya estaba asignado, el sistema muestra un
error de clave duplicada y no duplica el registro.

Las tablas `film_actor` y `film_category` tienen **clave primaria compuesta**, por
eso se administran desde este menú y no con un CRUD de id simple.

---

## 5. Clientes (opción 3)

Formulario de cliente:

| Campo | Ejemplo | Validación |
|---|---|---|
| Tienda | 1 | debe existir |
| Nombre | Juan | obligatorio |
| Apellido | Pérez | obligatorio |
| Correo | juan.perez@correo.com | formato de correo |
| Dirección | 1 | debe existir |
| Cédula | 015-1234567-8 | `\d{3}-\d{7}-\d{1}` |
| Activo | s/n | — |

La cédula y el correo se validan con expresiones regulares. La fecha de alta se
asigna automáticamente al crear el cliente.

---

## 6. Tiendas y empleados (opción 4)

- **Tiendas:** id del empleado gerente e id de la dirección.
- **Empleados:** nombres, dirección, correo, tienda, estado, usuario y contraseña.

La relación tienda–empleado es circular en la base de datos (la tienda tiene un
gerente y el empleado pertenece a una tienda), por eso el script de datos carga
primero las tablas y luego activa las validaciones de claves foráneas.

---

## 7. Inventario (opción 5)

Permite:

1. Listar todo.
2. Listar las copias de una película.
3. Listar las copias de una tienda.
4. Crear una copia (película + tienda).
5. Editar una copia.
6. Eliminar una copia.

No se puede eliminar una copia que tenga rentas asociadas: el sistema muestra
«No se puede eliminar el registro ... porque tiene datos relacionados».

---

## 8. Rentas y devoluciones (opción 6)

Opciones:

```
1. Rentar y cobrar (transacción)
2. Rentar sin cobrar
3. Devolver y cobrar (transacción)
4. Devolver sin cobrar
5. Listar todas las rentas
6. Listar rentas activas
7. Listar rentas vencidas
8. Historial por cliente
9. Eliminar renta
0. Volver
```

### Rentar y cobrar

1. Elija `1`.
2. Escriba el id del cliente (la lista de clientes se muestra antes).
3. Elija una copia disponible de la lista.
4. Acepte o cambie el id del empleado (por defecto 1).

El sistema:

- verifica que el cliente exista y esté activo;
- verifica que la copia exista y no esté prestada;
- registra la renta;
- registra el pago con la tarifa de la película;
- confirma todo en una sola transacción.

Ejemplo de salida:

```
[OK] Renta 35 registrada y cobrada por 0.99.
```

### Devolver y cobrar

Elija `3`, escriba el id de la renta. Se registra la fecha de devolución, se
calcula el monto según la tarifa de la película y se registra el pago. Si algo
falla, se deshace todo.

### Rentas vencidas

La opción `7` compara los días transcurridos con los días de préstamo de la
película (`rental_duration`) y muestra las rentas activas con atraso.

---

## 9. Pagos (opción 7)

- Listar pagos.
- Registrar un pago manual (cliente, empleado, renta opcional y monto).
- Ver los pagos de un cliente.
- Ver el total cobrado a un cliente.
- Eliminar un pago.

---

## 10. Reportes y estadísticas (opción 8)

Menú de reportes:

| Opción | Reporte | Qué muestra |
|---|---|---|
| 1 | Listado por tabla | Todos los registros de la tabla elegida |
| 2 | Resumen general | Clientes, películas, copias, tiendas, rentas, ingresos y cartera |
| 3 | Inventario por tienda | Copias, películas distintas, valor de reposición y tarifa promedio |
| 4 | Resumen del inventario | Disponibilidad y valor total |
| 5 | Actores y películas | Películas por actor, con títulos y promedio |
| 6 | Películas de un actor | Detalle de un actor |
| 7 | Rentas por tienda | Cantidad, monto facturado y promedio |
| 8 | Rentas por ciudad | Agrupadas por la ciudad del cliente |
| 9 | Rentas por país | Agrupadas por el país del cliente |
| 10 | Rentas por cliente | Cantidad y monto por cliente |
| 11 | Pagos por tienda | Cobranzas por la tienda del empleado |
| 12 | Pagos por ciudad | Cobranzas por ciudad del cliente |
| 13 | Pagos por país | Cobranzas por país del cliente |
| 14 | Pagos por cliente | Total cobrado por cliente |
| 15 | Aging de cuentas por cobrar | Saldo pendiente por rangos: 0-7, 8-30, 31-60, 61-90 y más de 90 días |
| 16 | Detalle de cuentas por cobrar | Renta, cliente, película, tienda, días, esperado, pagado y saldo |
| 17 | Películas más rentadas | Ranking con ingresos |
| 18 | Categorías más rentadas | Ranking con ingresos |
| 19 | Ingresos por mes | Pagos agrupados por mes |
| 20 | Exportar todos los reportes | Genera todos los CSV y JSON |

### Ejemplo de aging

```
=== Aging de cuentas por cobrar ===
+----------------+--------+-----------------+-------------+
| Rango (días)   | Rentas | Saldo pendiente | % del total |
+----------------+--------+-----------------+-------------+
| 0 - 7 días     | 2      | 6.48            | 29.5%       |
| 8 - 30 días    | 3      | 6.97            | 31.8%       |
| 31 - 60 días   | 3      | 8.48            | 38.7%       |
| 61 - 90 días   | 0      | 0.00            | 0.0%        |
| Más de 90 días | 0      | 0.00            | 0.0%        |
| TOTAL          | 8      | 21.93           | 100.0%      |
+----------------+--------+-----------------+-------------+
```

El saldo se calcula como la tarifa de la película menos los pagos registrados
para la renta, nunca menor que cero.

### Exportar

Después de mostrar un reporte, el sistema pregunta:

```
¿Exportar este reporte a CSV? (s/n):
¿Exportar este reporte a JSON? (s/n):
```

Los archivos quedan en `exportaciones/`. Ejemplo:

```
exportaciones/aging_de_cuentas_por_cobrar_20261127_221500.csv
exportaciones/aging_de_cuentas_por_cobrar_20261127_221500.json
```

El CSV se guarda en UTF-8 con BOM para que Excel muestre bien las tildes y la
eñe. El JSON incluye título, fecha de exportación, columnas y filas.

---

## 11. Configuración (opción 9)

```
1. Ver configuración actual
2. Configurar MySQL
3. Volver al modo local (H2)
4. Probar la conexión
0. Volver
```

Al cambiar de motor, el sistema prueba la conexión, guarda
`config/db.properties`, reconecta y reconstruye los controladores. No es
necesario reiniciar el programa.

Si MySQL no está disponible, use el modo local (opción 3) para continuar.

---

## 12. Reiniciar la demostración

La base local es un archivo. Para volver a los datos iniciales:

```bash
rm -rf data
./run.sh
```

También puede borrar solo los archivos de exportación:

```bash
rm -rf exportaciones
```

---

## 13. Problemas frecuentes

| Problema | Causa / solución |
|---|---|
| «No se encontró el driver JDBC» | Falta el JAR en `lib/`; ejecute `./build.sh` desde la raíz |
| «No se pudo conectar a la base de datos» | Revise `config/db.properties` y que MySQL esté encendido |
| «No se puede eliminar ... datos relacionados» | Es una clave foránea; elimine primero los registros hijos |
| Los acentos se ven raros | Use UTF-8 en la terminal; el CSV ya incluye BOM |
| La base local quedó en mal estado | Borre `data/` y vuelva a ejecutar |
| El JAR no encuentra `config/db.properties` | Ejecútelo desde la carpeta que contiene `config/` |
