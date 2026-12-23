# Frontend — Servicio de Gestión de Incidencias (BDO)

Interfaz web desarrollada en **HTML5, CSS3 y JavaScript nativo (Vanilla JS)** para consumir en tiempo real los endpoints del microservicio backend (`MicroservicioBDO`).

---

## 📁 Estructura del Proyecto

```text
frontend/
├── index.html       # Estructura: Header, Body (Consulta/Filtro, Formulario) y Footer
├── styles.css       # Estilos visuales, paleta de colores, tipografías y diseño responsive
└── actions.js       # Lógica de negocio en cliente, consumo de API REST (fetch) y gestión de eventos
```

---

## ⚙️ Procesos Ejecutados en el Frontend

1. **Carga inicial y consulta (`GET /bdo/api/incidencias`):**
   * Al cargar la página se realiza una petición `fetch` al backend para obtener el listado completo de incidencias y renderizar las tarjetas dentro de un contenedor con **scroll interno** .

2. **Filtrado en tiempo real sin recarga de página:**
   * **Por estado:** El desplegable lanza una nueva consulta `GET` pasando el parámetro a la API.
   * **Por texto:** El buscador filtra en memoria por `titulo`, `descripcion` o `usuarioAsignado.nombre` en cuanto el usuario introduce **3 o más caracteres**. Si tiene menos de 3, muestra todos los resultados obtenidos.

3. **Creación de incidencias (`POST /bdo/api/incidencias`):**
   * El formulario recoge los campos disponibles *Título*, *Descripción*, *Prioridad*, *Estado* y *Usuario (ID opcional)*.
   * Al pulsar **Crear**, envía el body JSON a la API, limpia el formulario, refresca automáticamente el listado y muestra una alerta en la sección de creación (`alert-box-creacion`).

4. **Actualización de estado (`PATCH /bdo/api/incidencias/{id}/estado`):**
   * Cada tarjeta de incidencia incluye un desplegable y un botón **Actualizar** para cambiar su estado.
   * Al actualizar, envía la petición `PATCH`, refresca la lista respetando el filtro activo y muestra el resultado en la sección de consulta (`alert-box-consulta`).

5. **Gestión de alertas y feedback:**
   * Las respuestas exitosas y los errores devueltos por el `GlobalExceptionHandler` del backend se muestran en dos cajas de alerta independientes (`alert-box-consulta` y `alert-box-creacion`), con cierre automático tras 5 segundos.

6. **Acción de contacto (`mailto:`):**
   * El botón **Contacto** del footer abre el cliente de correo nativo preconfigurado para consultar e informar de más dudas.

---

## ▶️ Cómo Ejecutar

1. Asegúrate de tener el microservicio backend arrancado en `http://localhost:8080`.
2. Abre el archivo `index.html` directamente en tu navegador.

---

## 👤 Autor

**Josep Oriol Borras Garcia** — *Senior Java Backend Developer | Retail & Payment Systems Consultant*
* GitHub: [@oriolbg](https://github.com/oriolbg)
* LinkedIn: [linkedin.com/in/oriolborras](https://www.linkedin.com/in/oriolborras/)