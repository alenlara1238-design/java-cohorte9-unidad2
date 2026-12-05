 
# Guía de apoyo: Desarrollo de aplicaciones en capas con Spring Boot y PostgreSQL

## Objetivo

Fortalecer los conocimientos adquiridos durante la clase donde se realizo la construcción de una aplicación Spring Boot conectada a PostgreSQ.
---

# 1. Equivalencias entre los tipos de datos de Java y PostgreSQL

Cuando trabajamos con Spring Boot y PostgreSQL, necesitamos comprender cómo se relacionan los tipos de datos utilizados en Java con los tipos de datos que almacenará la base de datos.

Hibernate realiza este mapeo mediante JPA, pero es importante conocer las equivalencias más habituales.

| Tipo de dato Java | Tipo habitual en PostgreSQL | Descripción |
|---|---|---|
| `String` | `VARCHAR` | Cadena de caracteres de longitud variable |
| `String` | `TEXT` | Texto de longitud variable sin límite práctico pequeño |
| `Integer` | `INTEGER` | Número entero |
| `int` | `INTEGER` | Número entero primitivo |
| `Long` | `BIGINT` | Número entero de mayor capacidad |
| `long` | `BIGINT` | Número entero primitivo de mayor capacidad |
| `Double` | `DOUBLE PRECISION` | Número decimal de punto flotante |
| `double` | `DOUBLE PRECISION` | Número decimal primitivo |
| `Float` | `REAL` | Número decimal de precisión simple |
| `Boolean` | `BOOLEAN` | Valor verdadero o falso |
| `LocalDate` | `DATE` | Fecha sin hora |
| `LocalTime` | `TIME` | Hora sin fecha |
| `LocalDateTime` | `TIMESTAMP` | Fecha y hora sin zona horaria |
| `Instant` | `TIMESTAMP WITH TIME ZONE` | Instante temporal |
| `BigDecimal` | `NUMERIC` o `DECIMAL` | Número decimal de precisión exacta |
| `byte[]` | `BYTEA` | Datos binarios |

**Recomendación importante:**

Para valores monetarios, es preferible utilizar `BigDecimal` en Java y `NUMERIC` en PostgreSQL, en lugar de `Double`.

Esto se debe a que los tipos de punto flotante pueden presentar pequeñas imprecisiones en operaciones decimales.

Ejemplo:

```java
private BigDecimal precio;
```

Su correspondencia en PostgreSQL será un tipo decimal de precisión exacta.

---

# 2. Instalación de PostgreSQL

PostgreSQL será nuestro sistema de gestión de bases de datos relacionales.

## 2.1. Descargar PostgreSQL

Enlace oficial:

https://www.postgresql.org/download/

Para Windows:

https://www.postgresql.org/download/windows/

Desde esta página podemos acceder al instalador proporcionado por EDB.

El instalador incluye:

- PostgreSQL Server.
- pgAdmin.
- Stack Builder.

## 2.2. Paso a paso de la instalación

**Paso 1. Descargar el instalador**

Ingresar a la página de descargas de PostgreSQL y seleccionar Windows.

Descargar el instalador correspondiente a la versión disponible.

**Paso 2. Ejecutar el instalador**

Abrir el archivo descargado y seguir el asistente de instalación.

**Paso 3. Seleccionar los componentes**

Mantener seleccionados:

- PostgreSQL Server.
- pgAdmin 4.
- Command Line Tools.
- Stack Builder (opcional).

**Paso 4. Seleccionar la carpeta de instalación**

Se puede conservar la ubicación predeterminada propuesta por el instalador.

**Paso 5. Configurar la contraseña**

El instalador solicitará una contraseña para el usuario administrador:

`postgres`

Es importante conservar esta contraseña porque posteriormente será utilizada para configurar la conexión desde Spring Boot.

**Paso 6. Configurar el puerto**

El puerto predeterminado es:

`5432`

Para este ejercicio utilizaremos ese puerto.

**Paso 7. Finalizar la instalación**

Completar el asistente y esperar a que PostgreSQL termine de instalarse.

**Paso 8. Abrir pgAdmin**

