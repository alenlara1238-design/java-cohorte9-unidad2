# Relaciones entre entidades con Spring Boot y JPA

## 1. Introducción

En una aplicación desarrollada con Spring Boot y Spring Data JPA, las
entidades representan objetos del dominio y se relacionan entre sí para
reflejar las asociaciones que existen en el problema que estamos
modelando.

Por ejemplo, en una aplicación académica podemos tener estudiantes,
matrículas, cursos y profesores. Un estudiante puede tener varias
matrículas; una matrícula corresponde a un estudiante; un curso puede
tener muchos estudiantes y un estudiante puede matricularse en varios
cursos.

JPA permite expresar estas relaciones mediante anotaciones. Hibernate,
como implementación habitual de JPA, utiliza esa información para
relacionar los objetos Java con las tablas de la base de datos.

Es importante distinguir dos niveles:

-   **Relación en el modelo de objetos:** indica cómo un objeto Java
    puede referenciar a otro.
-   **Relación en la base de datos:** se implementa mediante claves
    foráneas y, en algunos casos, tablas intermedias.

Las anotaciones de JPA conectan ambos niveles.

## 2. Conceptos fundamentales

### 2.1. Entidad

Una entidad es una clase Java persistente, normalmente asociada a una
tabla.

``` java
@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String correo;

    public Estudiante() {
    }

    // Getters y setters
}
```

-   `@Entity` indica que la clase es una entidad JPA.
-   `@Table` permite especificar el nombre de la tabla.
-   `@Id` identifica la clave primaria.
-   `@GeneratedValue` define cómo se genera el identificador.

### 2.2. Clave primaria y clave foránea

-   **Clave primaria (PK):** identifica de manera única cada fila de una
    tabla.
-   **Clave foránea (FK):** referencia la clave primaria de otra tabla y
    permite establecer una relación entre registros.

Por ejemplo, una tabla `matriculas` puede tener una columna
`estudiante_id` que referencia `estudiantes.id`.

``` sql
CREATE TABLE estudiantes (
    id BIGINT PRIMARY KEY,
    nombre VARCHAR(100)
);

CREATE TABLE matriculas (
    id BIGINT PRIMARY KEY,
    fecha DATE,
    estudiante_id BIGINT REFERENCES estudiantes(id)
);
```

La clave foránea se ubica normalmente en la tabla que representa el lado
"muchos" de una relación uno-a-muchos. En una relación uno-a-uno se
ubica en uno de los lados, según el diseño. En una relación
muchos-a-muchos se utiliza normalmente una tabla intermedia.

### 2.3. Cardinalidad

La cardinalidad expresa cuántas instancias de una entidad pueden
asociarse con instancias de otra entidad.

Las cardinalidades habituales son:

1.  Uno a uno (One-to-One).
2.  Uno a muchos (One-to-Many).
3.  Muchos a uno (Many-to-One).
4.  Muchos a muchos (Many-to-Many).

`One-to-Many` y `Many-to-One` describen los dos extremos de una misma
relación desde perspectivas distintas.

## 3. Relación unidireccional y bidireccional

La cardinalidad y la dirección de navegación son conceptos diferentes.

### 3.1. Relación unidireccional

La relación se declara en una sola entidad. Desde esa entidad se puede
navegar hacia la otra, pero no necesariamente al contrario.

Ejemplo: una matrícula conoce al estudiante al que pertenece, pero el
objeto `Estudiante` no mantiene una colección de matrículas.

``` java
@Entity
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fecha;

    @ManyToOne
    @JoinColumn(name = "estudiante_id")
    private Estudiante estudiante;

    // Constructor, getters y setters
}
```

La entidad `Estudiante` no necesita declarar un atributo
`List<Matricula>` para que la clave foránea y la relación existan en la
base de datos.

Las matrículas de un estudiante pueden consultarse mediante un
repositorio:

``` java
public interface MatriculaRepository
        extends JpaRepository<Matricula, Long> {

    List<Matricula> findByEstudianteId(Long estudianteId);
}
```

**Ventajas:**

