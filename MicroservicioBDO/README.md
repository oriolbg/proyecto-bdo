# API Gestión de Incidencias — Microservicio Backend (BDO)

![Java](https://img.shields.io/badge/Java-Spring_Boot-orange?style=flat-square&logo=spring)
![Database](https://img.shields.io/badge/Database-H2_In--Memory-blue?style=flat-square)
![API Docs](https://img.shields.io/badge/OpenAPI-Swagger_UI-green?style=flat-square&logo=swagger)

Microservicio REST desarrollado en **Java y Spring Boot** para la gestión del ciclo de vida de incidencias (consulta con filtrado, creación y actualización de estado). Forma parte de la prueba técnica de **BDO**, diseñado bajo una arquitectura en capas limpia, con validación de reglas de negocio, manejo centralizado de excepciones, documentación interactiva con OpenAPI/Swagger y cobertura de pruebas unitarias y de integración.

---

## Tabla de Contenidos

1. [Visión General del Proyecto](#-visión-general-del-proyecto)
2. [Decisiones Técnicas y de Negocio](#-decisiones-técnicas-y-de-negocio)
3. [Stack Tecnológico](#-stack-tecnológico)
4. [Estructura del Proyecto](#-estructura-del-proyecto)
5. [Endpoints de la API](#-endpoints-de-la-api)
6. [Requisitos e Instalación](#-requisitos-e-instalación)
7. [Autor](#-autor)

---

## Visión General del Dominio

El microservicio centraliza la operativa básica de un sistema de tickets/incidencias:

* **Consulta y filtrado:** Listado completo de incidencias o filtrado opcional por estado (`ABIERTA`, `EN_CURSO`, `CERRADA`).
* **Alta de incidencias:** Registro de nuevas incidencias con prioridad (`BAJA`, `MEDIA`, `ALTA`) y asignación opcional a un usuario existente.
* **Transición de estados:** Actualización controlada del estado de una incidencia garantizando la integridad de las reglas de negocio.

```text
  [ Cliente / Frontend ]
             │  (HTTP / JSON + CORS /bdo/api/**)
             ▼
  [ IncidenciaController ] ──► [ GlobalExceptionHandler ] (400 / 404 / 409)
             │
             ▼
  [ IncidenciaServiceImpl ] ──► [ IncidenciaMapper / UsuarioMapper ]
             │
             ▼
  [ IncidenciaRepository / UsuarioRepository ] ──► [ Base de Datos H2 ]
```

---

## Decisiones Técnicas y de Negocio

### Decisiones de Negocio
1. **Estado inicial controlado (`ABIERTA`):** Al crear una nueva incidencia (`POST`), el servicio fuerza el estado inicial a `ABIERTA` independientemente del valor recibido en la petición.
2. **Inmutabilidad de incidencias cerradas:** No se permite reabrir ni modificar una incidencia que ya se encuentre en estado `CERRADA`. En ese caso, se lanza `MyBusinessException`, traducida a un `409 Conflict`.
3. **Idempotencia en cierre (`CERRADA -> CERRADA`):** Si se solicita actualizar una incidencia ya cerrada hacia el estado `CERRADA`, la operación se considera idempotente: no lanza error, devuelve el DTO actual (`200 OK`).

### Decisiones Técnicas
1. **Arquitectura en capas y desacoplamiento con DTOs/Mappers:** Separación entre entidades JPA (`entity`), objetos de transferencia (`dto`), conversores (`mapper`), lógica de negocio (`service`), acceso a datos (`repository`) y capa web (`controller`).
2. **Respuestas homogeneas:** Todas las respuestas exitosas se envuelven en `WrapperResponse<T>` (`data`, `ok`, `message`) y los errores en `ErrorResponse`.
3. **Manejo global de excepciones (`GlobalExceptionHandler`):** Gestión centralizada de errores: regla de negocio (`MyBusinessException` → `409`), recursos no encontrados (`NoDataFoundException` → `404`) y validaciones de entrada (`MethodArgumentNotValidException`, `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `IllegalArgumentException` → `400`).
4. **CORS y rutas OpenAPI personalizadas:** `WebConfig` habilita peticiones desde el frontend para `/bdo/api/**`. Tanto el JSON de especificación (`/bdo/api-docs`) como la interfaz interactiva Swagger UI (`/bdo/swagger-ui.html`).
5. **Testing:** Combinación de tests unitarios con **JUnit 5 + Mockito** (`IncidenciaServiceImplTest`) para validar todos los flujos y casos borde (incluida la idempotencia), junto con un test de integración sobre **H2** (`IncidenciaServiceIntegrationTest`).

---

## Stack Tecnológico

* **Lenguaje:** Java 17
* **Framework Core:** Spring Boot 4.0.11 (Spring Web, Spring Data JPA, Spring Validation)
* **Persistencia:** H2 Database en memoria (`schema.sql`)
* **Documentación API:** Springdoc OpenAPI 3.0 / Swagger UI
* **Build Tool:** Gradle (con Gradle Wrapper `gradlew` / `gradlew.bat`)
* **Calidad y Tests:** JUnit 5, Mockito, Spring Boot Test

---

## Estructura del Proyecto

```text
MicroservicioBDO/
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
└── src/
    ├── main/
    │   ├── java/com/microservicio/bdo/
    │   │   ├── BdoApplication.java
    │   │   ├── config/
    │   │   │   └── WebConfig.java                    # Configuración CORS (/bdo/api/**)
    │   │   ├── controller/
    │   │   │   ├── IncidenciaController.java         # Endpoints REST documentados con OpenAPI
    │   │   │   └── OpenApiConfig.java                # Metadatos globales de Swagger/OpenAPI
    │   │   ├── dto/
    │   │   │   ├── IncidenciaDTO.java
    │   │   │   ├── UsuarioDTO.java
    │   │   │   └── response/
    │   │   │       ├── ErrorResponse.java            # Estructura estándar de error
    │   │   │       └── WrapperResponse.java          # Estructura estándar de respuesta
    │   │   ├── entity/
    │   │   │   ├── EstadoIncidencia.java             # Enum: ABIERTA, EN_CURSO, CERRADA
    │   │   │   ├── Incidencia.java
    │   │   │   ├── Prioridad.java                    # Enum: BAJA, MEDIA, ALTA
    │   │   │   └── Usuario.java
    │   │   ├── errorhandler/
    │   │   │   ├── GlobalExceptionHandler.java       # Manejo centralizado de errores HTTP
    │   │   │   └── exceptions/
    │   │   │       ├── MyBusinessException.java      # Reglas de negocio (409)
    │   │   │       └── NoDataFoundException.java     # Recurso no encontrado (404)
    │   │   ├── mapper/
    │   │   │   ├── IncidenciaMapper.java / impl/IncidenciaMapperImpl.java
    │   │   │   └── UsuarioMapper.java    / impl/UsuarioMapperImpl.java
    │   │   ├── repository/
    │   │   │   ├── IncidenciaRepository.java
    │   │   │   └── UsuarioRepository.java
    │   │   └── service/
    │   │       ├── IncidenciaService.java
    │   │       └── impl/IncidenciaServiceImpl.java   # Lógica de negocio y reglas de estado
    │   └── resources/
    │       ├── application.properties                # Configuración Spring Boot, H2 y Springdoc
    │       └── schema.sql                            # Esquema inicial de base de datos
    └── test/
        └── java/com/microservicio/bdo/
            ├── BdoApplicationTests.java
            └── service/
                ├── impl/IncidenciaServiceImplTest.java                 # Tests unitarios (JUnit 5 + Mockito)
                └── integration/IncidenciaServiceIntegrationTest.java   # Test de integración con H2
```

---

## Endpoints de la API

Base path: `/bdo/api/incidencias`

| Método | Ruta | Descripción | Respuestas principales |
| :--- | :--- | :--- | :--- |
| `GET` | `/bdo/api/incidencias` | Lista todas las incidencias. Permite filtrar por query param opcional `estado` (`ABIERTA`, `EN_CURSO`, `CERRADA`). | `200`, `400` |
| `POST` | `/bdo/api/incidencias` | Crea una nueva incidencia (forzando estado inicial `ABIERTA`). | `201`, `400`, `404` |
| `PATCH` | `/bdo/api/incidencias/{id}/estado` | Actualiza el estado de una incidencia existente (`CERRADA -> CERRADA` es idempotente). | `200`, `400`, `404`, `409` |

---

## Requisitos e Instalación

### Requisitos Previos
* **JDK** instalado y configurado en las variables de entorno.
* No requiere instalar Gradle globalmente (incluye **Gradle Wrapper**).

### Pasos para Compilar y Ejecutar

1. **Situarse en la carpeta del módulo backend:**
   ```bash
   cd MicroservicioBDO
   ```

2. **Empaquetar el `.jar` ejecutable:**
   * En Windows (CMD / PowerShell):
     ```cmd
     ./gradlew clean bootJar
     ```

3. **Ejecutar el microservicio:**
   ```cmd
   java -jar build\libs\<nombre-proyecto>-<version>.jar
   ```
   *(Por ejemplo: java -jar bdo-0.0.1-SNAPSHOT.jar).*

4. **Acceder a la documentación OpenAPI / Swagger UI:**
   * **Swagger UI:** `http://localhost:8080/bdo/swagger-ui.html`
   * **OpenAPI JSON:** `http://localhost:8080/bdo/api-docs`

5. **Acceder a la consola H2:**
   * **H2 console:** `http://localhost:8080/h2-console/login.jsp`

   *(No hay 'Password', únicamente requiere pulsar 'Connect').*
---

## 👤 Autor

**Josep Oriol Borras Garcia** — *Senior Java Backend Developer | Retail & Payment Systems Consultant*
* GitHub: [@oriolbg](https://github.com/oriolbg)
* LinkedIn: [linkedin.com/in/oriolborras](https://www.linkedin.com/in/oriolborras/)