Buscar pgAdmin 4 en el menú de Windows y ejecutarlo.

Ingresar la contraseña configurada durante la instalación cuando sea solicitada.

## 2.3. Crear una base de datos

Dentro de pgAdmin:

1. Desplegar Servers.
2. Desplegar PostgreSQL.
3. Desplegar Databases.
4. Hacer clic derecho sobre Databases.
5. Seleccionar Create → Database.
6. Escribir el nombre de la base de datos.
7. Presionar Save.

También podemos crearla mediante SQL:

```sql
CREATE DATABASE mi_base_datos;
```

---

# 3. Instalación de Postman

Postman es una herramienta que permite enviar solicitudes HTTP a nuestras APIs y observar las respuestas que devuelve el servidor.

Es especialmente útil para comprobar el funcionamiento de los endpoints desarrollados con Spring Boot.

## 3.1. Descargar Postman

Enlace oficial:

https://www.postman.com/downloads/

Documentación oficial de instalación:

https://learning.postman.com/docs/getting-started/installation/install-app/

## 3.2. Paso a paso de la instalación en Windows

**Paso 1. Descargar Postman**

Ingresar al sitio oficial y seleccionar la descarga para Windows.

**Paso 2. Ejecutar el instalador**

Abrir el archivo `.exe` descargado.

**Paso 3. Esperar la instalación**

Postman realizará la instalación de forma automática.

**Paso 4. Abrir Postman**

Buscar Postman en el menú de inicio de Windows.

**Paso 5. Iniciar sesión o crear una cuenta**

Seguir las indicaciones de la aplicación. Si se solicita una cuenta, se puede crear una gratuita.

**Paso 6. Crear una solicitud**

Una vez abierta la aplicación:

1. Crear una nueva solicitud HTTP.
2. Seleccionar el método HTTP.
3. Escribir la URL del endpoint.
4. Configurar los encabezados o el Body cuando sea necesario.
5. Presionar Send.
6. Observar la respuesta del servidor.

---

# 4. Configuración genérica de PostgreSQL en Spring Boot

En todos los proyectos Spring Boot que necesiten conectarse a PostgreSQL debemos configurar las propiedades de conexión.

Estas propiedades se escriben en:

`src/main/resources/application.properties`

## 4.1. Plantilla genérica

```properties
# Nombre de la aplicación
spring.application.name=nombre-proyecto

# Configuración de conexión a PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/nombre_base_datos
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD

# Driver de PostgreSQL
spring.datasource.driver-class-name=org.postgresql.Driver

# Configuración de Hibernate y JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

## 4.2. Explicación de las propiedades

| Propiedad | Funcionalidad |
|---|---|
| `spring.application.name` | Define el nombre de la aplicación |
| `spring.datasource.url` | Dirección de conexión a PostgreSQL |
| `spring.datasource.username` | Usuario de la base de datos |
| `spring.datasource.password` | Contraseña de conexión |
| `spring.datasource.driver-class-name` | Driver utilizado para conectarse |
| `spring.jpa.hibernate.ddl-auto` | Define cómo Hibernate administra la estructura de las tablas |
| `spring.jpa.show-sql` | Muestra las consultas SQL en consola |
| `spring.jpa.properties.hibernate.format_sql` | Organiza las consultas SQL para facilitar su lectura |

## 4.3. Comprender la URL de conexión

Analicemos esta propiedad:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/productos_db
```

Está compuesta por:

- `jdbc`: mecanismo de conexión utilizado por Java.
- `postgresql`: motor de base de datos.
- `localhost`: dirección del servidor.
- `5432`: puerto de PostgreSQL.
- `productos_db`: nombre de la base de datos.

Si creamos otro proyecto con una base de datos diferente, solamente tendremos que cambiar el nombre de la base de datos.

## 4.4. Valores posibles de ddl-auto

La propiedad `spring.jpa.hibernate.ddl-auto` permite definir cómo Hibernate administra las tablas.

| Valor | Funcionalidad |
|---|---|
| `none` | No modifica automáticamente la estructura |
| `validate` | Comprueba que las entidades coincidan con la estructura existente |
| `update` | Actualiza la estructura intentando conservar los datos |
| `create` | Crea nuevamente la estructura al iniciar |
| `create-drop` | Crea las tablas al iniciar y las elimina al cerrar |