-   Modelo de objetos más sencillo.
-   Menos referencias entre entidades.
-   Menor riesgo de ciclos al serializar objetos a JSON.
-   Es adecuada cuando la navegación desde un lado no es necesaria.

### 3.2. Relación bidireccional

La relación se declara en ambas entidades. Cada objeto puede navegar
hacia el otro.

Ejemplo: un departamento conoce sus empleados y cada empleado conoce su
departamento.

En `Departamento`:

``` java
@OneToMany(mappedBy = "departamento")
private List<Empleado> empleados = new ArrayList<>();
```

En `Empleado`:

``` java
@ManyToOne
@JoinColumn(name = "departamento_id")
private Departamento departamento;
```

Ahora se puede navegar en ambas direcciones:

``` java
empleado.getDepartamento();
departamento.getEmpleados();
```

**Ventajas:**

-   Facilita navegar desde cualquiera de los dos extremos.
-   Puede ser útil cuando los casos de uso necesitan consultar la
    colección desde la entidad principal.

**Precauciones:**

-   Hay que mantener coherentes ambos lados de la relación en memoria.
-   Puede complicar la serialización JSON.
-   Puede producir consultas adicionales o cargas inesperadas si no se
    planifica la estrategia de carga.
-   No es obligatorio hacer bidireccional una relación solo porque
    exista una relación en la base de datos.

### 3.3. ¿Qué significa `mappedBy`?

En una relación bidireccional, `mappedBy` se utiliza en el lado inverso
para indicar qué atributo de la otra entidad administra la relación.

``` java
@OneToMany(mappedBy = "departamento")
private List<Empleado> empleados;
```

En este ejemplo, `"departamento"` es el nombre exacto del atributo Java
que aparece en `Empleado`:

``` java
private Departamento departamento;
```

No es el nombre de la columna SQL. Si la columna se llama
`departamento_id`, el valor de `mappedBy` sigue siendo `"departamento"`.

El lado que contiene la referencia y define la clave foránea con
`@JoinColumn` es normalmente el **lado propietario** de la relación. El
lado que utiliza `mappedBy` es el **lado inverso**.

## 4. Relación uno a uno (`@OneToOne`)

Una instancia de una entidad se asocia con, como máximo, una instancia
de la otra entidad, y viceversa.

Ejemplo: una persona tiene un único pasaporte y cada pasaporte
corresponde a una única persona.

### 4.1. Unidireccional

La entidad `Pasaporte` mantiene la referencia a `Persona`:

``` java
@Entity
public class Pasaporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numero;

    @OneToOne
    @JoinColumn(name = "persona_id", unique = true)
    private Persona persona;
}
```

La columna `persona_id` es una clave foránea. La restricción
`unique = true` ayuda a garantizar que una persona no aparezca asociada
a varios pasaportes desde esa tabla.

La entidad `Persona` no necesita tener un atributo `Pasaporte`.

### 4.2. Bidireccional

En `Pasaporte`:

``` java
@OneToOne
@JoinColumn(name = "persona_id", unique = true)
private Persona persona;
```

En `Persona`:

``` java
@OneToOne(mappedBy = "persona")
private Pasaporte pasaporte;
```

En este caso, `Pasaporte` es el lado propietario porque contiene la
columna de unión. `Persona` es el lado inverso.

### 4.3. ¿Dónde se coloca la clave foránea?

En una relación uno-a-uno, la clave foránea puede estar en cualquiera de
las dos tablas, según las reglas del dominio y el diseño. La columna
debe tener una restricción de unicidad para representar correctamente el
máximo de una asociación.

La ubicación determina cuál entidad es el lado propietario en JPA.

## 5. Relación uno a muchos (`@OneToMany`)

Una instancia de una entidad puede estar asociada con varias instancias
de otra entidad.

Ejemplo: un departamento puede tener muchos empleados; cada empleado
pertenece a un departamento.

En la base de datos, la clave foránea se ubica normalmente en la tabla
del lado "muchos": `empleados.departamento_id`.

### 5.1. Unidireccional

