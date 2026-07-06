function cargarTicket() {
    let datos = null;
    try {
        datos = JSON.parse(sessionStorage.getItem('bikpapas_pago_confirmado'));
    } catch (e) {
        datos = null;
    }

    if (!datos) {
        datos = {
            idOrden: 'ORD-2849',
            cliente: { nombre: 'Mariana Landa' },
            items: [
                { nombre: 'Bik Carne', precio: 6.95, cantidad: 2 },
                { nombre: 'Cono de papas', precio: 6.50, cantidad: 1 }
            ],
            subtotal: 17.28,
            igv: 3.11,
            total: 20.40,
            metodoPago: 'yape',
            fechaHora: new Date().toISOString()
        };
    }

    document.getElementById('ticketOrden').textContent = '#' + datos.idOrden;
    document.getElementById('ticketCliente').textContent = (datos.cliente && datos.cliente.nombre) ? datos.cliente.nombre : 'Cliente no registrado';

    const fecha = new Date(datos.fechaHora || Date.now());
    const fechaTexto = fecha.toLocaleDateString('es-PE') + ' ' + fecha.toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' });
    document.getElementById('ticketFecha').textContent = fechaTexto;

    const tbody = document.getElementById('ticketItems');
    tbody.innerHTML = (datos.items || []).map(it => `
        <tr>
            <td>${String(it.cantidad).padStart(2, '0')}</td>
            <td>${it.nombre}</td>
            <td class="al-derecha">s/ ${(it.precio * it.cantidad).toFixed(2)}</td>
        </tr>
    `).join('');

    document.getElementById('ticketSubtotal').textContent = 'S/ ' + Number(datos.subtotal).toFixed(2);
    document.getElementById('ticketIgv').textContent = 'S/ ' + Number(datos.igv).toFixed(2);
    document.getElementById('ticketTotal').textContent = 'S/ ' + Number(datos.total).toFixed(2);

    const metodos = {
        efectivo: 'Efectivo',
        yape: 'Yape (+51) *** *** 520',
        plin: 'Plin (+51) *** *** 520'
    };
    document.getElementById('ticketMetodo').textContent = metodos[datos.metodoPago] || 'Pago completado';

    setTimeout(() => {
        const toast = document.getElementById('toastTicket');
        toast.classList.add('mostrar');
        setTimeout(() => toast.classList.remove('mostrar'), 3200);
    }, 500);
}

function descargarPDF() {
    window.print();
}

function enviarWhatsApp() {
    const orden = document.getElementById('ticketOrden').textContent;
    const total = document.getElementById('ticketTotal').textContent;
    const texto = encodeURIComponent(`Hola, aquí tu boleta BIK-PAPAS ${orden} por un total de ${total}. ¡Gracias por tu compra!`);
    window.open('https://wa.me/?text=' + texto, '_blank');
}

document.addEventListener('DOMContentLoaded', cargarTicket);