Para nuestros ejercicios utilizaremos:

```properties
spring.jpa.hibernate.ddl-auto=update
```

**Advertencia:** `create` y `create-drop` pueden provocar pérdida de información. No deben utilizarse indiscriminadamente en bases de datos con información importante.

En proyectos profesionales se recomienda gestionar los cambios estructurales mediante herramientas de migración como Flyway o Liquibase.

## 4.5. Recomendación de seguridad

No es recomendable publicar contraseñas reales en repositorios GitHub.

Para proyectos posteriores podemos utilizar variables de entorno:

```properties
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}
```

De esta manera, la contraseña se proporciona mediante el entorno de ejecución y no queda escrita directamente en el repositorio.

---

# 5. Métodos principales de Spring Data JPA

Cuando creamos un repositorio que extiende `JpaRepository`, Spring Data JPA proporciona automáticamente diferentes métodos para realizar operaciones sobre la base de datos.

Ejemplo:

```java
package com.devsenior.productos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.productos.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

}
```

En este caso:

- `Producto` representa la entidad que administraremos.
- `Long` representa el tipo de dato de su clave primaria.

No necesitamos implementar manualmente los métodos heredados.

## 5.1. Métodos de consulta

| Método | Funcionalidad | Resultado |
|---|---|---|
| `findAll()` | Consulta todos los registros | `List<T>` |
| `findById(id)` | Consulta un registro por su ID | `Optional<T>` |
| `findAllById(ids)` | Consulta varios registros por sus identificadores | `List<T>` |
| `existsById(id)` | Comprueba si existe un registro | `boolean` |
| `count()` | Cuenta los registros existentes | `long` |

Ejemplos:

```java
productoRepository.findAll();

productoRepository.findById(1L);

productoRepository.existsById(1L);

productoRepository.count();
```

## 5.2. Métodos para guardar información

| Método | Funcionalidad |
|---|---|
| `save(entidad)` | Guarda una entidad nueva o actualiza una existente |
| `saveAll(lista)` | Guarda varias entidades |
| `saveAndFlush(entidad)` | Guarda una entidad y sincroniza inmediatamente los cambios pendientes con la base de datos |
| `saveAllAndFlush(lista)` | Guarda varias entidades y sincroniza los cambios |

Ejemplos:

```java
productoRepository.save(producto);

productoRepository.saveAll(listaProductos);
```

**Importante:** `save()` puede realizar una inserción o actualización dependiendo de si la entidad se considera nueva o existente.

## 5.3. Métodos para eliminar información

| Método | Funcionalidad |
|---|---|
| `deleteById(id)` | Elimina por identificador |
| `delete(entidad)` | Elimina una entidad |
| `deleteAll()` | Elimina todos los registros |
| `deleteAllById(ids)` | Elimina los registros correspondientes a varios identificadores |
| `deleteAll(entidades)` | Elimina las entidades indicadas |

Ejemplos:

```java
productoRepository.deleteById(1L);

productoRepository.delete(producto);
```

**Precaución:** los métodos `deleteAll()` y `deleteAllInBatch()` pueden eliminar todos los registros. Deben utilizarse con cuidado.

## 5.4. Otros métodos disponibles

| Método | Funcionalidad |
|---|---|
| `flush()` | Sincroniza los cambios pendientes con la base de datos |
| `getReferenceById(id)` | Obtiene una referencia a una entidad por su identificador |
| `findAll(sort)` | Consulta registros aplicando un criterio de ordenamiento |
| `findAll(pageable)` | Consulta registros mediante paginación |
| `findOne(example)` | Busca una entidad utilizando un ejemplo de consulta |
| `exists(example)` | Comprueba si existe una entidad que coincida con un ejemplo |

Nota: `getReferenceById()` devuelve una referencia y no garantiza que el registro exista; la comprobación puede producirse al acceder a sus datos. Para una búsqueda que permita manejar claramente la ausencia del registro, normalmente es preferible `findById()`.

## 5.5. Crear métodos de consulta personalizados