Si se necesita navegar desde `Departamento` hacia sus empleados, pero no
desde `Empleado` hacia `Departamento`, se puede modelar así:

``` java
@Entity
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @OneToMany
    @JoinColumn(name = "departamento_id")
    private List<Empleado> empleados = new ArrayList<>();
}
```

En este mapeo unidireccional, `@JoinColumn` define la columna de unión
que se utiliza en la tabla de empleados. La columna sigue estando en el
lado "muchos" de la base de datos.

Otra posibilidad es modelar la relación desde `Empleado` mediante
`@ManyToOne` y consultar la colección con un repositorio. No es
necesario que exista una colección en `Departamento`.

### 5.2. Bidireccional

En `Departamento`:

``` java
@OneToMany(mappedBy = "departamento")
private List<Empleado> empleados = new ArrayList<>();
```

En `Empleado`:

``` java
@ManyToOne
@JoinColumn(name = "departamento_id")
private Departamento departamento;
```

En este mapeo, `Empleado` es el lado propietario. `Departamento` es el
lado inverso.

### 5.3. ¿Por qué la clave foránea está en el lado "muchos"?

Porque cada empleado necesita almacenar a qué departamento pertenece.
Así, muchos registros de empleados pueden contener el mismo
`departamento_id`.

No sería práctico guardar una lista de identificadores de empleados en
una sola columna del departamento. Las relaciones relacionales se
representan mediante valores atómicos y claves foráneas.

## 6. Relación muchos a uno (`@ManyToOne`)

Muchas instancias de una entidad pueden estar asociadas con una misma
instancia de otra entidad.

Es la perspectiva contraria de `@OneToMany`.

Ejemplo: muchos empleados pertenecen a un departamento.

``` java
@Entity
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @ManyToOne
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;
}
```

`@ManyToOne` es una relación muy común y puede utilizarse por sí sola,
sin declarar `@OneToMany` en la otra entidad.

Esto permite una relación unidireccional desde el empleado hacia el
departamento.

La clave foránea está en la tabla `empleados`, porque cada fila de
empleado almacena el identificador del departamento al que pertenece.

## 7. Relación muchos a muchos (`@ManyToMany`)

Varias instancias de una entidad pueden asociarse con varias instancias
de otra.

Ejemplo: un estudiante puede inscribirse en varios cursos y un curso
puede tener varios estudiantes.

En una base de datos relacional, esta relación se representa normalmente
mediante una tabla intermedia.

### 7.1. Unidireccional

Si solo se necesita navegar desde `Estudiante` hacia sus cursos:

``` java
@Entity
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @ManyToMany
    @JoinTable(
        name = "estudiante_curso",
        joinColumns = @JoinColumn(name = "estudiante_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private Set<Curso> cursos = new HashSet<>();
}
```

La tabla intermedia `estudiante_curso` contiene dos claves foráneas:

-   `estudiante_id`, que referencia a `estudiantes`.
-   `curso_id`, que referencia a `cursos`.

Se recomienda usar `Set` cuando no se necesitan elementos duplicados en
la colección.

### 7.2. Bidireccional

En `Estudiante`:

``` java
@ManyToMany
@JoinTable(
    name = "estudiante_curso",
    joinColumns = @JoinColumn(name = "estudiante_id"),
    inverseJoinColumns = @JoinColumn(name = "curso_id")
)
private Set<Curso> cursos = new HashSet<>();
```

En `Curso`:

``` java
@ManyToMany(mappedBy = "cursos")
private Set<Estudiante> estudiantes = new HashSet<>();
```

La entidad que declara `@JoinTable` es el lado propietario. La otra
utiliza `mappedBy`.

### 7.3. ¿Cuándo conviene evitar `@ManyToMany`?

Si la relación tiene atributos propios, por ejemplo:

-   Fecha de inscripción.
-   Calificación.
-   Estado de matrícula.
-   Observaciones.

Es preferible crear una entidad intermedia, como `Matricula`, y modelar
dos relaciones:

-   `Estudiante` uno-a-muchos `Matricula`.
-   `Curso` uno-a-muchos `Matricula`.

