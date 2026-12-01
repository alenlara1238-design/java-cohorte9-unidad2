# Ejercicio guiado progresivo: Construcción de una API REST con Spring Boot y arquitectura en capas

## Propósito

Construir desde cero una pequeña API REST utilizando Spring Boot, organizando el código en capas para separar las responsabilidades de cada componente. Durante el desarrollo, se implementará un modelo, un repositorio que almacene datos en memoria, un servicio encargado de gestionar la lógica y las validaciones, y un controlador que permita consultar y registrar información.

## Contexto del proyecto

Una biblioteca digital desea contar con una API que permita administrar una colección de libros. Por el momento, no se utilizará una base de datos. Los datos serán almacenados temporalmente en una lista que estará dentro del repositorio.

La aplicación permitirá:

- Consultar los libros registrados.
- Registrar un nuevo libro.
- Validar los datos de un libro antes de permitir su registro.

---

## Etapa 1. Crear el proyecto Spring Boot

Utiliza Spring Initializr para crear un proyecto con las siguientes características:

| Configuración | Valor                                                    |
| ------------- | -------------------------------------------------------- |
| Project       | Maven                                                    |
| Language      | Java                                                     |
| Spring Boot   | Versión estable disponible                               |
| Group         | `com.devs enior` (ajustar sin espacios: `com.devsenior`) |
| Artifact      | `biblioteca-api`                                         |
| Name          | `biblioteca-api`                                         |
| Packaging     | Jar                                                      |
| Java          | 21                                                       |

### Dependencias

Selecciona las siguientes dependencias:

- Spring Web

Descarga el proyecto, descomprímelo y ábrelo desde tu editor de código.

Verifica que el proyecto pueda ejecutarse correctamente antes de continuar.

---

## Etapa 2. Organizar el proyecto en capas

Dentro del paquete principal, crea los siguientes paquetes:

```text
com.devsenior.bibliotecaapi
│
├── model
│
├── repository
│
├── service
│
└── controller
```

Cada paquete tendrá una responsabilidad específica:

| Capa         | Responsabilidad                                    |
| ------------ | -------------------------------------------------- |
| `model`      | Representar los datos que maneja la aplicación.    |
| `repository` | Almacenar, consultar y administrar los datos.      |
| `service`    | Gestionar la lógica de negocio y las validaciones. |
| `controller` | Recibir las solicitudes HTTP y responder a ellas.  |

---

## Etapa 3. Construir el modelo

Dentro del paquete `model`, crea la clase `Libro`.

Un libro debe tener los siguientes atributos:

- `titulo`: String.
- `autor`: String.
- `anioPublicacion`: int.

### Actividades

1. Declara los tres atributos como privados.
2. Construye un constructor que permita inicializar los tres atributos.
3. Crea los métodos getter para consultar los valores de cada atributo.

La clase debe permitir representar un libro dentro de la aplicación.

\<details> \<summary>Consideración de diseño\</summary>

En esta etapa, el modelo únicamente representa la información del libro. No debe encargarse de almacenar la colección de libros, recibir solicitudes HTTP ni implementar las validaciones que posteriormente serán gestionadas por el servicio.

\</details>

---

## Etapa 4. Construir el repositorio

Dentro del paquete `repository`, crea la clase `LibroRepository`.

Esta clase será responsable de almacenar los libros en memoria utilizando una lista de objetos `Libro`.

### Actividades

1. Anota la clase con `@Repository`.
2. Declara una lista de tipo `List<Libro>`.
3. Inicializa la lista con al menos tres libros de ejemplo.
4. Implementa un método que permita obtener todos los libros almacenados.
5. Implementa un método que permita guardar un libro nuevo en la lista.

### Requerimientos de los métodos

| Método                      | Responsabilidad                          |
| --------------------------- | ---------------------------------------- |
| `obtenerLibros()`           | Retornar la lista de libros almacenados. |
| `guardarLibro(Libro libro)` | Agregar un libro a la lista.             |

