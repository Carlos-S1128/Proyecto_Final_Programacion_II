# Proyecto Final — ORM Data Manager de Sakila

**Universidad Autónoma de Santo Domingo (UASD)**  
**Facultad de Ciencias — Escuela de Informática**  
**INF514: Programación II (Java Programming)**  
**Caso:** ORM Data Manager de `mysql.sakila`  
**Autor:** Carlos Sanchez  
**Versión:** 1.0 — 2026

---

## 1. Descripción

Aplicación de consola en Java que implementa un **ORM (Object Relational Mapping)**
para la base de datos **Sakila** (renta de películas), siguiendo el patrón **MVC**.
Incluye:

- CRUD completo para las 15 tablas del negocio.
- Manejo de claves primarias autoincrementales y **claves primarias compuestas**.
- Respeto de las **claves foráneas** mediante restricciones de la base de datos y
  mensajes de error entendibles.
- Rentas y devoluciones con **transacciones** (renta + pago en una sola operación).
- Reportes y estadísticas con `HashMap`, `ArrayList` y genéricos comodín.
- Exportación de cualquier reporte a **CSV** y **JSON**.
- Validación de fechas, cédulas, SSN, teléfonos y correos con **expresiones regulares**.
- Documentación **Javadoc**, diagramas **UML** y manual de usuario.

El sistema funciona con **MySQL** (motor objetivo del requerimiento) y también con
**H2 en modo MySQL** para poder demostrarlo sin instalar un servidor. Ambos usan
el mismo código JDBC y el mismo esquema.

---

## 2. Inicio rápido

### Requisitos

- **JDK 11 o superior** (probado con JDK 26). No se necesita Maven ni Gradle.
- Los drivers ya están incluidos en `lib/`:
  - `h2-2.3.232.jar` (modo local de demostración)
  - `mysql-connector-j-9.1.0.jar` (MySQL)

### Compilar y ejecutar

```bash
cd "Proyecto Final Programacion II"
chmod +x build.sh run.sh test.sh
./build.sh          # compila y genera dist/sakila.jar y dist/sakila-completo.jar
./run.sh            # ejecuta desde las clases compiladas
```

También se puede ejecutar el JAR completo:

```bash
java -jar dist/sakila-completo.jar
```

> **Importante:** la configuración (`config/db.properties`) y la base local
> (`data/`) se buscan **relativas a la carpeta desde donde se ejecuta** el programa.
> Ejecute los comandos desde la raíz del proyecto.

La primera vez se crea automáticamente `data/sakila.mv.db` con los datos de ejemplo.
Para reiniciar la demostración, borre la carpeta `data/` y vuelva a ejecutar.

### Pruebas automáticas

```bash
./test.sh
```

Ejecuta **63 comprobaciones** sobre una base H2 en memoria: conteos, CRUD, claves
foráneas, claves compuestas, validaciones, rentas, transacciones, reportes y exportación.

---

## 3. Modo local (H2) y modo MySQL

### 3.1 Modo local por defecto (recomendado para la demostración)

`config/db.properties` se crea con estos valores:

```properties
db.motor=h2
db.url=jdbc:h2:file:./data/sakila;MODE=MySQL;DATABASE_TO_LOWER=TRUE
db.usuario=sa
db.clave=
db.driver=org.h2.Driver
db.inicializar=true
db.script=db/h2_sakila.sql
```

H2 se ejecuta **en modo de compatibilidad MySQL**, por lo que el SQL y los tipos
de datos son los mismos que en MySQL. No hay que instalar nada.

### 3.2 MySQL

1. Importe el esquema y los datos:

   ```bash
   mysql -u root -p < db/mysql_sakila.sql
   ```

   El script crea la base `sakila`, las 15 tablas, las claves foráneas y los datos
   de ejemplo. Incluye la columna `documento` en `customer` para la validación de
   cédula (una extensión del esquema original de Sakila).

2. Abra el sistema, entre a **9. Configuración de la base de datos → 2. Configurar MySQL**
   y escriba servidor, puerto, base, usuario y contraseña. El sistema prueba la
   conexión antes de guardarla y reconstruye los controladores.

   También puede editar `config/db.properties`:

   ```properties
   db.motor=mysql
   db.url=jdbc:mysql://localhost:3306/sakila?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
   db.usuario=root
   db.clave=SU_CLAVE
   db.driver=com.mysql.cj.jdbc.Driver
   db.inicializar=true
   db.script=db/mysql_sakila.sql
   ```