Así, la tabla intermedia deja de ser solamente una unión técnica y se
convierte en una entidad del dominio.

## 8. Resumen de cardinalidades y anotaciones

  Cardinalidad      Anotación       Ejemplo
  ----------------- --------------- --------------------------
  Uno a uno         `@OneToOne`     Persona y pasaporte
  Uno a muchos      `@OneToMany`    Departamento y empleados
  Muchos a uno      `@ManyToOne`    Empleados y departamento
  Muchos a muchos   `@ManyToMany`   Estudiantes y cursos

Las anotaciones expresan la cardinalidad desde la perspectiva de la
entidad donde se declaran. Una relación uno-a-muchos y su extremo
muchos-a-uno pueden formar parte de la misma asociación bidireccional,
pero no es obligatorio declarar ambos extremos.

## 9. `@JoinColumn` y `@JoinTable`

### 9.1. `@JoinColumn`

Se utiliza para especificar una columna de unión, normalmente una clave
foránea.

``` java
@ManyToOne
@JoinColumn(name = "departamento_id")
private Departamento departamento;
```

-   `name`: nombre de la columna de unión en la tabla de la entidad
    propietaria.
-   `referencedColumnName`: columna referenciada en la otra tabla. Si se
    omite, normalmente se utiliza la clave primaria.

### 9.2. `@JoinTable`

Se utiliza para configurar una tabla intermedia, especialmente en
relaciones muchos-a-muchos y en algunos mapeos uno-a-uno o uno-a-muchos.

``` java
@ManyToMany
@JoinTable(
    name = "estudiante_curso",
    joinColumns = @JoinColumn(name = "estudiante_id"),
    inverseJoinColumns = @JoinColumn(name = "curso_id")
)
private Set<Curso> cursos = new HashSet<>();
```

-   `name`: nombre de la tabla intermedia.
-   `joinColumns`: columna o columnas que referencian a la entidad
    propietaria.
-   `inverseJoinColumns`: columna o columnas que referencian a la
    entidad relacionada.

## 10. Lado propietario y lado inverso

En relaciones bidireccionales, JPA necesita saber qué lado controla la
escritura de la asociación en la base de datos.

-   **Lado propietario:** define la columna de unión o la tabla
    intermedia.
-   **Lado inverso:** utiliza `mappedBy` para referirse al atributo del
    lado propietario.

Por ejemplo:

``` java
// En Empleado: lado propietario
@ManyToOne
@JoinColumn(name = "departamento_id")
private Departamento departamento;
```

``` java
// En Departamento: lado inverso
@OneToMany(mappedBy = "departamento")
private List<Empleado> empleados = new ArrayList<>();
```

Al trabajar con relaciones bidireccionales conviene actualizar ambos
lados en memoria:

``` java
public void agregarEmpleado(Empleado empleado) {
    empleados.add(empleado);
    empleado.setDepartamento(this);
}
```

La asignación en `empleado.setDepartamento(this)` actualiza el lado
propietario. Mantener ambos lados sincronizados evita que el estado de
los objetos Java sea inconsistente.

## 11. Operaciones en cascada (`CascadeType`)

La cascada determina si ciertas operaciones realizadas sobre una entidad
se propagan a las entidades relacionadas.

**La cascada no define la cardinalidad ni crea por sí sola la
relación.** Tampoco significa que todas las operaciones de la base de
datos se propaguen automáticamente.

Los valores principales son:

  -----------------------------------------------------------------------
  Tipo                                Significado
  ----------------------------------- -----------------------------------
  `PERSIST`                           Propaga la operación de
                                      persistencia de una entidad nueva.

  `MERGE`                             Propaga la operación de fusión o
                                      actualización del estado de
                                      entidades.

  `REMOVE`                            Propaga la eliminación.

  `REFRESH`                           Propaga la recarga del estado desde
                                      la base de datos.

  `DETACH`                            Propaga la separación del contexto
                                      de persistencia.

  `ALL`                               Incluye todos los tipos anteriores.
  -----------------------------------------------------------------------

