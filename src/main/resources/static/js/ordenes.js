const orden = {};  // { id: { id, nombre, precio, cantidad } }

function agregarAOrden(btn) {
    const id     = btn.dataset.id;
    const nombre = btn.dataset.nombre;
    const precio = parseFloat(btn.dataset.precio);

    if (orden[id]) {
        orden[id].cantidad++;
    } else {
        orden[id] = { id, nombre, precio, cantidad: 1 };
    }
    renderOrden();
}

function cambiarCantidad(id, delta) {
    if (!orden[id]) return;
    orden[id].cantidad += delta;
    if (orden[id].cantidad <= 0) delete orden[id];
    renderOrden();
}

function eliminarItem(id) {
    delete orden[id];
    renderOrden();
}

function renderOrden() {
    const container = document.getElementById('ordenItems');
    const vacia     = document.getElementById('ordenVacia');
    const items     = Object.values(orden);

    container.querySelectorAll('.orden-item').forEach(el => el.remove());

    if (items.length === 0) {
        vacia.style.display = 'flex';
        // Si está vacía, reseteamos la pantalla a 0
        document.getElementById('subtotal').innerText = 'S/ 0.00';
        document.getElementById('igv').innerText = 'S/ 0.00';
        document.getElementById('total').innerText = 'S/ 0.00';
        return;
    }
    vacia.style.display = 'none';

    items.forEach(item => {
        const div = document.createElement('div');
        div.className = 'orden-item';
        div.innerHTML = `
            <img class="orden-item-img"
                 src="https://placehold.co/48x48/1a1a1a/ffffff?text=BIK"
                 alt="${item.nombre}"/>
            <div class="orden-item-info">
                <div class="orden-item-nombre">${item.nombre}</div>
                <div class="orden-item-precio">S/ ${item.precio.toFixed(2)}</div>
            </div>
            <div class="orden-item-controles">
                <div class="qty-row">
                    <button class="btn-qty" onclick="cambiarCantidad('${item.id}', -1)">−</button>
                    <span class="qty-num">${item.cantidad}</span>
                    <button class="btn-qty" onclick="cambiarCantidad('${item.id}', 1)">+</button>
                </div>
                <button class="btn-eliminar" onclick="eliminarItem('${item.id}')">
                    <svg width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                        <polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14H6L5 6"/>
                        <path d="M10 11v6M14 11v6M9 6V4h6v2"/>
                    </svg>
                </button>
            </div>`;
        container.appendChild(div);
    });

    // Simplemente llamamos a la función actualizadora
    actualizarTotales();
}

function actualizarTotales() {
    const items = Object.values(orden);

    // 1. La suma directa nos da el TOTAL real (porque ya incluye IGV)
    let totalFinal = items.reduce((sum, item) => sum + (item.precio * item.cantidad), 0);

    // 2. Desglosamos hacia atrás
    let subtotal = totalFinal / 1.18;
    let igv = totalFinal - subtotal;

    // 3. Pintamos en el HTML
    document.getElementById('subtotal').innerText = 'S/ ' + subtotal.toFixed(2);
    document.getElementById('igv').innerText = 'S/ ' + igv.toFixed(2);
    document.getElementById('total').innerText = 'S/ ' + totalFinal.toFixed(2);
}

function continuarPago() {
    const items = Object.values(orden);
    if (items.length === 0) {
        alert('Agrega al menos un producto a la orden.');
        return;
    }

    const total = items.reduce((sum, item) => sum + (item.precio * item.cantidad), 0);
    const subtotal = total / 1.18;
    const igv = total - subtotal;
    const cliente = obtenerClienteActual();

    const pedido = {
        items,
        subtotal: parseFloat(subtotal.toFixed(2)),
        igv: parseFloat(igv.toFixed(2)),
        total: parseFloat(total.toFixed(2)),
        cliente,
        idOrden: 'ORD-' + Math.floor(1000 + Math.random() * 9000),
        fechaHora: new Date().toISOString()
    };

    sessionStorage.setItem('bikpapas_pedido_actual', JSON.stringify(pedido));
    window.location.href = '/pago';
}

function obtenerClienteActual() {
    try {
        return JSON.parse(sessionStorage.getItem('bikpapas_cliente_actual'));
    } catch (e) {
        return null;
    }
}

function cargarClienteEnHeader() {
    const cliente = obtenerClienteActual();
    const tituloEl = document.getElementById('etiquetaCliente');
    if (!cliente) return;
    if (tituloEl) tituloEl.textContent = cliente.nombre;
}

document.addEventListener('DOMContentLoaded', function () {
    cargarClienteEnHeader();

    document.querySelectorAll('.filtro').forEach(btn => {
        btn.addEventListener('click', function () {
            document.querySelectorAll('.filtro').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            const cat = this.dataset.cat;
            document.querySelectorAll('.prod-card').forEach(card => {
                card.classList.toggle('oculto', cat !== 'todo' && card.dataset.cat !== cat);
            });
        });
    });
});