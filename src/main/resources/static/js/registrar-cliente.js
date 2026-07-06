
const CLIENTES_KEY = 'bikpapas_clientes_recientes';

function obtenerClientesRecientes() {
    try {
        return JSON.parse(sessionStorage.getItem(CLIENTES_KEY)) || [];
    } catch (e) {
        return [];
    }
}

function guardarClienteReciente(cliente) {
    const lista = obtenerClientesRecientes().filter(c => c.nombre !== cliente.nombre);
    lista.unshift(cliente);
    sessionStorage.setItem(CLIENTES_KEY, JSON.stringify(lista.slice(0, 5)));
}

function renderClientesRecientes() {
    const cont = document.getElementById('clientesRecientes');
    const lista = obtenerClientesRecientes();

    if (lista.length === 0) {
        cont.innerHTML = '<div class="sin-recientes">Aún no hay clientes registrados en esta sesión.</div>';
        return;
    }

    cont.innerHTML = lista.map((c, i) => `
        <div class="cliente-reciente-item" onclick="usarClienteReciente(${i})">
            <span class="cliente-reciente-nombre">${c.nombre}</span>
            <span class="cliente-reciente-mesa">${c.mesa || 'Sin mesa'}</span>
        </div>
    `).join('');
}

function usarClienteReciente(i) {
    const cliente = obtenerClientesRecientes()[i];
    if (!cliente) return;
    sessionStorage.setItem('bikpapas_cliente_actual', JSON.stringify(cliente));
    window.location.href = '/orden';
}

function iniciarPedido(event) {
    event.preventDefault();
    const nombre = document.getElementById('nombreCliente').value.trim();
    const datosContacto = document.getElementById('contactoCliente').value.trim();
    const mesa = document.getElementById('mesaCliente').value.trim() || 'Mesa 01';

    if (!nombre) {
        alert('Ingresa el nombre del cliente para continuar.');
        return false;
    }

    const cliente = { nombre, datosContacto, mesa };
    sessionStorage.setItem('bikpapas_cliente_actual', JSON.stringify(cliente));
    guardarClienteReciente(cliente);

    window.location.href = '/orden';
    return false;
}

document.addEventListener('DOMContentLoaded', renderClientesRecientes);