Para inicializar la lista, puedes utilizar `ArrayList` y `List.of()` como en los ejemplos trabajados en clase.

---

## Etapa 5. Construir la capa de servicio

Dentro del paquete `service`, crea la clase `LibroService`.

\<text color="#0D9488">La capa de servicio es la encargada de manejar la lógica de negocio de la aplicación.\</text>

Esto significa que no se limita a trasladar información entre el controlador y el repositorio. También puede decidir si una operación es válida, aplicar reglas y determinar si un dato puede ser almacenado.

En este proyecto, el servicio será responsable de validar la información de un libro antes de permitir que sea registrado.

### 5.1. Conectar el servicio con el repositorio

1. Anota la clase con `@Service`.
2. Declara un atributo privado y final de tipo `LibroRepository`.
3. Implementa un constructor que reciba el repositorio como parámetro.
4. Utiliza la inyección de dependencias de Spring Boot para que el repositorio sea suministrado automáticamente.

### 5.2. Implementar el método de consulta

Crea el método:

`obtenerLibros()`

Este método debe solicitar la lista de libros al repositorio y retornarla.

### 5.3. Implementar la lógica de validación

Antes de guardar un libro, el servicio debe verificar que la información recibida cumpla con las siguientes reglas:

- El título no puede estar vacío ni contener únicamente espacios.
- El autor no puede estar vacío ni contener únicamente espacios.
- El año de publicación debe ser mayor que cero.

Si alguna de estas condiciones no se cumple, el libro no debe ser almacenado.

### ¿Cómo implementar la validación?

Dentro del método que recibe el libro para registrarlo, realiza las siguientes comprobaciones:

**Validación del título:**

Utiliza el getter del título para obtener su valor y verifica si se encuentra vacío o si contiene solamente espacios.

Para esta comprobación puedes utilizar el método `isBlank()` de la clase `String`.

Ejemplo de comprobación:

```java
if (libro.getTitulo().isBlank()) {
    throw new IllegalArgumentException("El titulo no puede estar vacio");
}
```

**Validación del autor:**

Realiza una comprobación similar utilizando el getter del autor.

Si el autor está vacío o contiene únicamente espacios, lanza una excepción `IllegalArgumentException` con un mensaje que indique que el autor es obligatorio.

**Validación del año:**

Utiliza el getter del año de publicación para comprobar que sea mayor que cero.

Si no cumple esta condición, lanza una excepción `IllegalArgumentException` con un mensaje que indique que el año de publicación debe ser mayor que cero.

### 5.4. Guardar el libro

Una vez realizadas todas las validaciones:

1. Si alguna validación falla, el método debe detener su ejecución mediante la excepción correspondiente.
2. Si todas las validaciones son exitosas, utiliza el repositorio para almacenar el libro.

El método de registro debe ser el encargado de ejecutar este proceso de validación y almacenamiento.

---

## Etapa 6. Construir el controlador

Dentro del paquete `controller`, crea la clase `LibroController`.

Esta clase será la encargada de recibir las solicitudes HTTP provenientes de clientes como Postman y delegar las operaciones a la capa de servicio.

### 6.1. Configuración del controlador

1. Anota la clase con `@RestController`.
2. Utiliza `@RequestMapping` para establecer la ruta base `/libros`.
3. Declara un atributo privado y final de tipo `LibroService`.
4. Implementa un constructor que reciba el servicio.

### 6.2. Endpoint para consultar libros

Implementa un endpoint que permita consultar todos los libros registrados.

Requisitos:

- Utiliza `@GetMapping`.
- Debe responder a las solicitudes realizadas a `/libros`.
- Debe retornar una lista de libros.
- La consulta debe realizarse a través de la capa de servicio.

### 6.3. Endpoint para crear un libro

Implementa un endpoint que permita registrar un nuevo libro.

Requisitos:

- Utiliza `@PostMapping`.
- Debe recibir un objeto `Libro` mediante `@RequestBody`.
- Debe delegar el registro a la capa de servicio.
- Debe retornar un mensaje que indique que el libro fue creado exitosamente.

