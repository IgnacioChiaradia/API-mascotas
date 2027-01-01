# 🐾 API REST de Adopción de Mascotas

API RESTful desarrollada en **Java** y **Spring Boot** orientada a gestionar el ciclo completo de adopción de mascotas, permitiendo administrar el catálogo de animales disponibles, registrar usuarios adoptantes y formalizar adopciones de manera segura.

---

## Descripción del proyecto

Este sistema backend provee los servicios necesarios para que un refugio o plataforma de adopción gestione su inventario de mascotas y procese solicitudes de adopción.

### Alcance funcional y técnico
* **Gestión de Mascotas:** Operaciones CRUD completas (`GET`, `POST`, `PUT`, `DELETE`) con filtrado por estado de disponibilidad y clasificación por tipo (`PERRO`, `GATO`, etc.).
* **Gestión de Usuarios:** Alta y consulta de adoptantes con normalización de datos y validación de unicidad por correo electrónico.
* **Proceso de Adopción:** Vinculación transaccional entre un usuario y una mascota disponible, garantizando la consistencia de los datos y evitando adopciones duplicadas frente a peticiones concurrentes.
* **Manejo global de excepciones:** Respuestas de error estandarizadas bajo el formato **RFC 9457 (`ProblemDetail`)** mediante `@RestControllerAdvice`.
* **Seguridad y observabilidad:** Preparado para autenticación mediante **Spring Security (HTTP Basic Auth)**, documentación interactiva con **OpenAPI / Swagger** y monitoreo de estado mediante **Spring Boot Actuator**.
* **Calidad y testing:** Pruebas unitarias de la capa web (`@WebMvcTest` + `MockMvc`) y de la lógica de negocio (`JUnit 5` + `Mockito`).

---

## Requisitos y ejecución

### Requisitos previos
* **Java JDK:** Versión 21 o superior.
* **Maven:** Versión 3.9+ (o uso del Maven Wrapper `./mvnw` incluido en el repositorio).
* **Base de datos:** H2 Database (en memoria / archivo local para desarrollo).

### Instalación y arranque
1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com<USUARIO>/<NOMBRE_DEL_REPOSITORIO>.git
   cd <NOMBRE_DEL_REPOSITORIO>
   ```

2. **Ejecutar la aplicación:**
   ```bash
   ./mvnw spring-boot:run
   ```
   La aplicación iniciará por defecto en `http://localhost:8080`.

3. **Ejecutar la suite de pruebas:**
   ```bash
   ./mvnw test
   ```

### URLs relevantes del entorno

| Recurso | URL | Descripción |
| :--- | :--- | :--- |
| **Base API** | `http://localhost:8080/api` | Punto de entrada principal de los recursos REST. |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` | Interfaz visual interactiva para probar los endpoints *(pendiente de habilitar)*. |
| **OpenAPI Docs (JSON)** | `http://localhost:8080/v3/api-docs` | Especificación técnica del contrato OpenAPI *(pendiente de habilitar)*. |
| **Consola H2** | `http://localhost:8080/h2-console` | Acceso web a la base de datos embebida H2 *(pendiente de habilitar)*. |
| **Actuator Health** | `http://localhost:8080/actuator/health` | Estado de salud de la aplicación y sus componentes *(pendiente de habilitar)*. |
| **Actuator Metrics** | `http://localhost:8080/actuator/metrics` | Métricas de rendimiento y uso de recursos *(pendiente de habilitar)*. |

> **Nota sobre seguridad (Basic Auth):** Una vez habilitado Spring Security, los endpoints protegidos requerirán credenciales configuradas en `application.properties` / `application.yml`.
> * **Usuario:** `<!-- TODO: Indicar usuario configurado o variable de entorno -->`
> * **Contraseña:** `<!-- TODO: Indicar forma de obtener/configurar la contraseña -->`

---

## Arquitectura y principios aplicados

El proyecto sigue una **arquitectura en capas** estrictamente desacoplada para facilitar la evolución del almacenamiento (desde estructuras concurrentes en memoria hacia persistencia relacional con Spring Data JPA) sin alterar la lógica de negocio ni los contratos HTTP:

```text
Controller (REST / Validación / Seguridad)
    ↓
Service (Reglas de negocio / Transaccionalidad / Concurrencia)
    ↓
Repository (Interfaces de acceso a datos / Spring Data JPA)
    ↓
Model (Entidades del dominio)
```

### Principios y patrones implementados
* **Separación de responsabilidades (SRP) e Inversión de dependencias (DIP):** Los controladores dependen únicamente de los servicios, y los servicios interactúan contra interfaces de repositorio.
* **Patrón DTO (Data Transfer Object):** Uso de `record` de Java inmutables (`CrearMascotaRequest`, `ActualizarMascotaDTO`, `MascotaDTO`, `RegistrarUsuarioDTO`, `AdopcionDTO`) para aislar el modelo de dominio de las representaciones JSON de entrada y salida.
* **Centralización de errores:** Uso de `@RestControllerAdvice` (`GlobalExceptionHandler`) para mapear excepciones de dominio (`MascotaNotFoundException`, `UsuarioNotFoundException`, `MascotaNoDisponibleException`, `CorreoDuplicadoException`) a códigos de estado HTTP semánticos (`400`, `404`, `409`).
* **Control de concurrencia:** Operaciones atómicas para garantizar que una mascota solo pueda ser adoptada una única vez bajo solicitudes simultáneas.

---

## Modelado de datos