Ejemplo:

``` java
@OneToMany(
    mappedBy = "departamento",
    cascade = {CascadeType.PERSIST, CascadeType.MERGE}
)
private List<Empleado> empleados = new ArrayList<>();
```

En este caso, las operaciones `PERSIST` y `MERGE` realizadas sobre el
departamento pueden propagarse a sus empleados relacionados.

### 11.1. ¿Qué sucede si no se configura `cascade`?

El valor predeterminado es no propagar operaciones.

Por ejemplo, guardar un departamento no implica guardar automáticamente
los empleados nuevos que estén asociados a él. Esos empleados deben
persistirse explícitamente, o debe configurarse la cascada apropiada.

``` java
departamentoRepository.save(departamento);
empleadoRepository.save(empleado);
```

Esto es una simplificación conceptual: el comportamiento concreto
también depende del estado de las entidades y de las operaciones
ejecutadas dentro del contexto de persistencia.

### 11.2. ¿Qué significa `CascadeType.ALL`?

Equivale a configurar:

``` java
cascade = {
    CascadeType.PERSIST,
    CascadeType.MERGE,
    CascadeType.REMOVE,
    CascadeType.REFRESH,
    CascadeType.DETACH
}
```

Hay que utilizarlo con criterio. Por ejemplo, eliminar un departamento
no necesariamente debería eliminar a todos sus empleados. La cascada
debe responder a las reglas del dominio, no utilizarse por costumbre.

### 11.3. Cascada y clave foránea son conceptos diferentes

-   La clave foránea establece la relación y ayuda a preservar la
    integridad referencial.
-   La cascada de JPA propaga operaciones del ciclo de vida entre
    entidades relacionadas.
-   La cascada de JPA no es lo mismo que `ON DELETE CASCADE` de SQL. Son
    mecanismos distintos.

## 12. `orphanRemoval`

`orphanRemoval = true` permite que JPA elimine una entidad dependiente
cuando se la desvincula de la relación, según las reglas de la
asociación y el contexto de persistencia.

Ejemplo:

``` java
@OneToMany(
    mappedBy = "departamento",
    orphanRemoval = true
)
private List<Empleado> empleados = new ArrayList<>();
```

Si un empleado se retira de la colección y se sincroniza el contexto de
persistencia, JPA puede eliminar ese registro dependiente.

No debe confundirse con `CascadeType.REMOVE`:

-   `CascadeType.REMOVE`: propaga la eliminación cuando se elimina la
    entidad de origen.
-   `orphanRemoval = true`: permite eliminar al dependiente cuando se lo
    desvincula de la relación.

Es apropiado para relaciones de composición en las que el elemento
dependiente no tiene sentido sin su entidad principal. No debe
utilizarse indiscriminadamente en entidades que necesitan conservar su
identidad o historial.

## 13. Estrategias de carga: `FetchType.LAZY` y `FetchType.EAGER`

Las estrategias de carga determinan cuándo JPA obtiene de la base de
datos las entidades relacionadas.

### 13.1. `FetchType.LAZY`

La entidad relacionada se obtiene cuando se accede a ella, siempre que
el contexto de persistencia lo permita.

``` java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "departamento_id")
private Departamento departamento;
```

Es útil para evitar cargar información relacionada que no se necesita en
una operación.

### 13.2. `FetchType.EAGER`

La asociación se debe cargar de forma anticipada según el contrato de
JPA. El proveedor puede resolverlo mediante una consulta con unión u
otras consultas.

``` java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "departamento_id")
private Departamento departamento;
```

### 13.3. Valores predeterminados de JPA

-   `@ManyToOne`: `EAGER`.
-   `@OneToOne`: `EAGER`.
-   `@OneToMany`: `LAZY`.
-   `@ManyToMany`: `LAZY`.

Es posible configurar explícitamente `fetch` cuando se necesita otro
comportamiento.

`LAZY` no garantiza que nunca se consulte la relación: se consultará
cuando se acceda a ella y puede producir problemas si se intenta acceder
después de cerrar el contexto de persistencia. Conviene diseñar las
consultas y los límites transaccionales teniendo en cuenta este
comportamiento.