Spring Data JPA también permite definir métodos de consulta a partir del nombre del método.

Por ejemplo, si nuestra entidad `Producto` tiene el atributo `nombre`, podemos escribir:

```java
List<Producto> findByNombre(String nombre);
```

Si queremos consultar productos con un precio mayor al indicado:

```java
List<Producto> findByPrecioGreaterThan(Double precio);
```

Si queremos buscar productos cuyo nombre contenga una palabra:

```java
List<Producto> findByNombreContaining(String nombre);
```

Estos métodos se declaran en la interfaz Repository y Spring Data JPA genera su implementación.

---

# 6. ¿Por qué utilizar ResponseEntity en el Controller?

Cuando construimos un controlador REST, necesitamos devolver respuestas al cliente que realiza las solicitudes HTTP.

Una respuesta HTTP no solamente contiene información. También incluye un código de estado y encabezados que permiten conocer el resultado de la operación.

Spring proporciona `ResponseEntity` para controlar estos elementos.

## 6.1. Ejemplo sin ResponseEntity

```java
@GetMapping
public List<Producto> obtenerProductos() {

    return productoService.obtenerProductos();

}
```

Este método devuelve directamente la lista de productos.

Spring convierte la lista en JSON y genera la respuesta HTTP correspondiente.

Es una alternativa válida cuando solamente necesitamos devolver el contenido.

## 6.2. Ejemplo utilizando ResponseEntity

```java
@GetMapping("/{id}")
public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id) {

    Producto producto = productoService.obtenerProductoPorId(id);

    if (producto == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(producto);
}
```

En este caso podemos controlar diferentes respuestas:

```java
return ResponseEntity.ok(producto);
```

Devuelve HTTP 200 OK.

```java
return ResponseEntity.notFound().build();
```

Devuelve HTTP 404 Not Found.

```java
return ResponseEntity.status(201).body(producto);
```

Devuelve HTTP 201 Created e incluye el producto en el cuerpo de la respuesta.

## 6.3. Ventajas de ResponseEntity

- Permite controlar el código de estado HTTP.
- Permite incluir o excluir el cuerpo de la respuesta.
- Permite agregar encabezados HTTP.
- Facilita representar diferentes resultados de una operación.
- Permite construir APIs más claras y consistentes.

Ejemplo:

```java
return ResponseEntity
        .status(201)
        .header("mensaje", "Producto creado correctamente")
        .body(producto);
```

**Conclusión:** `ResponseEntity` permite que nuestro Controller no se limite a devolver datos, sino que también comunique correctamente el resultado de cada operación al cliente.

---

# 7. ¿Qué es JSON y cuál es su estructura?

JSON significa JavaScript Object Notation.

Es un formato de intercambio de datos utilizado ampliamente para comunicar aplicaciones mediante APIs REST.

Cuando enviamos información desde Postman hacia Spring Boot, generalmente utilizamos JSON.

## 7.1. Estructura de un objeto JSON

Ejemplo:

```json
{
    "nombre": "Teclado mecanico",
    "precio": 180000,
    "stock": 15
}
```

Un objeto JSON se compone de pares:

```text
clave : valor
```

En nuestro ejemplo:

- `nombre` es una clave.
- `"Teclado mecanico"` es su valor.
- `precio` es una clave.
- `180000` es su valor.
- `stock` es una clave.
- `15` es su valor.

## 7.2. Tipos de datos en JSON

| Tipo | Ejemplo |
|---|---|
| String | `"nombre": "Monitor"` |
| Number | `"precio": 250000` |
| Boolean | `"disponible": true` |
| Null | `"descripcion": null` |
| Object | `"fabricante": {"nombre": "Tech"}` |
| Array | `"colores": ["negro", "blanco"]` |

## 7.3. Ejemplo de objeto JSON completo

```json
{
    "nombre": "Laptop",
    "precio": 2500000,
    "stock": 8,
    "disponible": true,
    "descripcion": null,
    "fabricante": {
        "nombre": "Tech Solutions",
        "pais": "Colombia"
    },
    "colores": [
        "negro",
        "gris",
        "plateado"
    ]
}
```

