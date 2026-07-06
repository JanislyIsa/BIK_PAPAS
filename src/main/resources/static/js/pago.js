let metodoActual = 'efectivo';
let pedidoActual = null;

function cargarPedido() {
    try {
        pedidoActual = JSON.parse(sessionStorage.getItem('bikpapas_pedido_actual'));
    } catch (e) {
        pedidoActual = null;
    }

    if (!pedidoActual) {
        pedidoActual = {
            items: [
                { id: '1', nombre: 'Bik Carne', precio: 6.95, cantidad: 2 },
                { id: '2', nombre: 'Cono de papas', precio: 6.50, cantidad: 1 }
            ],
            subtotal: 17.28,
            igv: 3.11,
            total: 20.40,
            cliente: { nombre: 'Mariana Landa', mesa: 'Mesa 12' },
            mesa: 'Mesa 12',
            idOrden: 'ORD-2849',
            fechaHora: new Date().toISOString()
        };
    }

    document.getElementById('pagoTotal').textContent = 'S/ ' + pedidoActual.total.toFixed(2);

    const mesero = document.querySelector('.user-name') ? document.querySelector('.user-name').textContent.trim() : 'Admin';
    document.getElementById('pagoFooter').textContent =
        'Orden: #' + pedidoActual.idOrden + '  ·  Mesero: ' + mesero + '  ·  ' + (pedidoActual.mesa || 'Mesa 01');
}

function seleccionarMetodo(metodo) {
    metodoActual = metodo;
    document.querySelectorAll('.metodo-btn').forEach(b => b.classList.toggle('active', b.dataset.metodo === metodo));

    document.getElementById('panelEfectivo').style.display = metodo === 'efectivo' ? 'block' : 'none';
    document.getElementById('panelYape').style.display = metodo === 'yape' ? 'flex' : 'none';
    document.getElementById('panelPlin').style.display = metodo === 'plin' ? 'flex' : 'none';
}

function montoRapido(valor) {
    const total = pedidoActual ? pedidoActual.total : 0;
    const input = document.getElementById('montoRecibido');
    input.value = (valor === 'exacto') ? total.toFixed(2) : Number(valor).toFixed(2);
    calcularVuelto();
}

function calcularVuelto() {
    const total = pedidoActual ? pedidoActual.total : 0;
    const recibido = parseFloat(document.getElementById('montoRecibido').value) || 0;
    const vuelto = Math.max(0, recibido - total);
    document.getElementById('montoVuelto').value = vuelto.toFixed(2);
}

function confirmarPago() {
    const total = pedidoActual ? pedidoActual.total : 0;

    if (metodoActual === 'efectivo') {
        const recibido = parseFloat(document.getElementById('montoRecibido').value) || 0;
        if (recibido < total) {
            alert('El monto recibido es menor al total a pagar.');
            return;
        }
    }

    const btn = document.getElementById('btnConfirmar');
    const texto = document.getElementById('btnConfirmarTexto');
    btn.disabled = true;

    const idsCheck = { efectivo: 'checkEfectivo', yape: 'checkYape', plin: 'checkPlin' };
    const check = document.getElementById(idsCheck[metodoActual]);
    if (check) check.classList.add('mostrar');

    texto.textContent = '✓ Pago Confirmado';
    btn.classList.add('confirmado');

    const pagoInfo = Object.assign({}, pedidoActual, {
        metodoPago: metodoActual,
        montoRecibido: metodoActual === 'efectivo' ? (parseFloat(document.getElementById('montoRecibido').value) || total) : total,
        vuelto: metodoActual === 'efectivo' ? (parseFloat(document.getElementById('montoVuelto').value) || 0) : 0,
        fechaPago: new Date().toISOString(),
        estadoPago: 'completado'
    });
    sessionStorage.setItem('bikpapas_pago_confirmado', JSON.stringify(pagoInfo));
    agregarAHistorialPedidos(pagoInfo);

    setTimeout(() => {
        window.location.href = '/ticket';
    }, 1400);
}

function agregarAHistorialPedidos(pagoInfo) {
    let historial = [];
    try {
        historial = JSON.parse(sessionStorage.getItem('bikpapas_pedidos_historial')) || [];
    } catch (e) {
        historial = [];
    }
    historial.unshift(pagoInfo);
    sessionStorage.setItem('bikpapas_pedidos_historial', JSON.stringify(historial.slice(0, 30)));
}

document.addEventListener('DOMContentLoaded', cargarPedido);
