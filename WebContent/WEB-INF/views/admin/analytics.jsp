<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Analytics &middot; JakLoc</title>
<link rel="icon" type="image/png" href="${ctx}/assets/images/favicon.png">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,100..700,0..1,-50..200" rel="stylesheet">
<link rel="stylesheet" href="${ctx}/assets/css/base.css">
<link rel="stylesheet" href="${ctx}/assets/css/admin-console.css">
</head>
<body class="app-page admin-console">

<div class="ac-shell">
  <aside class="ac-sidebar">
    <a class="brand" href="${ctx}/admin/dashboard">
      <span class="brand-mark brand-mark--logo" aria-hidden="true">
        <img src="${ctx}/assets/images/logo-jakloc.png" alt="" width="27" height="27">
      </span>
      <span class="brand-name">JakLoc</span>
    </a>
    <nav class="ac-nav" aria-label="Administration">
      <a class="ac-nav-item" href="${ctx}/admin/dashboard"><span class="material-symbols-outlined">dashboard</span>Dashboard</a>
      <a class="ac-nav-item is-active" href="${ctx}/admin/analytics"><span class="material-symbols-outlined">bar_chart</span>Analytics</a>
      <a class="ac-nav-item" href="${ctx}/admin/vehicles"><span class="material-symbols-outlined">car_rental</span>Vehicle Registry</a>
      <a class="ac-nav-item" href="${ctx}/admin/users"><span class="material-symbols-outlined">group</span>Users</a>
    </nav>
  </aside>

  <div class="ac-main">
    <header class="topbar">
      <h1 class="ac-title">Performance &amp; Loyalty Insights</h1>
      <div class="topbar-actions">
        <div class="user-chip">
          <span class="user-meta">
            <strong><c:out value="${sessionScope.authenticatedUser.fullName}" /></strong>
            <small><c:out value="${sessionScope.authenticatedUser.email}" /></small>
          </span>
        </div>
        <form class="logout-form" action="${ctx}/logout" method="post">
          <button class="btn btn-ghost btn-sm" type="submit">Sign out</button>
        </form>
      </div>
    </header>

    <section aria-labelledby="analytics-heading">
      <div class="ac-analytics-head">
        <h2 id="analytics-heading" class="ac-analytics-title">Overview</h2>
        <button type="button" id="downloadChartsPdfBtn" class="ac-download-btn">
          <span class="material-symbols-outlined" aria-hidden="true">download</span>
          <span>Download</span>
        </button>
      </div>

      <div class="ac-charts-grid" style="margin-top: .75rem;">
        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Monthly Revenue</h3>
            <span>Confirmed &amp; completed (TND)</span>
          </div>
          <div class="ac-chart-box"><canvas id="revenueChart"></canvas></div>
        </article>

        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Most Loyal Clients</h3>
            <span>Top 5 by rentals &amp; spend</span>
          </div>
          <div class="ac-chart-box"><canvas id="loyalClientsChart"></canvas></div>
        </article>

        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Fleet Category Mix</h3>
            <span>Vehicles by segment</span>
          </div>
          <div class="ac-chart-box"><canvas id="fleetMixChart"></canvas></div>
        </article>

        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Booking Pipeline</h3>
            <span>Requests by status</span>
          </div>
          <div class="ac-chart-box"><canvas id="pipelineChart"></canvas></div>
        </article>
      </div>
    </section>
  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/jspdf@2.5.1/dist/jspdf.umd.min.js"></script>