3. Si ya tiene la base oficial de Sakila, solo agregue la columna que usa el
   proyecto para la cédula:

   ```sql
   ALTER TABLE sakila.customer
       ADD COLUMN documento VARCHAR(13) NULL UNIQUE;
   ```

### 3.3 Datos de ejemplo incluidos

| Tabla | Filas | Tabla | Filas |
|---|---:|---|---:|
| country | 20 | customer | 14 |
| city | 30 | inventory | 45 |
| address | 18 | rental | 34 |
| language | 6 | payment | 28 |
| category | 16 | store | 2 |
| actor | 20 | staff | 2 |
| film | 24 | film_actor | 47 |
| film_category | 36 | | |

Hay rentas devueltas, rentas activas y rentas con pago parcial para que el
reporte de **aging de cuentas por cobrar** muestre información real.

> La tabla `film_text` de Sakila no se incluye porque es una tabla auxiliar de
> búsqueda de texto completo y no participa en el negocio de renta. Las 15
> tablas implementadas cubren todo el modelo relacional del caso.

---

## 4. Arquitectura

```
com.sakila
├── App.java                 Punto de entrada
├── data/                    Capa de persistencia (ORM)
│   ├── iDatapost.java       Interface CRUD genérica
│   ├── DataContext.java     Padre abstracto con CRUD final (Template Method)
│   ├── *Context.java        15 contextos concretos y finales
│   ├── Conexion.java        Singleton de conexión JDBC
│   ├── Configuracion.java   Lectura/escritura de db.properties
│   ├── InicializadorBD.java Creación automática de la base local
│   ├── ScriptSql.java       Ejecutor de scripts SQL
│   └── DataException.java   Excepción propia de datos
├── models/                  Modelos (POJO) + ModeloBase
├── controlers/              Controladores MVC + ControladorBase
├── reports/                 ServicioReportes, Tabla y exportadores CSV/JSON
├── util/                    Consola, Validador (regex), Genericos (comodines)
└── vista/                   Menús de consola y formularios
```

### Diagramas UML

![Diagrama de clases del modelo](docs/img/uml_modelos.png)

- [Diagrama de clases y relaciones](docs/uml/uml_modelos.puml)
- [Diagrama de arquitectura MVC y jerarquía de datos](docs/img/uml_arquitectura.png)
  ([fuente PlantUML](docs/uml/uml_arquitectura.puml))

### Patrones usados

| Patrón | Dónde | Para qué |
|---|---|---|
| **MVC** | `models`, `controlers`, `vista` | Separar datos, lógica y presentación |
| **Template Method** | `DataContext` | El padre define el CRUD; los hijos solo mapean columnas |
| **DAO / Repository** | `*Context` | Encapsular el acceso JDBC por tabla |
| **Singleton** | `Conexion` | Una sola conexión compartida |
| **Factory Method** | `Formularios` | Crear formularios de cada entidad |
| **Front Controller** | `MenuPrincipal` | Coordinar los módulos de la consola |

---

## 5. Cómo se cumple cada requerimiento