## 14. Relaciones JPA y respuestas JSON

Una entidad JPA no siempre es el mejor objeto para devolver directamente
desde un controlador REST.

En relaciones bidireccionales, una serialización directa puede producir
ciclos:

1.  Se serializa un departamento.
2.  Se serializan sus empleados.
3.  Cada empleado contiene el departamento.
4.  Se vuelve a intentar serializar el departamento y el ciclo continúa.

Algunas alternativas son:

-   Utilizar DTOs para definir explícitamente qué información se
    devuelve.
-   Usar anotaciones de Jackson como `@JsonIgnore` o
    `@JsonManagedReference` y `@JsonBackReference`, cuando correspondan.
-   Diseñar endpoints específicos para consultar los recursos
    relacionados.

Los DTOs suelen ser una alternativa clara para aplicaciones que van
creciendo, porque desacoplan el modelo de persistencia del contrato de
la API.

## 15. Consultar relaciones mediante Spring Data JPA

No es obligatorio tener una colección en una entidad para consultar
registros relacionados.

Ejemplo: si `Empleado` tiene una propiedad `departamento`, se puede
declarar:

``` java
public interface EmpleadoRepository
        extends JpaRepository<Empleado, Long> {

    List<Empleado> findByDepartamentoId(Long departamentoId);
}
```

Spring Data JPA interpreta el nombre del método y genera la consulta
correspondiente.

También se pueden utilizar métodos derivados, consultas JPQL con
`@Query` o consultas SQL nativas cuando el caso lo requiera.

## 16. Buenas prácticas

1.  Modelar primero las reglas del dominio y después elegir las
    anotaciones.
2.  No declarar relaciones bidireccionales si no se necesita navegar en
    ambas direcciones.
3.  Identificar correctamente el lado propietario de cada relación
    bidireccional.
4.  Ubicar las claves foráneas según la cardinalidad y el diseño
    relacional.
5.  Utilizar `CascadeType` únicamente cuando la propagación de
    operaciones tenga sentido para el dominio.
6.  Tener especial cuidado con `CascadeType.REMOVE` y `orphanRemoval`.
7.  Revisar las estrategias de carga para evitar consultas innecesarias.
8.  Evitar exponer directamente entidades complejas en las respuestas
    JSON cuando se necesite controlar el contrato de la API.
9.  En relaciones muchos-a-muchos con atributos propios, considerar una
    entidad intermedia explícita.
10. Recordar que las restricciones de la base de datos también son
    necesarias para proteger la integridad de los datos.

------------------------------------------------------------------------

# 17. Ejercicio práctico de aplicación

## Sistema de gestión académica

Desarrollar una API REST con Spring Boot, Spring Data JPA y PostgreSQL
para administrar una institución educativa.

El sistema debe manejar las siguientes entidades:

### Entidades

**Profesor**

-   id
-   nombre
-   correo

**Curso**

-   id
-   nombre
-   intensidadHoraria

**Estudiante**

-   id
-   nombre
-   correo

**Inscripcion**

-   id
-   fechaInscripcion
-   calificacion
-   estado

### Reglas del dominio

1.  Un profesor puede orientar varios cursos, pero cada curso tiene un
    profesor responsable.
2.  Un estudiante puede realizar varias inscripciones.
3.  Cada inscripción corresponde a un único estudiante.
4.  Un curso puede tener varias inscripciones.
5.  Cada inscripción corresponde a un único curso.
6.  Una inscripción debe almacenar su fecha, calificación y estado.

### Parte A. Diseño de las relaciones

Antes de escribir código:

1.  Identificar la cardinalidad entre Profesor y Curso.
2.  Identificar la cardinalidad entre Estudiante e Inscripcion.
3.  Identificar la cardinalidad entre Curso e Inscripcion.
4.  Determinar en qué tablas deben quedar las claves foráneas.
5.  Decidir qué relaciones serán unidireccionales y cuáles
    bidireccionales.