<script>
(() => {
    const palette = {
        charcoal: '#1e2124', amber: '#f5a623', amberSoft: 'rgba(245, 166, 35, 0.18)',
        sage: '#1e7e34', crimson: '#ba1a1a', slate: '#524534', sand: '#d7c3ae',
        grid: 'rgba(30, 33, 36, 0.06)'
    };
    Chart.defaults.font.family = '"Plus Jakarta Sans", system-ui, sans-serif';
    Chart.defaults.color = '#7e8289';
    Chart.defaults.plugins.tooltip.backgroundColor = '#1e2124';
    Chart.defaults.plugins.tooltip.titleColor = '#ffffff';
    Chart.defaults.plugins.tooltip.bodyColor = '#fdf9f4';
    Chart.defaults.plugins.tooltip.padding = 10;
    Chart.defaults.plugins.tooltip.cornerRadius = 10;

    const monthLabels    = [<c:forEach var="m" items="${analytics.monthLabels}" varStatus="s">'<c:out value="${m}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const monthlyRevenue = [<c:forEach var="r" items="${analytics.monthlyRevenue}" varStatus="s">${r}${!s.last ? ',' : ''}</c:forEach>];
    const loyalNames     = [<c:forEach var="n" items="${analytics.loyalNames}" varStatus="s">'<c:out value="${n}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const loyalTrips     = [<c:forEach var="t" items="${analytics.loyalTrips}" varStatus="s">${t}${!s.last ? ',' : ''}</c:forEach>];
    const loyalSpend     = [<c:forEach var="sp" items="${analytics.loyalSpend}" varStatus="s">${sp}${!s.last ? ',' : ''}</c:forEach>];
    const catLabels      = [<c:forEach var="c" items="${analytics.catLabels}" varStatus="s">'<c:out value="${c}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const catCounts      = [<c:forEach var="cc" items="${analytics.catCounts}" varStatus="s">${cc}${!s.last ? ',' : ''}</c:forEach>];
    const statusLabels   = [<c:forEach var="st" items="${analytics.statusLabels}" varStatus="s">'<c:out value="${st}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const statusCounts   = [<c:forEach var="sc" items="${analytics.statusCounts}" varStatus="s">${sc}${!s.last ? ',' : ''}</c:forEach>];

    const revenueChart = new Chart(document.getElementById('revenueChart'), {
        type: 'line',
        data: {
            labels: monthLabels.length ? monthLabels : ['No data'],
            datasets: [{
                label: 'Revenue (TND)',
                data: monthlyRevenue.length ? monthlyRevenue : [0],
                borderColor: palette.amber, backgroundColor: palette.amberSoft,
                borderWidth: 2.5, fill: true, tension: 0.35,
                pointBackgroundColor: palette.charcoal, pointRadius: 4
            }]
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { x: { grid: { display: false } }, y: { beginAtZero: true, grid: { color: palette.grid } } }
        }
    });

    const loyalChart = new Chart(document.getElementById('loyalClientsChart'), {
        type: 'bar',
        data: {
            labels: loyalNames.length ? loyalNames : ['No bookings yet'],
            datasets: [{
                label: 'Rentals',
                data: loyalTrips.length ? loyalTrips : [0],
                backgroundColor: loyalNames.map((_, idx) => idx === 0 ? palette.amber : palette.charcoal),
                borderRadius: 999, barThickness: 18
            }]
        },
        options: {
            indexAxis: 'y', responsive: true, maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        afterLabel: (ctx) => 'Total Spend: TND ' + (loyalSpend[ctx.dataIndex] ?? 0).toLocaleString()
                    }
                }
            },
            scales: {
                x: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: palette.grid } },
                y: { grid: { display: false } }
            }
        }
    });

    const categoryColorMap = {
        SUV: palette.charcoal, SPORTS: palette.amber, ELECTRIC: palette.sage,
        LUXURY: palette.slate, HATCHBACK: palette.sand, VAN: '#3b6ea5',
        SEDAN: '#8b5a2b', COMPACT: '#2a8c82', PICKUP: '#b5651d'
    };
    const resolveCategoryColor = (label, idx) => {
        const key = (label || '').trim().toUpperCase();
        return categoryColorMap[key] || 'hsl(' + Math.round((idx * 137.508) % 360) + ', 46%, 44%)';
    };

    const fleetChart = new Chart(document.getElementById('fleetMixChart'), {
        type: 'doughnut',
        data: {
            labels: catLabels.length ? catLabels : ['Fleet'],
            datasets: [{
                data: catCounts.length ? catCounts : [1],
                backgroundColor: (catLabels.length ? catLabels : ['Fleet']).map((l, i) => resolveCategoryColor(l, i)),
                borderWidth: 2, borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true, maintainAspectRatio: false, cutout: '66%',
            plugins: { legend: { position: 'right', labels: { boxWidth: 10, usePointStyle: true } } }
        }
    });

    const pipelineChart = new Chart(document.getElementById('pipelineChart'), {
        type: 'bar',
        data: {
            labels: statusLabels.length ? statusLabels : ['PENDING'],
            datasets: [{
                label: 'Bookings',
                data: statusCounts.length ? statusCounts : [0],
                backgroundColor: statusLabels.map(st => {
                    if (st === 'CONFIRMED' || st === 'COMPLETED') return palette.sage;
                    if (st === 'CANCELLED' || st === 'REJECTED') return palette.crimson;
                    if (st === 'ACTIVE') return palette.charcoal;
                    return palette.amber;
                }),
                borderRadius: 10, barThickness: 28
            }]
        },
        options: {
            responsive: true, maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { x: { grid: { display: false } }, y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: palette.grid } } }
        }
    });

    document.getElementById('downloadChartsPdfBtn')?.addEventListener('click', () => {
        const { jsPDF } = window.jspdf;
        const pdf = new jsPDF({ orientation: 'landscape', unit: 'mm', format: 'a4' });
        pdf.setFillColor(30, 33, 36); pdf.rect(0, 0, 297, 24, 'F');
        pdf.setFillColor(245, 166, 35); pdf.rect(0, 24, 297, 1.5, 'F');
        pdf.setTextColor(255, 255, 255); pdf.setFont('helvetica', 'bold'); pdf.setFontSize(15);
        pdf.text('JakLoc — Executive Fleet & Loyalty Report', 14, 15);
        pdf.setFont('helvetica', 'normal'); pdf.setFontSize(9); pdf.setTextColor(215, 195, 174);
        pdf.text('Generated on ' + new Date().toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' }), 283, 15, { align: 'right' });

        const toPng = (canvas) => {
            const tmp = document.createElement('canvas');
            tmp.width = canvas.width; tmp.height = canvas.height;
            const ctx = tmp.getContext('2d');
            ctx.fillStyle = '#ffffff'; ctx.fillRect(0, 0, tmp.width, tmp.height);
            ctx.drawImage(canvas, 0, 0);
            return tmp.toDataURL('image/png', 1.0);
        };
        [
            { title: '1. Monthly Revenue (TND)',      canvas: revenueChart.canvas,  x: 14,  y: 34 },
            { title: '2. Most Loyal Clients (Top 5)', canvas: loyalChart.canvas,    x: 152, y: 34 },
            { title: '3. Fleet Category Mix',         canvas: fleetChart.canvas,    x: 14,  y: 120 },
            { title: '4. Booking Pipeline Breakdown', canvas: pipelineChart.canvas, x: 152, y: 120 }
        ].forEach(({ title, canvas, x, y }) => {
            pdf.setDrawColor(235, 232, 227); pdf.setFillColor(255, 255, 255);
            pdf.roundedRect(x, y, 131, 78, 4, 4, 'FD');
            pdf.setTextColor(30, 33, 36); pdf.setFont('helvetica', 'bold'); pdf.setFontSize(10.5);
            pdf.text(title, x + 6, y + 8);
            pdf.addImage(toPng(canvas), 'PNG', x + 5, y + 12, 121, 61);
        });
        pdf.save('JakLoc-Admin-Analytics-' + new Date().toISOString().slice(0, 10) + '.pdf');
    });
})();
</script>
</body>
</html>
