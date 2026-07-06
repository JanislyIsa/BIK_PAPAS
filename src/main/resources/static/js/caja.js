
function formatearSoles(valor) {
    const num = isFinite(valor) ? valor : 0;
    return 'S/ ' + num.toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function leerNumero(id) {
    const el = document.getElementById(id);
    if (!el) return 0;
    const val = parseFloat(el.value);
    return isFinite(val) ? val : 0;
}

(function initCierreCaja() {
    const billetes = document.getElementById('billetes');
    const monedas = document.getElementById('monedas');
    const totalYape = document.getElementById('totalYape');
    const totalPlin = document.getElementById('totalPlin');
    const subtotalEfectivo = document.getElementById('subtotalEfectivo');
    const totalDeclarado = document.getElementById('totalDeclarado');
    const diferenciaEstimada = document.getElementById('diferenciaEstimada');

    if (!billetes || !monedas) return;

    function recalcular() {
        const efectivo = leerNumero('billetes') + leerNumero('monedas');
        const digital = leerNumero('totalYape') + leerNumero('totalPlin');
        const declarado = efectivo + digital;
        const sistema = typeof TOTAL_SISTEMA !== 'undefined' ? Number(TOTAL_SISTEMA) : 0;
        const diferencia = declarado - sistema;

        if (subtotalEfectivo) subtotalEfectivo.textContent = formatearSoles(efectivo);
        if (totalDeclarado) totalDeclarado.textContent = formatearSoles(declarado);
        if (diferenciaEstimada) {
            diferenciaEstimada.textContent = formatearSoles(diferencia);
            diferenciaEstimada.style.color = diferencia === 0 ? '#8fffc4' : '#ffd0d0';
        }
    }

    [billetes, monedas, totalYape, totalPlin].forEach(input => {
        if (input) input.addEventListener('input', recalcular);
    });
    recalcular();
})();

(function initValidacionCaja() {
    const fondoVuelto = document.getElementById('montoFondoVuelto');
    const netoRetirar = document.getElementById('netoRetirar');

    if (!fondoVuelto || !netoRetirar) return;

    function recalcular() {
        const declarado = typeof TOTAL_DECLARADO !== 'undefined' ? Number(TOTAL_DECLARADO) : 0;
        const fondo = leerNumero('montoFondoVuelto');
        netoRetirar.textContent = formatearSoles(declarado - fondo);
    }

    fondoVuelto.addEventListener('input', recalcular);
    recalcular();
})();