6.  Justificar cada decisión.

**Pista:** no es necesario modelar Estudiante y Curso con una relación
`@ManyToMany` directa. La entidad `Inscripcion` representa la asociación
y contiene información propia.

### Parte B. Implementación de entidades

Crear las cuatro entidades utilizando:

-   `@Entity`.
-   `@Id`.
-   `@GeneratedValue`.
-   `@ManyToOne`.
-   `@OneToMany`, cuando sea necesario.
-   `@JoinColumn`.
-   `mappedBy`, cuando exista una relación bidireccional.

No es obligatorio utilizar relaciones bidireccionales. La decisión debe
justificarse.

### Parte C. Repositorios

Crear los repositorios correspondientes extendiendo `JpaRepository`.

Agregar métodos derivados para:

-   Buscar cursos por profesor.
-   Buscar inscripciones por estudiante.
-   Buscar inscripciones por curso.
-   Buscar inscripciones por estado.

### Parte D. Servicios

Implementar operaciones para:

1.  Registrar profesores.
2.  Registrar cursos asociados a profesores existentes.
3.  Registrar estudiantes.
4.  Inscribir estudiantes en cursos existentes.
5.  Consultar las inscripciones de un estudiante.
6.  Consultar los estudiantes inscritos en un curso.

### Parte E. Controladores

Exponer los servicios mediante endpoints REST utilizando:

-   `@RestController`.
-   `@RequestMapping`.
-   `@PostMapping`.
-   `@GetMapping`.
-   `@PathVariable`.
-   `@RequestBody`.
-   `ResponseEntity`.

### Parte F. Experimentación con cascadas

Realizar dos pruebas:

1.  Guardar una entidad principal con entidades relacionadas nuevas, sin
    configurar cascada.
2.  Repetir la operación utilizando `CascadeType.PERSIST`.

Explicar las diferencias observadas.

No utilizar `CascadeType.ALL` sin justificar por qué todas las
operaciones deberían propagarse.

### Parte G. Preguntas de análisis

Responder:

1.  ¿Por qué la clave foránea de Curso se encuentra en la tabla de
    cursos y no en profesores?
2.  ¿Por qué Inscripcion necesita relacionarse con Estudiante y Curso?
3.  ¿Qué ventajas tiene utilizar una entidad intermedia en lugar de una
    relación muchos-a-muchos directa?
4.  ¿Qué diferencia existe entre `mappedBy` y `@JoinColumn`?
5.  ¿Qué sucedería si se elimina un estudiante que tiene inscripciones?
6.  ¿Cuándo sería conveniente utilizar una relación bidireccional?
7.  ¿Qué riesgos puede tener utilizar `CascadeType.REMOVE` en este
    sistema?

### Resultado esperado

Al finalizar, el estudiante debe ser capaz de:

-   Identificar las cardinalidades de un modelo de dominio.
-   Traducir las relaciones del modelo a entidades JPA.
-   Ubicar correctamente las claves foráneas.
-   Diferenciar relaciones unidireccionales y bidireccionales.
-   Comprender el lado propietario y el lado inverso.
-   Utilizar correctamente `CascadeType`.
-   Consultar entidades relacionadas mediante Spring Data JPA.
-   Construir una API REST organizada en capas.

------------------------------------------------------------------------

## 18. Conclusión

Las relaciones entre entidades permiten representar en Java las
asociaciones que existen entre los elementos de un sistema.

La elección de `@OneToOne`, `@OneToMany`, `@ManyToOne` o `@ManyToMany`
depende de las reglas del dominio y de la cardinalidad de la relación.

Por otra parte, decidir si una relación será unidireccional o
bidireccional depende de las necesidades de navegación del modelo de
objetos. No todas las relaciones de la base de datos necesitan estar
declaradas en ambas entidades.

Finalmente, características como `mappedBy`, `@JoinColumn`,
`@JoinTable`, `CascadeType` y `orphanRemoval` permiten controlar cómo
JPA administra las asociaciones y las operaciones sobre las entidades
relacionadas.