| # | Requerimiento | Implementación |
|---|---|---|
| 1 | Interface CRUD `iDatapost` | [`data/iDatapost.java`](src/main/java/com/sakila/data/iDatapost.java): `post`, `put`, `get`, `get(int)`, `delete` |
| 2 | Padre abstracto híbrido `DataContext` | [`data/DataContext.java`](src/main/java/com/sakila/data/DataContext.java). Los métodos CRUD son **`final`**: ningún hijo puede sobrescribirlos. Los hijos implementan `tabla()`, `claves()`, `columnas()`, `valores()`, `mapear()`, `asignarIdGenerado()` y `validar()` |
| 2a | `Put` (UPDATE) | `DataContext.put` + `*Context.put` heredado |
| 2b | `Get` con sobrecargas | `get()`, `get(int)`, `get(Map)`, `get(String, Object)`, `buscar(String, String...)` |
| 2c | `Post` (INSERT) | `DataContext.post` con `getGeneratedKeys()` |
| 2d | `Delete` | `delete(int)` y `delete(Map)` con traducción de errores de FK |
| 2e | PK autoincremento y FK | INSERT omite el id y lo recupera; las claves compuestas se incluyen completas. Las FK las valida el motor y se traducen a mensajes claros |
| 2f | Hijos concretos y finales | 15 clases `public final class XxxContext extends DataContext<Xxx>` |
| 3 | Controladores MVC con `List` | [`controlers/`](src/main/java/com/sakila/controlers): `ControladorBase<T>` + 15 controladores; cada uno mantiene `List<T>` y `HashMap<Integer,T>` |
| 3a | Gestión de inventario | `InventoryController`, `MenuInventario` |
| 3b | Gestión de rentas | `RentalController`, `MenuRentas` (incluye transacciones) |
| 3c | Gestión de film | `FilmController`, `MenuPeliculas` (actores y categorías) |
| 4 | Interfaz de consola | [`vista/`](src/main/java/com/sakila/vista): menús, `MenuCrud` genérico y formularios |
| 4a | CRUD por objeto y enlaces | CRUD para las 15 tablas; los enlaces `film_actor` y `film_category` se gestionan desde el menú de películas |
| 5 | Reportes y estadísticas | [`reports/ServicioReportes.java`](src/main/java/com/sakila/reports/ServicioReportes.java) |
| 5a | Listado por tabla + CSV/JSON | `listarTabla(String)` + `ExportadorCsv` / `ExportadorJson` (menú 8, opción 1 y 20) |
| 5b | Total, promedio, aging | Reportes de resumen, aging y detalle de cartera |
| 5i | Películas en inventario | `inventarioPorTienda()`, `resumenInventario()` |
| 5ii | Actores y películas | `actoresYPeliculas()`, `peliculasDeActor(int)` |
| 5iii | Rentas por tienda/ciudad/país/cliente | `rentasPorTienda()`, `rentasPorCiudad()`, `rentasPorPais()`, `rentasPorCliente()` |
| 5iv | Pagos por tienda/ciudad/país/cliente | `pagosPorTienda()`, `pagosPorCiudad()`, `pagosPorPais()`, `pagosPorCliente()` |
| 5v | Otras métricas | `peliculasMasRentadas()`, `categoriasMasRentadas()`, `ingresosPorMes()`, `resumenGeneral()` |
| 6a | UML de clases y jerarquía | `docs/uml/*.puml` y `docs/img/*.png` |
| 6b | Paquete `com.sakila` | `data`, `controlers`, `models`, `reports`, `util`, `vista` |
| 6c | Derecho de autor y Javadoc | Encabezado con copyright en cada clase y Javadoc en las clases y en los métodos principales; HTML generado en [`docs/javadoc`](docs/javadoc/index.html) |
| 6d | HashMap, ArrayList y colecciones | Controladores (`List`, `HashMap`), reportes (`HashMap`, `HashSet`, `ArrayList`) |
| 6e | Expresiones regulares | [`util/Validador.java`](src/main/java/com/sakila/util/Validador.java): fecha, cédula, SSN, teléfono y correo; se aplican en `AddressContext`, `CustomerContext` y formularios |
| 6f | Comodines `<?>` | `Genericos.sumar(List<? extends Number>)`, `copiar(List<? extends T>)`, `agregarTodos(List<? super T>, List<? extends T>)`, `tablaDe(List<? extends ModeloBase>)` |
| 7 | JAR con componentes y documentación | `dist/sakila.jar`, `dist/sakila-completo.jar`, `dist/` con `lib`, `config`, `db` y `docs`; también `ProyectoFinal_Sakila.zip` |

---

## 6. Guía rápida de la consola

| Opción | Módulo |
|---|---|
| 1 | Catálogos: países, ciudades, direcciones, idiomas, categorías y actores |
| 2 | Películas: CRUD, detalle, asignar/quitar actores y categorías |
| 3 | Clientes |
| 4 | Tiendas y empleados |
| 5 | Inventario |
| 6 | Rentas y devoluciones |
| 7 | Pagos y cobranzas |
| 8 | Reportes y estadísticas |
| 9 | Configuración de la base de datos |
| 10 | Acerca del proyecto |

### Demostración sugerida al profesor

1. **2 → 3 → 1**: ver el detalle de una película con actores, categorías y copias.
2. **6 → 1**: rentar y cobrar. El sistema muestra clientes y copias disponibles,
   valida que la copia no esté prestada y registra renta + pago en una transacción.
3. **6 → 3**: devolver y cobrar; la copia vuelve a estar disponible.
4. **8 → 15**: aging de cuentas por cobrar por rangos de días.
5. **8 → 16**: detalle de cada cuenta por cobrar (esperado, pagado, saldo).
6. **8 → 7 a 14**: rentas y pagos por tienda, ciudad, país y cliente.
7. **8 → 5**: actores y películas en las que participan.
8. **8 → 1**: listado de cualquier tabla y exportación a CSV/JSON.
9. **8 → 20**: exportar todos los reportes a `exportaciones/`.
10. **9**: mostrar cómo se cambia entre H2 local y MySQL.