El modelo relacional resuelve la relación **muchos a muchos** entre usuarios y mascotas mediante una entidad intermedia (`Adopcion`) que registra la trazabilidad histórica de cada evento:

```text
+------------------+       1       N +------------------+ N       1       +------------------+

|     USUARIO      |---------------->|     ADOPCION     |<----------------|     MASCOTA      |
+------------------+                 +------------------+                 +------------------+

| id (PK)          |                 | id (PK)          |                 | id (PK)          |
| nombre           |                 | mascota_id (FK)  |                 | nombre           |
| correoElectronico|                 | usuario_id (FK)  |                 | tipo_mascota_id  |
| telefono         |                 | fechaAdopcion    |                 | edad             |
+------------------+                 +------------------+                 | disponible       |
                                                                          +------------------+
                                                                                   | N
                                                                                   |
                                                                                   | 1
                                                                          +------------------+

                                                                          |   TIPO_MASCOTA   |
                                                                          +------------------+

                                                                          | id (PK)          |
                                                                          | nombre           |
                                                                          +------------------+
```

### Descripción de entidades
* **`Mascota`:** Representa al animal disponible para adopción (`id`, `nombre`, `tipoMascota`, `edad`, `disponible`).
* **`TipoMascota`:** Catálogo de especies soportadas (`PERRO`, `GATO`, etc.).
* **`Usuario`:** Representa a la persona adoptante (`id`, `nombre`, `correoElectronico`, `telefono`).
* **`Adopcion`:** Entidad asociativa con relación `ManyToOne` hacia `Mascota` y `Usuario`, más la fecha en que se concretó la adopción (`fechaAdopcion`).

---

## Endpoints de la API

### Mascotas (`/api/mascotas`)

| Método | Ruta | Descripción | Códigos de respuesta |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/mascotas` | Lista todas las mascotas. Admite filtro opcional `?disponible=true\|false`. | `200 OK`, `204 No Content` |
| `GET` | `/api/mascotas/{id}` | Obtiene el detalle de una mascota por su identificador. | `200 OK`, `404 Not Found` |
| `POST` | `/api/mascotas` | Registra una nueva mascota en el sistema. | `201 Created`, `400 Bad Request` |
| `PUT` | `/api/mascotas/{id}` | Actualiza los datos completos de una mascota existente. | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/api/mascotas/{id}` | Elimina una mascota por su identificador. | `204 No Content`, `404 Not Found` |

### Usuarios (`/api/usuarios`)

| Método | Ruta | Descripción | Códigos de respuesta |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/usuarios` | Registra un nuevo usuario adoptante. | `201 Created`, `400 Bad Request` |
| `GET` | `/api/usuarios` | Lista todos los usuarios registrados. | `200 OK`, `204 No Content` |

### Adopciones (`/api/adopciones`)

| Método | Ruta | Descripción | Códigos de respuesta |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/adopciones` | Registra la adopción de una mascota disponible por parte de un usuario. | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Ejemplos de peticiones y respuestas

<!-- TODO: Completar con ejemplos reales de JSON de Request y Response para cada endpoint -->

```http
### Crear una mascota
POST http://localhost:8080/api/mascotas
Content-Type: application/json

{
  "nombre": "Luna",
  "tipoMascotaId": 1,
  "edad": 2
}
```

```http
### Registrar una adopción
POST http://localhost:8080/api/adopciones
Content-Type: application/json

{
  "mascotaId": 1,
  "usuarioId": 1
}
```

---

## Estado de implementación

* [x] Endpoints REST para Mascotas, Usuarios y Adopciones.
* [x] Manejo global de excepciones con `ProblemDetail` (`400`, `404`, `409`).
* [x] Validación de datos de entrada con Jakarta Validation (`@Valid`).
* [x] Suite de pruebas unitarias para controladores y servicios.
* [ ] Persistencia relacional con Spring Data JPA y base de datos H2.
* [ ] Protección de endpoints con Spring Security (HTTP Basic Auth).
* [ ] Documentación interactiva con SpringDoc OpenAPI (Swagger).
* [ ] Monitoreo activo con Spring Boot Actuator (`health` y `metrics`).

---

## Evolución y mejoras planificadas

Para futuras iteraciones del proyecto se contemplan las siguientes ampliaciones funcionales y técnicas:

---

## Evolución y mejoras planificadas

Para futuras iteraciones del proyecto se contemplan las siguientes ampliaciones funcionales y técnicas:

1. **Validación avanzada de entradas:** Reglas personalizadas de negocio y sanitización estricta de formatos en todos los DTOs de entrada.
2. **CRUD completo de Usuarios:** Incorporar consulta individual (`GET /api/usuarios/{id}`), edición de perfil (`PUT /api/usuarios/{id}`) y baja lógica o física (`DELETE /api/usuarios/{id}`).
3. **Navegabilidad mediante HATEOAS:** Enriquecer las respuestas JSON con enlaces hipermedia (`_links`) utilizando Spring HATEOAS para facilitar el descubrimiento de acciones relacionadas (por ejemplo, enlazar una mascota disponible con su endpoint de adopción).
4. **Persistencia en base de datos externa:** Configurar perfiles de entorno (`application-prod.yml`) para conectar la API con motores relacionales productivos como **PostgreSQL** o **Supabase**.

---

## Autoría

Proyecto desarrollado por:

* **Ignacio Chiaradia** — [GitHub (@IgnacioChiaradia)](https://github.com)
* **Luis Bertel** — [GitHub (@lbertel)](https://github.com)