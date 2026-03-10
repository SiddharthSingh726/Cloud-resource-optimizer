/* Cloud Resource Optimizer - Dashboard JS */

function triggerScan() {
    const btn = document.getElementById('triggerScanBtn');
    if (btn) {
        btn.disabled = true;
        btn.innerHTML = '<i class="fas fa-spinner fa-spin me-1"></i>Scanning...';
    }

    fetch('/api/scan/trigger', { method: 'POST' })
        .then(response => response.json())
        .then(data => {
            if (btn) {
                btn.innerHTML = '<i class="fas fa-check me-1"></i>Scan Started!';
                btn.classList.remove('btn-outline-success');
                btn.classList.add('btn-success');
            }
            setTimeout(() => {
                window.location.reload();
            }, 3000);
        })
        .catch(err => {
            console.error('Scan trigger failed:', err);
            if (btn) {
                btn.disabled = false;
                btn.innerHTML = '<i class="fas fa-sync-alt me-1"></i>Run Scan';
            }
        });
}

/* Chart.js - Cost Trend Chart */
function createCostTrendChart(data) {
    const canvas = document.getElementById('costTrendChart');
    if (!canvas || !data) return;

    const awsLabels = (data.aws && data.aws.labels) ? data.aws.labels : [];
    const awsValues = (data.aws && data.aws.values) ? data.aws.values : [];
    const azureLabels = (data.azure && data.azure.labels) ? data.azure.labels : [];
    const azureValues = (data.azure && data.azure.values) ? data.azure.values : [];

    const labels = awsLabels.length >= azureLabels.length ? awsLabels : azureLabels;

    new Chart(canvas, {
        type: 'line',
        data: {
            labels: labels.map(l => {
                const d = new Date(l);
                return (d.getMonth()+1) + '/' + d.getDate();
            }),
            datasets: [
                {
                    label: 'AWS',
                    data: awsValues,
                    borderColor: '#ff9900',
                    backgroundColor: 'rgba(255, 153, 0, 0.1)',
                    fill: true,
                    tension: 0.3,
                    pointRadius: 1,
                    borderWidth: 2
                },
                {
                    label: 'Azure',
                    data: azureValues,
                    borderColor: '#0078d4',
                    backgroundColor: 'rgba(0, 120, 212, 0.1)',
                    fill: true,
                    tension: 0.3,
                    pointRadius: 1,
                    borderWidth: 2
                }
            ]
        },
        options: {
            responsive: true,
            interaction: { intersect: false, mode: 'index' },
            plugins: {
                legend: { position: 'top' },
                tooltip: {
                    callbacks: {
                        label: function(ctx) {
                            return ctx.dataset.label + ': $' + ctx.parsed.y.toFixed(2);
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(v) { return '$' + v; }
                    }
                }
            }
        }
    });
}

/* Chart.js - Resource Distribution Chart */
function createResourceDistChart(data) {
    const canvas = document.getElementById('resourceDistChart');
    if (!canvas || !data || !data.labels) return;

    const colors = ['#ff9900', '#0078d4', '#ff6384', '#36a2eb', '#ffce56', '#4bc0c0', '#9966ff', '#ff9f40', '#c9cbcf', '#e7e9ed', '#66bb6a', '#ef5350'];

    new Chart(canvas, {
        type: 'bar',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Count',
                data: data.values,
                backgroundColor: data.labels.map((_, i) => colors[i % colors.length]),
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: {
                y: { beginAtZero: true, ticks: { stepSize: 1 } },
                x: { ticks: { font: { size: 10 } } }
            }
        }
    });
}

/* Chart.js - Recommendation Type Doughnut Chart */
function createRecTypeChart(data) {
    const canvas = document.getElementById('recTypeChart');
    if (!canvas || !data || !data.labels) return;

    const colors = ['#dc3545', '#ffc107', '#0dcaf0', '#ffc107', '#198754'];
    const typeColorMap = {
        'TERMINATE': '#dc3545',
        'RIGHTSIZE': '#fd7e14',
        'SCHEDULE': '#0dcaf0',
        'SNAPSHOT_DELETE': '#ffc107',
        'PURCHASE_SAVINGS_PLAN': '#198754'
    };

    new Chart(canvas, {
        type: 'doughnut',
        data: {
            labels: data.labels.map(l => l.replace('_', ' ')),
            datasets: [{
                data: data.values,
                backgroundColor: data.labels.map(l => typeColorMap[l] || '#6c757d'),
                borderWidth: 2,
                borderColor: '#fff'
            }]
        },
        options: {
            responsive: true,
            cutout: '60%',
            plugins: {
                legend: { position: 'bottom', labels: { font: { size: 11 }, padding: 12 } }
            }
        }
    });
}

/* Chart.js - Savings by Provider Chart */
function createSavingsByProviderChart(data) {
    const canvas = document.getElementById('savingsByProviderChart');
    if (!canvas || !data || !data.labels) return;

    const providerColors = { 'AWS': '#ff9900', 'AZURE': '#0078d4' };

    new Chart(canvas, {
        type: 'bar',
        data: {
            labels: data.labels,
            datasets: [{
                label: 'Potential Monthly Savings ($)',
                data: data.values,
                backgroundColor: data.labels.map(l => providerColors[l] || '#6c757d'),
                borderRadius: 8
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { callback: function(v) { return '$' + v; } }
                }
            }
        }
    });
}
