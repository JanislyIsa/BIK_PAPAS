document.addEventListener('DOMContentLoaded', function () {

    let labelsDB = [];
    let datosDB  = [];
    try {
        labelsDB = JSON.parse(GRAF_LABELS);
        datosDB  = JSON.parse(GRAF_DATOS).map(Number);
    } catch(e) {}

    // Si no hay datos reales, mostrar placeholder
    const labelsSemana = labelsDB.length ? labelsDB : ['Lun','Mar','Mie','Jue','Vie','Sab','Dom'];
    const datosSemana  = datosDB.length  ? datosDB  : [0,0,0,0,0,0,0];
    const labelsMes    = Array.from({length:30}, (_,i) => String(i+1));
    const datosMes     = Array.from({length:30}, () => 0);

    const ctx = document.getElementById('ventasChart').getContext('2d');
    const ventasChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labelsSemana,
            datasets: [{
                data: datosSemana,
                borderColor: '#BE0000',
                borderWidth: 2.5,
                pointBackgroundColor: '#BE0000',
                pointRadius: 4,
                pointHoverRadius: 6,
                fill: false,
                tension: 0.4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { grid: { display: false }, ticks: { font: { size: 11 }, color: '#999' } },
                y: {
                    grid: { color: '#f4f4f4' },
                    ticks: { font: { size: 11 }, color: '#999',
                        callback: v => 'S/ ' + v.toLocaleString() }
                }
            }
        }
    });

    document.querySelectorAll('.tab').forEach(tab => {
        tab.addEventListener('click', function () {
            document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
            this.classList.add('active');
            const esMes = this.textContent.trim() === 'Mes';
            ventasChart.data.labels = esMes ? labelsMes : labelsSemana;
            ventasChart.data.datasets[0].data = esMes ? datosMes : datosSemana;
            ventasChart.update();
        });
    });
});