## 7.4. Reglas importantes de JSON

1. Las claves deben escribirse entre comillas dobles.
2. Los valores de tipo String deben escribirse entre comillas dobles.
3. Los valores numéricos no necesitan comillas.
4. Los valores booleanos se escriben como `true` o `false`.
5. Los objetos utilizan llaves `{}`.
6. Los arreglos utilizan corchetes `[]`.
7. No se coloca una coma después del último elemento.
8. JSON no permite comentarios.

---

# 8. Enviar solicitudes HTTP desde Postman

Postman permite probar los endpoints de nuestra API mediante diferentes métodos HTTP.

Los métodos principales que utilizaremos son:

- GET.
- POST.
- PUT.
- PATCH.
- DELETE.

Para comprenderlos utilizaremos como referencia nuestra API de productos.

Dirección base:

```text
http://localhost:8080/api/productos
```

Antes de probar las solicitudes, debemos asegurarnos de que Spring Boot esté ejecutándose.

## 8.1. GET: consultar información

GET se utiliza para consultar información del servidor.

**Consultar todos los productos**

1. Crear una nueva solicitud.
2. Seleccionar GET.
3. Escribir:

```text
http://localhost:8080/api/productos
```

4. No es necesario configurar un Body.
5. Presionar Send.

Resultado esperado: HTTP 200 OK.

**Consultar un producto específico**

```text
http://localhost:8080/api/productos/1
```

El identificador se envía en la URL.

## 8.2. POST: crear un registro

POST permite enviar información para crear un nuevo registro.

Configuración:

1. Seleccionar POST.
2. Escribir:

```text
http://localhost:8080/api/productos
```

3. Abrir Body.
4. Seleccionar raw.
5. Seleccionar JSON.
6. Escribir el siguiente contenido:

```json
{
    "nombre": "Mouse inalambrico",
    "precio": 85000,
    "stock": 20
}
```

7. Presionar Send.

Resultado esperado: HTTP 201 Created.

## 8.3. PUT: actualizar un registro completo

PUT se utiliza para reemplazar los datos de un recurso existente.

Ejemplo:

```text
PUT http://localhost:8080/api/productos/1
```

En Body → raw → JSON:

```json
{
    "nombre": "Teclado mecanico RGB",
    "precio": 220000,
    "stock": 12
}
```

En este caso estamos enviando la representación completa de los datos que queremos dejar registrados.

La implementación del endpoint debe buscar el registro existente, asignarle los nuevos valores y guardar los cambios.

## 8.4. PATCH: actualizar parcialmente un registro

PATCH permite modificar solamente una parte de la información de un recurso.

Ejemplo conceptual: queremos cambiar únicamente el stock del producto.

```text
PATCH http://localhost:8080/api/productos/1
```

Body → raw → JSON:

```json
{
    "stock": 30
}
```

A diferencia de PUT, no necesitamos enviar todos los atributos.

El backend debe implementar la lógica necesaria para modificar exclusivamente el atributo recibido.

## 8.5. DELETE: eliminar un registro

DELETE permite solicitar la eliminación de un recurso.

Ejemplo:

```text
DELETE http://localhost:8080/api/productos/1
```

1. Seleccionar DELETE.
2. Escribir la dirección del recurso.
3. No configurar Body.
4. Presionar Send.

Una respuesta habitual cuando la eliminación se realiza correctamente es HTTP 204 No Content.

## 8.6. Diferencias entre los métodos HTTP

| Método | Operación | ¿Envía Body normalmente? |
|---|---|---|
| GET | Consultar | No |
| POST | Crear | Sí |
| PUT | Reemplazar o actualizar completamente | Sí |
| PATCH | Actualizar parcialmente | Sí |
| DELETE | Eliminar | Generalmente no |

**Importante:** nuestra primera aplicación solamente implementó GET y POST. Para probar PUT, PATCH y DELETE es necesario desarrollar previamente esos endpoints en el Controller y su correspondiente lógica en el Service.

No basta con seleccionar otro método en Postman.

---

# 9. Nuevo ejercicio guiado: API REST de gestión de cursos

