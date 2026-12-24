# Sistema de Gestión de Incidencias — Prueba Técnica BDO

![Java](https://img.shields.io/badge/Java-Spring_Boot-orange?style=flat-square&logo=spring)
![Frontend](https://img.shields.io/badge/Frontend-HTML5%20%7C%20CSS3%20%7C%20JS-blue?style=flat-square)
![Database](https://img.shields.io/badge/Database-H2_In--Memory-lightgrey?style=flat-square)
![OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger_UI-green?style=flat-square&logo=swagger)

Solución full-stack para la gestión del ciclo de vida de incidencias, compuesta por un **microservicio backend REST en Spring Boot** y un **frontend web nativo en HTML5, CSS3 y JavaScript**.

* 📘 **Documentación detallada del Backend:** [`MicroservicioBDO/README.md`](MicroservicioBDO/README.md)
* 📙 **Documentación detallada del Frontend:** [`UsuarioWebBDO/README.md`](UsuarioWebBDO/README.md)

---

## Tabla de Contenidos

1. [Cómo arrancar la aplicación](#-cómo-arrancar-la-aplicación)
2. [Decisiones técnicas principales](#-decisiones-técnicas-principales)
3. [Qué ha quedado pendiente / Mejoras futuras](#-qué-ha-quedado-pendiente--mejoras-futuras)
4. [Uso de Inteligencia Artificial (IA)](#-uso-de-inteligencia-artificial-ia)
5. [Autor](#-autor)

---

## Cómo arrancar la aplicación y ejecutar los tests

### Requisitos Previos
* **JDK** instalado y configurado en el `PATH`.
* No es necesario instalar Gradle globalmente (el proyecto incluye **Gradle Wrapper**).

### 1. Arrancar el Backend y ejecutar tests (un solo comando)

Desde la carpeta `MicroservicioBDO`:

* **En Windows (CMD / PowerShell):**
  ```cmd
  cd MicroservicioBDO
  .\gradlew.bat clean build && .\gradlew.bat bootRun
  ```

*(Si tienes otra version de JDK instalada, es preferible ejecutar el comando ./gradlew clean bootJar desde la terminal del IDE ya que en el proyecto está configurado el JDK 17).*

Una vez arrancado:
* **API Base:** `http://localhost:8080/bdo/api/incidencias`
* **Swagger UI:** `http://localhost:8080/bdo/swagger-ui.html`
* **OpenAPI JSON:** `http://localhost:8080/bdo/api-docs`

### 2. Ejecutar únicamente los tests
```cmd
cd MicroservicioBDO
.\gradlew.bat test
```

### 3. Abrir el Frontend
Con el backend levantado en `http://localhost:8080`, abre el archivo `frontend/index.html`.

---

## Decisiones técnicas principales

1. **Arquitectura en capas con DTOs y Mappers:**
   Se ha separado claramente `entity`, `dto`, `mapper`, `repository`, `service` y `controller` para no exponer las entidades JPA directamente hacia el exterior, facilitar el mantenimiento y permitir evolucionar el modelo sin romper el contrato de la API.
2. **Base de datos H2 en memoria (`schema.sql`):**
   Permite que la prueba técnica se arranque y verifique en cualquier entorno con un solo comando, sin dependencias de infraestructura externa (Docker o motores SQL locales).
3. **Estandarización de respuestas y manejo global de errores:**
   * Todas las respuestas exitosas se devuelven envueltas en `WrapperResponse<T>` (`data`, `ok`, `message`).
   * Los errores se centralizan en `GlobalExceptionHandler` devolviendo `ErrorResponse` con el código HTTP adecuado (`400 Bad Request` para validaciones y formatos inválidos, `404 Not Found` para recursos inexistentes y `409 Conflict` para violaciones de reglas de negocio).
4. **Reglas de negocio e idempotencia en el servicio:**
   * Toda incidencia nueva nace en estado `ABIERTA`, independientemente del valor recibido.
   * No se permite reabrir ni modificar una incidencia en estado `CERRADA` (`MyBusinessException` → `409`).
   * El cierre repetido (`CERRADA -> CERRADA`) es **idempotente**: devuelve `200 OK` sin error y evita una escritura innecesaria en base de datos.
5. **Documentación con Springdoc OpenAPI:**
   Cada endpoint en `IncidenciaController` documenta su contrato y códigos de respuesta (incluyendo `ErrorResponse`), facilitando la prueba manual desde Swagger UI.
6. **Frontend nativo (HTML/CSS/JS):**
   No se han usado frameworks (React o Angular) para mantener la solución ligera, directa y sin necesidad de instalación de `node_modules`. Incluye scroll interno para el listado, alertas separadas por sección y filtrado por texto (mínimo 3 caracteres) y estado sin recargar la página.

---

## Qué ha quedado pendiente / Mejoras futuras

Con más tiempo de desarrollo, las siguientes mejoras aportarían mayor robustez y escalabilidad:

* **Persistencia real y migraciones:** Sustituir H2 en memoria por PostgreSQL o MySQL, añadiendo **Flyway** o **Liquibase** para el control de versiones del esquema.
* **Seguridad y autenticación:** Incorporar **Spring Security + JWT** con roles (por ejemplo, `ADMIN`, `AGENTE`, `USUARIO`).
* **Auditoría:** Añadir registros de auditoría en las funcionalidades de control de incidencias (registrar cada movimiento, tipo de solictiud, hora y usuario que lo ejecuta). Adicionalmente, exponer un servicio con seguridad de ADMIN para que devuelva la totalidad de los registros de auditoria realizados.
* **Paginación y ordenación:** Añadir soporte de `Pageable` en `GET /bdo/api/incidencias` y filtros combinables desde servidor (prioridad, usuario, rango de fechas, búsqueda por texto).
* **Módulo de gestión de usuarios:** Exponer endpoints CRUD para `Usuario` y cargar dinámicamente el desplegable de usuarios asignables en el formulario del frontend en lugar de introducir el ID manualmente.
* **Testing adicional y CI/CD:** Ampliar la cobertura con tests de controlador (`@WebMvcTest` / `MockMvc`) y pruebas end-to-end para el frontend, además de contenedorizar el backend con un `Dockerfile` y `docker-compose.yml`.

---

## Uso de Inteligencia Artificial (IA)

Durante el desarrollo de esta prueba técnica me he apoyado en herramientas de IA como **asistente de productividad, revisión y documentación**:

* **Documentación (OpenAPI y READMEs):** Apoyo en la revisión de anotaciones de Springdoc (`@Operation`, `@ApiResponses`, `@Parameter`, enlazado de `ErrorResponse`) y en la redacción y estructuración de los `README.md` de los módulos y del proyecto general.
* **Frontend:** Adaptación inicial de la plantilla HTML/CSS/JS existente (procedente de un proyecto previo) con intencioón de simplificar el contenido y los estilos aplicados.
* **Revisión de código y buenas prácticas:** Contraste de casos borde para las pruebas, preparación de los tests unitarios para contemplar todas las posibilidades del servicio backend.

Todas las decisiones de arquitectura, reglas de negocio, diseño de la API, pruebas finales y validación del funcionamiento han sido revisadas y ajustadas personalmente.

---

## 👤 Autor

**Josep Oriol Borras Garcia** — *Senior Java Backend Developer | Retail & Payment Systems Consultant*
* GitHub: [@oriolbg](https://github.com/oriolbg)
* LinkedIn: [linkedin.com/in/oriolborras](https://www.linkedin.com/in/oriolborras/)