Las exportaciones se guardan en `exportaciones/` con nombres como
`rentas_por_tienda_20261127_221500.csv` y `.json`.

---

## 7. Decisiones de diseño

### ¿Por qué H2 además de MySQL?

El requerimiento pide MySQL y el proyecto lo soporta con `mysql-connector-j`.
Para la demostración en cualquier computadora (sin servidor instalado) se incluye
H2 en **modo MySQL**, que acepta el mismo SQL. La configuración permite cambiar
de motor sin recompilar.

### ¿Cómo se evita que un hijo cambie el CRUD?

Los métodos `post`, `put`, `get`, `delete`, `contar` y `existe` de `DataContext`
están declarados `final`. Las clases hijas solo implementan los métodos
`protected abstract` de mapeo y validación.

### ¿Cómo se respetan las claves?

- **Autoincremento:** el INSERT no incluye la columna del id y usa
  `Statement.RETURN_GENERATED_KEYS` para recuperarlo y asignarlo al objeto.
- **Clave compuesta:** `FilmActorContext` y `FilmCategoryContext` devuelven dos
  columnas en `claves()`; el UPDATE y DELETE arman el `WHERE` con las dos.
- **Claves foráneas:** los errores de integridad de JDBC (`SQLState 23xxx`) se
  convierten en mensajes como «No se puede eliminar el registro porque tiene datos
  relacionados».
- **Reglas de negocio:** los contextos validan campos obligatorios, teléfonos,
  cédulas, correos, tarifas y fechas; el controlador de rentas valida que la copia
  esté disponible y que el cliente esté activo.

### Transacciones

`RentalController.rentarYCobrar` y `devolverYCobrar` desactivan el autocommit,
ejecutan la renta (o devolución) y el pago, hacen `commit` y, si algo falla,
`rollback`. Así no quedan rentas sin pago por un error intermedio.

### Genéricos y comodines

`ModeloBase` permite que los controladores y reportes trabajen con cualquier
modelo. `Genericos` usa `? extends` y `? super` para sumar listas de números de
distintos tipos y copiar listas de forma segura. `ServicioReportes.tablaDe`
recibe `List<? extends ModeloBase>` y sirve para las 15 tablas.

---

## 8. Estructura de la entrega

```
Proyecto Final Programacion II/
├── README.md                  Este documento
├── build.sh                   Compila y genera los JAR
├── run.sh                     Ejecuta desde las clases
├── test.sh                    Ejecuta las 63 pruebas
├── config/db.properties       Configuración de conexión
├── db/
│   ├── h2_sakila.sql          Esquema + datos para H2 (modo MySQL)
│   └── mysql_sakila.sql       Esquema + datos para MySQL
├── lib/                       Drivers JDBC
├── src/main/java/com/sakila/  Código fuente
├── src/test/java/             Prueba de humo
├── docs/
│   ├── img/                   Diagramas UML en PNG
│   ├── uml/                   Fuentes PlantUML
│   ├── javadoc/               Documentación HTML generada
│   ├── MANUAL_USUARIO.md      Manual paso a paso
│   └── Documentacion_Proyecto_Final.docx  Documento formal
└── dist/
    ├── sakila.jar             JAR del proyecto (usa lib/)
    ├── sakila-completo.jar    JAR con los drivers incluidos
    ├── lib/                   Drivers
    ├── config/                Configuración
    ├── db/                    Scripts SQL
    ├── docs/                  Documentación y UML
    └── ejecutar.sh            Lanzador del JAR completo
```

---

## 9. Documentación adicional

- [Manual de usuario](docs/MANUAL_USUARIO.md)
- [Documentación formal en Word](docs/Documentacion_Proyecto_Final.docx)
- [Javadoc completo](docs/javadoc/index.html)
- [Diagrama de clases (PNG)](docs/img/uml_modelos.png)
- [Diagrama de arquitectura (PNG)](docs/img/uml_arquitectura.png)

---

## 10. Créditos

Proyecto desarrollado como práctica final de **Programación II (INF514)**,
basado en el requerimiento del profesor **Mae. Silverio Del Orbe** y en la base
de datos de ejemplo **Sakila** de MySQL.

**Autor:** Carlos Sanchez — 2026.  
**Licencia:** uso académico.