Ahora construiremos una segunda aplicación utilizando la misma arquitectura aprendida, pero trabajando con un modelo diferente.

El propósito es reforzar los conocimientos y conseguir que el estudiante pueda reproducir esta arquitectura en futuros proyectos.

## 9.1. Descripción del proyecto

Desarrollaremos una aplicación llamada:

`cursos-api`

La aplicación permitirá administrar cursos de una institución educativa.

Cada curso tendrá los siguientes atributos:

| Atributo | Tipo Java | Descripción |
|---|---|---|
| id | Long | Identificador |
| nombre | String | Nombre del curso |
| duracionHoras | Integer | Duración total |
| activo | Boolean | Estado del curso |

La aplicación permitirá:

- Registrar cursos.
- Consultar todos los cursos.
- Consultar un curso por ID.
- Actualizar completamente un curso.
- Modificar parcialmente el estado de un curso.
- Eliminar un curso.

## 9.2. Crear el proyecto

Ingresar a:

https://start.spring.io/

Configurar:

| Propiedad | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Group | com.devsenior |
| Artifact | cursos-api |
| Name | cursos-api |
| Package | com.devsenior.cursos |
| Packaging | Jar |
| Java | 21 |

Agregar las dependencias:

- Spring Web.
- Spring Data JPA.
- PostgreSQL Driver.

Descargar, descomprimir y abrir el proyecto.

## 9.3. Crear la base de datos

Abrir pgAdmin y crear:

```sql
CREATE DATABASE cursos_db;
```

## 9.4. Configurar application.properties

Abrir:

`src/main/resources/application.properties`

Escribir:

```properties
spring.application.name=cursos-api

spring.datasource.url=jdbc:postgresql://localhost:5432/cursos_db
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD

spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Reemplazar la contraseña por la correspondiente a la instalación local.

## 9.5. Crear la estructura de paquetes

Dentro de `com.devsenior.cursos` crear:

```text
cursos
│
├── CursosApiApplication.java
│
├── entity
│   └── Curso.java
│
├── repository
│   └── CursoRepository.java
│
├── service
│   └── CursoService.java
│
└── controller
    └── CursoController.java
