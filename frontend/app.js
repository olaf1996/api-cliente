const API_URL = 'http://localhost:8080/api/v1/clientes';

const clientesList = document.getElementById('clientes-list');
const clienteDetail = document.getElementById('cliente-detail');
const searchInput = document.getElementById('search-input');
const searchBtn = document.getElementById('search-btn');
const newClientBtn = document.getElementById('new-client-btn');
const clienteFormContainer = document.getElementById('cliente-form-container');

function renderClientes(clientes) {
    clientesList.innerHTML = '';
    if (!clientes || clientes.length === 0) {
        clientesList.innerHTML = '<p>No se encontraron clientes.</p>';
        return;
    }
    clientes.forEach(cliente => {
        const card = document.createElement('article');
        card.className = 'cliente-card';
        card.setAttribute('role','button');
        card.setAttribute('tabindex','0');
        card.innerHTML = `
            <h3>${cliente.nombres || ''} ${cliente.apellidos || ''}</h3>
            <p>${cliente.email || ''}</p>
            <p class="muted">${cliente.telefonoCelular || ''} ${cliente.cuit ? '• CUIT: ' + cliente.cuit : ''}</p>
        `;
        card.onclick = () => mostrarDetalle(cliente.id);
        card.onkeypress = (e) => { if (e.key === 'Enter') mostrarDetalle(cliente.id); };
        clientesList.appendChild(card);
    });
}

function buscarClientes() {
    const query = searchInput.value.trim();
    fetch(`${API_URL}/buscar?query=${encodeURIComponent(query)}`)
        .then(res => res.json())
        .then(renderClientes)
        .catch(() => { clientesList.innerHTML = '<p>Error al buscar clientes.</p>'; });
}

function mostrarDetalle(id) {
    fetch(`${API_URL}/${id}`)
        .then(res => res.json())
        .then(cliente => {
            clienteDetail.innerHTML = `
                <h2>Detalle del Cliente</h2>
                <p><strong>Nombre:</strong> ${cliente.nombres || ''}</p>
                <p><strong>Apellido:</strong> ${cliente.apellidos || ''}</p>
                <p><strong>Email:</strong> ${cliente.email || ''}</p>
                <p><strong>Teléfono:</strong> ${cliente.telefonoCelular || ''}</p>
                <p><strong>CUIT:</strong> ${cliente.cuit || ''}</p>
                <p><strong>Razón Social:</strong> ${cliente.razonSocial || ''}</p>
                <div class="form-actions">
                    <button class="btn" onclick="editarCliente(${cliente.id})">Editar</button>
                    <button class="btn" onclick="eliminarCliente(${cliente.id})">Eliminar</button>
                </div>
            `;
        });
}

function eliminarCliente(id) {
    if (!confirm('¿Seguro que desea eliminar este cliente?')) return;
    fetch(`${API_URL}/eliminar/${id}`, { method: 'DELETE' })
        .then(() => {
            clienteDetail.innerHTML = '';
            buscarClientes();
        });
}

function editarCliente(id) {
    fetch(`${API_URL}/${id}`)
        .then(res => res.json())
        .then(cliente => mostrarFormulario(cliente, true));
}

function mostrarFormulario(cliente = {}, esEdicion = false) {
    clienteFormContainer.innerHTML = `
        <form id="cliente-form">
            <h2>${esEdicion ? 'Editar' : 'Nuevo'} Cliente</h2>
            <label>Nombres<input name="nombres" value="${cliente.nombres || ''}" required></label>
            <label>Apellidos<input name="apellidos" value="${cliente.apellidos || ''}" required></label>
            <label>Teléfono Celular<input name="telefonoCelular" value="${cliente.telefonoCelular || ''}" required></label>
            <label>Email<input name="email" type="email" value="${cliente.email || ''}" required></label>
            ${!esEdicion ? '<label>CUIT<input name="cuit" value="' + (cliente.cuit || '') + '"></label>' : ''}
            ${!esEdicion ? '<label>Razón Social<input name="razonSocial" value="' + (cliente.razonSocial || '') + '"></label>' : ''}
            <div class="form-actions">
                <button type="submit" class="btn primary">${esEdicion ? 'Actualizar' : 'Crear'}</button>
                <button type="button" id="cancelar-btn" class="btn">Cancelar</button>
            </div>
            <div class="error" id="form-error"></div>
        </form>
    `;
    document.getElementById('cancelar-btn').onclick = () => {
        clienteFormContainer.innerHTML = '';
    };
    document.getElementById('cliente-form').onsubmit = function(e) {
        e.preventDefault();
        const data = Object.fromEntries(new FormData(this));
        const url = esEdicion ? `${API_URL}/actualizar/${cliente.id}` : `${API_URL}/crear`;
        const method = esEdicion ? 'PUT' : 'POST';
        fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        })
        .then(async res => {
            if (!res.ok) {
                const error = await res.text();
                throw new Error(error);
            }
            return res.json();
        })
        .then(() => {
            clienteFormContainer.innerHTML = '';
            clienteDetail.innerHTML = '';
            buscarClientes();
        })
        .catch(err => {
            document.getElementById('form-error').textContent = 'Error: ' + err.message;
        });
    };
}

searchBtn.onclick = buscarClientes;
newClientBtn.onclick = () => mostrarFormulario();
window.onload = buscarClientes;
