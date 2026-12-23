//Configuración de la URL Base para las llamadas a la API REST
const API_BASE_URL = 'http://localhost:8080/bdo/api/incidencias';
let allIncidents = [];

//Ventana de alerta para mostrar mensajes al usuario
function showAlert(message, type = 'success', elementId = 'alert-box-consulta') {
    const alertBox = document.getElementById(elementId);
    if (!alertBox) return;

    alertBox.textContent = message;
    alertBox.className = `alert-box ${type === 'error' ? 'alert-error' : 'alert-success'}`;

    clearTimeout(showAlert._timer);
    showAlert._timer = setTimeout(() => {
        alertBox.classList.add('hidden');
    }, 5000);
}

//Proceso de consulta de incidencias (GET)
async function fetchIncidents(estadoFiltro = '') {
    const listContainer = document.getElementById('incidents-list');
    if (!listContainer) return;
    
    //Generacion del URL con el estado (procedente del filtro)
    const url = estadoFiltro
        ? `${API_BASE_URL}?estado=${encodeURIComponent(estadoFiltro)}`
        : API_BASE_URL;

    //Consumo del método GET por fetch y procesamiento de la respuesta
    try {
        const response = await fetch(url);
        const payload = await response.json();

        //Comprobación de respuesta de la API
        if (!response.ok) {
            throw new Error(payload.message || 'No se pudieron consultar las incidencias.');
        }

        //Si hay respuesta lo procesamos en la Array y lo filtramos segun el estado seleccionado en el dropdown de estado
        allIncidents = Array.isArray(payload.data) ? payload.data : [];
        applyTextFilter();
    } catch (error) {
        allIncidents = [];
        listContainer.innerHTML = `<p class="empty-state">Error al cargar incidencias: ${error.message}</p>`;
        showAlert(error.message, 'error');
    }
}

//Filtrado de incidencias por estado y por elemento de busqueda (mínimo 3 caracteres)
function applyTextFilter() {
    const query = (document.getElementById('search-input')?.value || '').trim().toLowerCase();
    let filtered;

    //Minimo 3 caracteres para filtrar, sino muestra todo el contenido
    if (query.length >= 3) {
        filtered = allIncidents.filter(inc => {
            const titulo = (inc.titulo || '').toLowerCase();
            const descripcion = (inc.descripcion || '').toLowerCase();
            const usuario = (inc.usuarioAsignado?.nombre || '').toLowerCase();
            return titulo.includes(query) || descripcion.includes(query) || usuario.includes(query);
        });
    } else {
        filtered = allIncidents;
    }
    renderIncidents(filtered);

}

//Creación dinámica de tarjetas en la sección de incidencias
function renderIncidents(incidents) {
    const listContainer = document.getElementById('incidents-list');
    if (!listContainer) return;

    if (!incidents.length) {
        listContainer.innerHTML = `<p class="empty-state">No se encontraron incidencias con los filtros actuales.</p>`;
        return;
    }

    //Se inserta elementos HTML por cada incidencia generada.
    //Se incluye toda la información y la posibilidad de cambiarles el estado desde la tarjeta (updateIncidentStatus())
    listContainer.innerHTML = incidents.map(inc => {
        const usuarioNombre = inc.usuarioAsignado?.nombre || 'Sin asignar';
        const fecha = inc.fechaCreacion
            ? new Date(inc.fechaCreacion).toLocaleString('es-ES')
            : '—';

        return `
            <article class="incident-card">
                <div>
                    <div class="incident-card-header">
                        <h3>${inc.titulo}</h3>
                        <span class="incident-id">#${inc.id}</span>
                    </div>
                    <p class="incident-desc">${inc.descripcion || ''}</p>
                </div>

                <div class="incident-meta">
                    <span class="badge badge-estado">${inc.estado}</span>
                    <span class="badge badge-prioridad-${inc.prioridad}">${inc.prioridad}</span>
                    <span class="badge">Usuario: ${usuarioNombre}</span>
                    <span class="badge">${fecha}</span>
                </div>

                <div class="incident-footer">
                    <select id="estado-select-${inc.id}" aria-label="Cambiar estado de la incidencia ${inc.id}">
                        <option value="ABIERTA" ${inc.estado === 'ABIERTA' ? 'selected' : ''}>ABIERTA</option>
                        <option value="EN_CURSO" ${inc.estado === 'EN_CURSO' ? 'selected' : ''}>EN_CURSO</option>
                        <option value="CERRADA" ${inc.estado === 'CERRADA' ? 'selected' : ''}>CERRADA</option>
                    </select>
                    <button
                        type="button"
                        class="btn btn-primary btn-sm"
                        onclick="updateIncidentStatus(${inc.id})"
                    >
                        Actualizar
                    </button>
                </div>
            </article>
        `;
    }).join('');
}