```

---

# 10. Construir la entidad Curso

Crear:

`entity/Curso.java`

Escribir:

```java
package com.devsenior.cursos.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private Integer duracionHoras;

    private Boolean activo;

    public Curso() {
    }

    public Curso(String nombre, Integer duracionHoras, Boolean activo) {
        this.nombre = nombre;
        this.duracionHoras = duracionHoras;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(Integer duracionHoras) {
        this.duracionHoras = duracionHoras;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
```

**Actividad de comprensión:**

Identificar:

- ¿Qué representa `@Entity`?
- ¿Qué representa `@Id`?
- ¿Qué función cumple `@GeneratedValue`?
- ¿Por qué necesitamos un constructor vacío?
- ¿Para qué utilizamos getters y setters?

---

# 11. Construir CursoRepository

Crear:

`repository/CursoRepository.java`

Escribir:

```java
package com.devsenior.cursos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.cursos.entity.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {

}
```

**Actividad de comprensión:**

Explicar qué significan los dos parámetros de `JpaRepository`.

Identificar cinco métodos heredados que podríamos utilizar en este repositorio.

---

# 12. Construir CursoService

Crear:

`service/CursoService.java`

El Service será responsable de administrar la lógica de negocio.

Para este proyecto implementaremos las siguientes reglas:

1. El nombre del curso es obligatorio.
2. La duración debe ser mayor que cero.
3. Todo curso nuevo debe comenzar activo.
4. Para actualizar un curso, el identificador debe existir.

## 12.1. Crear la clase e inyectar el repositorio

Escribir:

```java
package com.devsenior.cursos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.devsenior.cursos.entity.Curso;
import com.devsenior.cursos.repository.CursoRepository;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

}
```

## 12.2. Crear el método para consultar todos los cursos

Dentro de la clase agregar:

```java
public List<Curso> obtenerCursos() {
    return cursoRepository.findAll();
}
```

Este método utiliza `findAll()` para recuperar todos los cursos almacenados.

## 12.3. Crear el método para consultar por ID

Agregar:

```java
public Curso obtenerCursoPorId(Long id) {

    return cursoRepository.findById(id)
            .orElse(null);

}
```

Si el curso no existe, devolveremos `null`.

## 12.4. Crear el método para registrar cursos

Agregar:

```java
public Curso crearCurso(Curso curso) {

    if (curso.getNombre() == null || curso.getNombre().isBlank()) {
        throw new IllegalArgumentException("El nombre es obligatorio");
    }

    if (curso.getDuracionHoras() == null || curso.getDuracionHoras() <= 0) {
        throw new IllegalArgumentException("La duración debe ser mayor que cero");
    }

    curso.setActivo(true);

    return cursoRepository.save(curso);
}
```

Observa que estamos asignando automáticamente:

```java
curso.setActivo(true);
```

Esto significa que todos los cursos nuevos comenzarán activos, sin importar el valor enviado por el cliente.

## 12.5. Crear el método para actualizar completamente un curso

Agregar:

```java
public Curso actualizarCurso(Long id, Curso curso) {

    Curso cursoExistente = obtenerCursoPorId(id);

    if (cursoExistente == null) {
        return null;
    }

    if (curso.getNombre() == null || curso.getNombre().isBlank()) {
        throw new IllegalArgumentException("El nombre es obligatorio");
    }

    if (curso.getDuracionHoras() == null || curso.getDuracionHoras() <= 0) {
        throw new IllegalArgumentException("La duración debe ser mayor que cero");
    }

    cursoExistente.setNombre(curso.getNombre());
    cursoExistente.setDuracionHoras(curso.getDuracionHoras());

    if (curso.getActivo() == null) {
        throw new IllegalArgumentException("El estado del curso es obligatorio");
    }

    cursoExistente.setActivo(curso.getActivo());

    return cursoRepository.save(cursoExistente);
}
```

Aquí estamos recuperando el registro existente y modificando sus atributos.

No creamos un curso nuevo: actualizamos el que ya existe.

## 12.6. Crear el método para actualizar parcialmente el estado

En este ejercicio utilizaremos PATCH exclusivamente para modificar el atributo `activo`.

Agregar:

```java
public Curso actualizarEstado(Long id, Boolean activo) {

    Curso curso = obtenerCursoPorId(id);

    if (curso == null) {
        return null;
    }

    if (activo == null) {
        throw new IllegalArgumentException("El estado es obligatorio");
    }

    curso.setActivo(activo);

    return cursoRepository.save(curso);
}
```

Así podemos modificar el estado sin alterar el nombre ni la duración.

## 12.7. Crear el método para eliminar cursos

Agregar:

```java
public boolean eliminarCurso(Long id) {

    Curso curso = obtenerCursoPorId(id);

    if (curso == null) {
        return false;
    }

    cursoRepository.deleteById(id);

    return true;
}
```

Este método comprueba si el curso existe antes de eliminarlo.

---

# 13. Construir CursoController

Crear:

`controller/CursoController.java`

Escribir:

```java
package com.devsenior.cursos.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.devsenior.cursos.entity.Curso;
import com.devsenior.cursos.service.CursoService;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    public List<Curso> obtenerCursos() {
        return cursoService.obtenerCursos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Curso> obtenerCursoPorId(@PathVariable Long id) {

        Curso curso = cursoService.obtenerCursoPorId(id);

        if (curso == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(curso);
    }

    @PostMapping
    public ResponseEntity<Curso> crearCurso(@RequestBody Curso curso) {

        Curso nuevoCurso = cursoService.crearCurso(curso);

        return ResponseEntity.status(201).body(nuevoCurso);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Curso> actualizarCurso(
            @PathVariable Long id,
            @RequestBody Curso curso) {

        Curso cursoActualizado = cursoService.actualizarCurso(id, curso);

        if (cursoActualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(cursoActualizado);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Curso> actualizarEstado(
            @PathVariable Long id,
            @RequestBody Boolean activo) {

        Curso cursoActualizado = cursoService.actualizarEstado(id, activo);

        if (cursoActualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(cursoActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCurso(@PathVariable Long id) {

        boolean eliminado = cursoService.eliminarCurso(id);

        if (!eliminado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
```

---

# 14. Probar el proyecto cursos-api en Postman

Ejecutar la aplicación y abrir Postman.

La dirección base será:

```text
http://localhost:8080/api/cursos
```

## Prueba 1. Registrar un curso

Método: POST

URL:

```text
http://localhost:8080/api/cursos
```

Body → raw → JSON:

```json
{
    "nombre": "Java con Spring Boot",
    "duracionHoras": 40,
    "activo": true
}
```

Resultado esperado: HTTP 201 Created.

## Prueba 2. Consultar todos los cursos

Método: GET

```text
http://localhost:8080/api/cursos
```

Resultado esperado: HTTP 200 OK.

## Prueba 3. Consultar un curso por ID

Método: GET

```text
http://localhost:8080/api/cursos/1
```

Resultado esperado: HTTP 200 OK si existe.

## Prueba 4. Actualizar completamente un curso

Método: PUT

```text
http://localhost:8080/api/cursos/1
```

Body:

```json
{
    "nombre": "Java avanzado con Spring Boot",
    "duracionHoras": 60,
    "activo": true
}
```

Resultado esperado: HTTP 200 OK.

## Prueba 5. Actualizar parcialmente el estado

Método: PATCH

```text
http://localhost:8080/api/cursos/1/estado
```

En Body seleccionar raw y JSON.

Enviar:

```json
false
```

Resultado esperado: HTTP 200 OK.

El curso continuará teniendo el mismo nombre y duración, pero su estado cambiará a `false`.

## Prueba 6. Eliminar un curso

Método: DELETE

```text
http://localhost:8080/api/cursos/1
```

Resultado esperado: HTTP 204 No Content.

## Prueba 7. Consultar nuevamente el curso eliminado

Método: GET

```text
http://localhost:8080/api/cursos/1
```

Resultado esperado: HTTP 404 Not Found.

---

# 15. Actividad de comprobación

Una vez finalizado el proyecto, responder las siguientes preguntas:

1. ¿Cuál es la responsabilidad de la entidad?
2. ¿Por qué utilizamos `JpaRepository`?
3. ¿Qué diferencia existe entre `findAll()` y `findById()`?
4. ¿Qué responsabilidad tiene la capa Service?
5. ¿Por qué el Controller no debería comunicarse directamente con PostgreSQL?
6. ¿Qué diferencia existe entre PUT y PATCH?
7. ¿Qué función cumple `@RequestBody`?
8. ¿Por qué utilizamos `@PathVariable`?
9. ¿Qué ventaja ofrece `ResponseEntity`?
10. ¿Qué sucede cuando Hibernate encuentra una entidad anotada con `@Entity` y está configurado con `ddl-auto=update`?

## Reto adicional

Ampliar el proyecto de cursos incorporando una nueva funcionalidad:

Permitir consultar únicamente los cursos activos.

Para resolverlo:

1. Agregar un método personalizado en `CursoRepository`.
2. Utilizar el nombre del método para indicar el atributo por el cual se realizará la consulta.
3. Crear un método en `CursoService` que utilice el repositorio.
4. Crear un endpoint GET en `CursoController`.
5. Probar el resultado desde Postman.

Pista: investigar cómo funciona la convención de nombres `findBy` de Spring Data JPA.

---

# 16. Referencias y documentación oficial

- PostgreSQL. (s. f.). *PostgreSQL: Downloads*. https://www.postgresql.org/download/

- PostgreSQL. (s. f.). *PostgreSQL: Windows installers*. https://www.postgresql.org/download/windows/

- Postman. (s. f.). *Download Postman*. https://www.postman.com/downloads/

- Postman. (s. f.). *Install Postman*. https://learning.postman.com/docs/getting-started/installation/install-app/

- Spring. (s. f.). *Spring Data JPA: JpaRepository API*. https://docs.spring.io/spring-data/jpa/reference/api/java/org/springframework/data/jpa/repository/JpaRepository.html

- Spring. (s. f.). *Spring Data JPA Reference Documentation*. https://docs.spring.io/spring-data/jpa/reference/

