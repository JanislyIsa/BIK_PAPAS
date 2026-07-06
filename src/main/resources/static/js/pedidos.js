const ESTADO_LABELS = {
    completado: { texto: 'Pagado', clase: 'b-pagado' },
    pendiente: { texto: 'Pendiente', clase: 'b-pendiente' },
    fallido: { texto: 'Fallido', clase: 'b-fallido' }
};

function obtenerHistorialPedidos() {
    let historial = [];
    try {
        historial = JSON.parse(sessionStorage.getItem('bikpapas_pedidos_historial')) || [];
    } catch (e) {
        historial = [];
    }

    if (historial.length === 0) {
        historial = [
            {
                idOrden: 'ORD-2849', fechaHora: new Date().toISOString(),
                cliente: { nombre: 'Mariana Landa' }, total: 20.40, estadoPago: 'completado'
            },
            {
                idOrden: 'ORD-2848', fechaHora: new Date(Date.now() - 3600e3).toISOString(),
                cliente: { nombre: 'Ricardo Muñoz' }, total: 45.90, estadoPago: 'completado'
            },
            {
                idOrden: 'ORD-2847', fechaHora: new Date(Date.now() - 7200e3).toISOString(),
                cliente: { nombre: 'Diego Salas' }, total: 32.00, estadoPago: 'pendiente'
            }
        ];
    }
    return historial;
}

function renderPedidosDemo() {
    const tbodyServidor = document.querySelector('tbody:not(#pedidosDemoBody)');
    const yaHayFilasServidor = tbodyServidor && tbodyServidor.querySelectorAll('tr').length > 0;
    if (yaHayFilasServidor) return;

    const historial = obtenerHistorialPedidos();
    const tbody = document.getElementById('pedidosDemoBody');

    if (historial.length === 0) {
        document.getElementById('sinPedidos').style.display = 'block';
        return;
    }

    tbody.innerHTML = historial.map(p => {
        const fecha = new Date(p.fechaHora);
        const fechaTexto = fecha.toLocaleDateString('es-PE') + ' ' + fecha.toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' });
        const estado = ESTADO_LABELS[p.estadoPago] || { texto: p.estadoPago, clase: '' };
        const cliente = (p.cliente && p.cliente.nombre) ? p.cliente.nombre : 'Sin cliente';

        return `
            <tr data-estado="${p.estadoPago}">
                <td class="celda-orden">#${p.idOrden}</td>
                <td>${fechaTexto}</td>
                <td>${cliente}</td>
                <td class="celda-monto">S/ ${Number(p.total).toFixed(2)}</td>
                <td><span class="badge-estado ${estado.clase}">${estado.texto}</span></td>
                <td style="text-align:right"><a href="/ticket" class="btn-ver">Ver ticket</a></td>
            </tr>
        `;
    }).join('');
}

function aplicarFiltroEstado(estado) {
    document.querySelectorAll('#pedidosDemoBody tr').forEach(fila => {
        const coincide = (estado === 'todos') || (fila.dataset.estado === estado);
        fila.classList.toggle('fila-oculta', !coincide);
    });
}

document.addEventListener('DOMContentLoaded', function () {
    renderPedidosDemo();

    document.querySelectorAll('.filtro-estado').forEach(btn => {
        btn.addEventListener('click', function () {
            document.querySelectorAll('.filtro-estado').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            aplicarFiltroEstado(this.dataset.estado);
        });
    });
});