//Creación de nuevas incidencias (POST) --> async para que pueda esperar a la respuesta de la API
async function handleCreateIncident(event) {
    event.preventDefault();

    //Se recogen todos los valores del formulario y se genera el objeto del body
    const titulo = document.getElementById('titulo').value.trim();
    const descripcion = document.getElementById('descripcion').value.trim();
    const prioridad = document.getElementById('prioridad').value;
    const estado = document.getElementById('estado').value;
    const usuarioIdRaw = document.getElementById('usuarioId').value.trim();

    const body = {
        titulo,
        descripcion,
        prioridad,
        estado
    };

    if (usuarioIdRaw !== '') {
        body.usuarioAsignado = { id: Number(usuarioIdRaw) };
    }

    //Se consume el método POST de la API y se procesa la respuesta
    try {
        const response = await fetch(API_BASE_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });

        const payload = await response.json();

        //Comprobación de respuesta de la API y manejo de errores
        if (!response.ok) {
            throw new Error(payload.message || payload.error || 'Error al crear la incidencia.');
        }

        showAlert(payload.message || 'Incidencia creada correctamente.', 'success', 'alert-box-creacion');
        document.getElementById('create-incident-form').reset();

        //Se ejecuta la funcion de consulta de incidencias para refrescar la lista
        const currentFilter = document.getElementById('status-filter').value;
        await fetchIncidents(currentFilter);
    } catch (error) {
        showAlert(error.message, 'error', 'alert-box-creacion');
    }
}

//Actualización de estado de la incidencia (card) --> async para que pueda esperar a la respuesta de la API
async function updateIncidentStatus(id) {
    const select = document.getElementById(`estado-select-${id}`);
    if (!select) return;

    const nuevoEstado = select.value;

    //Se consume el método PATCH de la API y se procesa la respuesta
    try {
        const response = await fetch(`${API_BASE_URL}/${id}/estado`, {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ estado: nuevoEstado })
        });

        const payload = await response.json();

        //Comprobación de respuesta de la API y manejo de errores
        if (!response.ok) {
            throw new Error(payload.message || payload.error || 'No se pudo actualizar el estado.');
        }

        showAlert(payload.message || 'Estado actualizado correctamente.', 'success');
        
        //Se ejecuta la función de consulta de incidencias para refrescar la lista
        const currentFilter = document.getElementById('status-filter').value;
        await fetchIncidents(currentFilter);
    } catch (error) {
        showAlert(error.message, 'error');
    }
}

//Proceso de uso de aplicación nativa para enviar mail
function openMailClient() {
    const recipient = 'joborrasg@gmail.com';
    const subjectText = 'BDO - Proyecto Gestion de Incidencias';
    window.location.href = `mailto:${recipient}?subject=${encodeURIComponent(subjectText)}`;
}

//Carga inicial de la pagina web, inicialización de eventos y ejecución de la consulta de incidencias
document.addEventListener('DOMContentLoaded', () => {
    const statusFilter = document.getElementById('status-filter');
    const searchInput = document.getElementById('search-input');
    const createForm = document.getElementById('create-incident-form');

    statusFilter.addEventListener('change', (e) => {
        fetchIncidents(e.target.value);
    });

    searchInput.addEventListener('input', applyTextFilter);
    createForm.addEventListener('submit', handleCreateIncident);

    // Carga inicial de incidencias
    fetchIncidents();
});