Si el servicio lanza una excepción por una validación fallida, el controlador deberá gestionar esa situación.

Para este ejercicio, utiliza un bloque `try-catch`:

- En el bloque `try`, invoca el método de registro del servicio.
- En el bloque `catch`, captura la excepción `IllegalArgumentException`.
- Cuando se produzca una excepción, retorna el mensaje contenido en la excepción para que el usuario pueda conocer el motivo por el cual el libro no pudo ser registrado.

---

## Etapa 7. Probar la aplicación desde Postman

Ejecuta la aplicación y verifica que los endpoints funcionen correctamente.

### Prueba 1. Consultar los libros

| Configuración | Valor                          |
| ------------- | ------------------------------ |
| Método        | GET                            |
| URL           | `http://localhost:8080/libros` |

La respuesta debe contener los libros inicializados en el repositorio.

### Prueba 2. Crear un libro válido

| Configuración | Valor                          |
| ------------- | ------------------------------ |
| Método        | POST                           |
| URL           | `http://localhost:8080/libros` |
| Body          | raw → JSON                     |

Utiliza el siguiente JSON:

```json
{
    "titulo": "El principito",
    "autor": "Antoine de Saint-Exupery",
    "anioPublicacion": 1943
}
```

La respuesta debe indicar que el libro fue creado exitosamente.

### Prueba 3. Crear un libro con título vacío

Utiliza el siguiente JSON:

```json
{
    "titulo": " ",
    "autor": "Antoine de Saint-Exupery",
    "anioPublicacion": 1943
}
```

La aplicación debe impedir el registro y mostrar el mensaje de validación correspondiente.

### Prueba 4. Crear un libro con autor vacío

Utiliza el siguiente JSON:

```json
{
    "titulo": "El principito",
    "autor": "",
    "anioPublicacion": 1943
}
```

La aplicación debe impedir el registro y mostrar el mensaje de validación correspondiente.

### Prueba 5. Crear un libro con año inválido

Utiliza el siguiente JSON:

```json
{
    "titulo": "El principito",
    "autor": "Antoine de Saint-Exupery",
    "anioPublicacion": 0
}
```

La aplicación debe impedir el registro y mostrar el mensaje de validación correspondiente.

### Prueba 6. Consultar nuevamente los libros

Realiza nuevamente la solicitud GET a:

`http://localhost:8080/libros`

Comprueba que los libros válidos se encuentren en la lista y que los registros rechazados por las validaciones no hayan sido almacenados.

---

## Etapa 8. Reflexión sobre la arquitectura

Después de completar el ejercicio, responde con tus propias palabras:

1. ¿Por qué el controlador no almacena directamente los libros?
2. ¿Cuál es la responsabilidad del repositorio en este proyecto?
3. ¿Por qué las validaciones se implementaron en el servicio y no en el controlador?
4. ¿Qué sucedería si se intentara almacenar un libro sin realizar las validaciones?
5. ¿Qué ventajas ofrece separar el proyecto en diferentes capas?
6. ¿Qué cambios tendrían que realizarse en el proyecto si posteriormente se quisiera reemplazar la lista en memoria por una base de datos?

---

## Resultado esperado

Al finalizar, deberás contar con una API REST desarrollada en Spring Boot que permita consultar y crear libros, utilizando una arquitectura en capas con separación de responsabilidades.

El proyecto deberá contar con:

- Un modelo que represente los libros.
- Un repositorio que almacene y consulte libros en memoria.
- Un servicio que gestione la lógica de negocio y valide los datos.
- Un controlador que exponga los endpoints HTTP.
- Pruebas realizadas desde Postman que demuestren el funcionamiento de la API y de sus validaciones.

**Importante:** La aplicación todavía no utiliza una base de datos. El objetivo de esta práctica es comprender cómo se relacionan las capas de una aplicación Spring Boot y cómo se incorpora la lógica de negocio antes de avanzar hacia la persistencia de datos.
