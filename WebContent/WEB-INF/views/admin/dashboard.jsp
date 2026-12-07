<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin dashboard &middot; JakLoc</title>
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
      <a class="ac-nav-item is-active" href="${ctx}/admin/dashboard"><span class="material-symbols-outlined">dashboard</span>Dashboard</a>
      <a class="ac-nav-item" href="${ctx}/admin/vehicles"><span class="material-symbols-outlined">car_rental</span>Vehicle Registry</a>
    </nav>
  </aside>

  <div class="ac-main">

    <header class="topbar">
      <h1 class="ac-title">Rental Requests &amp; Validation</h1>
      <div class="topbar-actions">
        <div class="user-chip">
          <span class="avatar" aria-hidden="true" style="overflow: hidden;">
            <c:choose>
              <c:when test="${not empty sessionScope.authenticatedUser.avatarFilename}">
                <img src="${ctx}/uploads/avatars/${fn:escapeXml(sessionScope.authenticatedUser.avatarFilename)}"
                     alt=""
                     style="width: 100%; height: 100%; object-fit: cover; display: block;">
              </c:when>
              <c:when test="${not empty sessionScope.authenticatedUser.fullName}">
                <c:out value="${fn:substring(sessionScope.authenticatedUser.fullName, 0, 1)}" />
              </c:when>
              <c:otherwise>A</c:otherwise>
            </c:choose>
          </span>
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

    <section class="ac-stats" aria-label="Queue summary">
      <div class="ac-stat ac-stat-pending">
        <span class="ac-stat-num"><c:out value="${stats.pending}" /></span>
        <span class="ac-stat-label">Pending</span>
      </div>
      <div class="ac-stat ac-stat-validated">
        <span class="ac-stat-num"><c:out value="${stats.confirmed}" /></span>
        <span class="ac-stat-label">Confirmed</span>
      </div>
      <div class="ac-stat ac-stat-flagged">
        <span class="ac-stat-num"><c:out value="${stats.rejected}" /></span>
        <span class="ac-stat-label">Rejected</span>
      </div>
    </section>

    <section aria-labelledby="analytics-heading">
      <div class="ac-analytics-head">
        <h2 id="analytics-heading" class="ac-analytics-title">Performance &amp; Loyalty Insights</h2>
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
          <div class="ac-chart-box">
            <canvas id="revenueChart"></canvas>
          </div>
        </article>

        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Most Loyal Clients</h3>
            <span>Top 5 by rentals &amp; spend</span>
          </div>
          <div class="ac-chart-box">
            <canvas id="loyalClientsChart"></canvas>
          </div>
        </article>

        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Fleet Category Mix</h3>
            <span>Vehicles by segment</span>
          </div>
          <div class="ac-chart-box">
            <canvas id="fleetMixChart"></canvas>
          </div>
        </article>

        <article class="ac-chart-card">
          <div class="ac-chart-head">
            <h3>Booking Pipeline</h3>
            <span>Requests by status</span>
          </div>
          <div class="ac-chart-box">
            <canvas id="pipelineChart"></canvas>
          </div>
        </article>
      </div>
    </section>

    <div class="ac-filters" role="tablist" aria-label="Filter requests">
      <a class="ac-pill ${activeFilter eq 'all'       ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=all">All (<c:out value="${stats.total}" />)</a>
      <a class="ac-pill ${activeFilter eq 'pending'   ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=pending">Pending (<c:out value="${stats.pending}" />)</a>
      <a class="ac-pill ${activeFilter eq 'confirmed' ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=confirmed">Confirmed (<c:out value="${stats.confirmed}" />)</a>
      <a class="ac-pill ${activeFilter eq 'rejected'  ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=rejected">Rejected (<c:out value="${stats.rejected}" />)</a>
    </div>

    <section class="ac-grid" aria-label="Rental requests">
      <c:choose>
        <c:when test="${empty bookings}">
          <div class="ac-empty">
            <span class="material-symbols-outlined" aria-hidden="true">inbox</span>
            <h2>No requests</h2>
            <p>Rental requests will appear here once clients submit bookings.</p>
          </div>
        </c:when>
        <c:otherwise>
          <c:forEach var="b" items="${bookings}">
            <article class="ac-card">
              <div class="ac-card-head">
                <span class="ac-avatar" aria-hidden="true">
                  <c:choose>
                    <c:when test="${not empty b.clientAvatarFilename}">
                      <img src="${ctx}/uploads/avatars/${fn:escapeXml(b.clientAvatarFilename)}"
                           alt=""
                           style="width:100%;height:100%;object-fit:cover;border-radius:50%;">
                    </c:when>
                    <c:otherwise>
                      <c:out value="${b.initials}" />
                    </c:otherwise>
                  </c:choose>
                </span>
                <div class="ac-id">
                  <p class="ac-name"><c:out value="${b.clientName}" /></p>
                  <small><c:out value="${b.clientEmail}" /></small>
                </div>
                <span class="ac-status"
                      data-tone="${b.status.name() eq 'CONFIRMED' or b.status.name() eq 'ACTIVE' or b.status.name() eq 'COMPLETED' ? 'validated' : (b.status.name() eq 'REJECTED' or b.status.name() eq 'CANCELLED') ? 'flagged' : 'pending'}">
                  <c:out value="${b.status.name()}" />
                </span>
              </div>

              <hr class="ac-divider">

              <div class="ac-vehicle">
                <p class="ac-vehicle-name"><c:out value="${b.vehicleDisplayName}" /></p>
              </div>

              <div class="ac-terms">
                <span class="ac-term">
                  <span class="material-symbols-outlined">calendar_month</span>
                  <c:out value="${b.pickupDateLabel}" /> &rarr; <c:out value="${b.returnDateLabel}" />
                  (<c:out value="${b.durationDays}" /> days)
                </span>
                <span class="ac-price">
                  TND <fmt:formatNumber value="${b.totalAmount}" minFractionDigits="0" maxFractionDigits="0" />
                  <small>total</small>
                </span>
              </div>

              <c:if test="${b.status.name() eq 'PENDING'}">
                <div class="ac-actions">
                  <form method="post" action="${ctx}/admin/reservations/action">
                    <input type="hidden" name="id" value="${b.id}">
                    <input type="hidden" name="action" value="approve">
                    <button type="submit" class="btn" data-kind="primary">
                      <span class="material-symbols-outlined">check</span>Approve
                    </button>
                  </form>
                  <form method="post" action="${ctx}/admin/reservations/action">
                    <input type="hidden" name="id" value="${b.id}">
                    <input type="hidden" name="action" value="reject">
                    <button type="submit" class="btn" data-kind="danger">
                      <span class="material-symbols-outlined">block</span>Reject
                    </button>
                  </form>
                </div>
              </c:if>
            </article>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </section>

  </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/jspdf@2.5.1/dist/jspdf.umd.min.js"></script>
<script>
(() => {
    const palette = {
        charcoal: '#1e2124',
        amber: '#f5a623',
        amberSoft: 'rgba(245, 166, 35, 0.18)',
        sage: '#1e7e34',
        crimson: '#ba1a1a',
        slate: '#524534',
        sand: '#d7c3ae',
        grid: 'rgba(30, 33, 36, 0.06)'
    };

    Chart.defaults.font.family = '"Plus Jakarta Sans", system-ui, sans-serif';
    Chart.defaults.color = '#7e8289';
    Chart.defaults.plugins.tooltip.backgroundColor = '#1e2124';
    Chart.defaults.plugins.tooltip.titleColor = '#ffffff';
    Chart.defaults.plugins.tooltip.bodyColor = '#fdf9f4';
    Chart.defaults.plugins.tooltip.padding = 10;
    Chart.defaults.plugins.tooltip.cornerRadius = 10;

    // Data injected safely from AdminAnalyticsDao
    const monthLabels    = [<c:forEach var="m" items="${analytics.monthLabels}" varStatus="s">'<c:out value="${m}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const monthlyRevenue = [<c:forEach var="r" items="${analytics.monthlyRevenue}" varStatus="s">${r}${!s.last ? ',' : ''}</c:forEach>];

    const loyalNames     = [<c:forEach var="n" items="${analytics.loyalNames}" varStatus="s">'<c:out value="${n}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const loyalTrips     = [<c:forEach var="t" items="${analytics.loyalTrips}" varStatus="s">${t}${!s.last ? ',' : ''}</c:forEach>];
    const loyalSpend     = [<c:forEach var="sp" items="${analytics.loyalSpend}" varStatus="s">${sp}${!s.last ? ',' : ''}</c:forEach>];

    const catLabels      = [<c:forEach var="c" items="${analytics.catLabels}" varStatus="s">'<c:out value="${c}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const catCounts      = [<c:forEach var="cc" items="${analytics.catCounts}" varStatus="s">${cc}${!s.last ? ',' : ''}</c:forEach>];

    const statusLabels   = [<c:forEach var="st" items="${analytics.statusLabels}" varStatus="s">'<c:out value="${st}"/>'${!s.last ? ',' : ''}</c:forEach>];
    const statusCounts   = [<c:forEach var="sc" items="${analytics.statusCounts}" varStatus="s">${sc}${!s.last ? ',' : ''}</c:forEach>];

    // 1. Monthly Revenue Chart
    const revenueChart = new Chart(document.getElementById('revenueChart'), {
        type: 'line',
        data: {
            labels: monthLabels.length ? monthLabels : ['No data'],
            datasets: [{
                label: 'Revenue (TND)',
                data: monthlyRevenue.length ? monthlyRevenue : [0],
                borderColor: palette.amber,
                backgroundColor: palette.amberSoft,
                borderWidth: 2.5,
                fill: true,
                tension: 0.35,
                pointBackgroundColor: palette.charcoal,
                pointRadius: 4
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { grid: { display: false } },
                y: { beginAtZero: true, grid: { color: palette.grid } }
            }
        }
    });

    // 2. Most Loyal Clients (Horizontal Bar)
    const loyalChart = new Chart(document.getElementById('loyalClientsChart'), {
        type: 'bar',
        data: {
            labels: loyalNames.length ? loyalNames : ['No bookings yet'],
            datasets: [{
                label: 'Completed / Confirmed Rentals',
                data: loyalTrips.length ? loyalTrips : [0],
                backgroundColor: loyalNames.map((_, idx) => idx === 0 ? palette.amber : palette.charcoal),
                borderRadius: 999,
                barThickness: 18
            }]
        },
        options: {
            indexAxis: 'y',
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    callbacks: {
                        afterLabel: (ctx) => {
                            const spend = loyalSpend[ctx.dataIndex] ?? 0;
                            return 'Total Spend: TND ' + spend.toLocaleString();
                        }
                    }
                }
            },
            scales: {
                x: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: palette.grid } },
                y: { grid: { display: false } }
            }
        }
    });

    // 3. Fleet Category Mix (Doughnut) — Named palette + unlimited Golden-Angle fallback
    const categoryColorMap = {
        SUV:       palette.charcoal,
        SPORTS:    palette.amber,
        ELECTRIC:  palette.sage,
        LUXURY:    palette.slate,
        HATCHBACK: palette.sand,
        VAN:       '#3b6ea5',
        SEDAN:     '#8b5a2b',
        COMPACT:   '#2a8c82',
        PICKUP:    '#b5651d'
    };

    const resolveCategoryColor = (label, idx) => {
        const key = (label || '').trim().toUpperCase();
        if (categoryColorMap[key]) return categoryColorMap[key];
        const hue = Math.round((idx * 137.508) % 360);
        return 'hsl(' + hue + ', 46%, 44%)';
    };

    const fleetChart = new Chart(document.getElementById('fleetMixChart'), {
        type: 'doughnut',
        data: {
            labels: catLabels.length ? catLabels : ['Fleet'],
            datasets: [{
                data: catCounts.length ? catCounts : [1],
                backgroundColor: (catLabels.length ? catLabels : ['Fleet'])
                    .map((label, idx) => resolveCategoryColor(label, idx)),
                borderWidth: 2,
                borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '66%',
            plugins: {
                legend: { position: 'right', labels: { boxWidth: 10, usePointStyle: true } }
            }
        }
    });

    // 4. Booking Pipeline Breakdown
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
                borderRadius: 10,
                barThickness: 28
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: {
                x: { grid: { display: false } },
                y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: palette.grid } }
            }
        }
    });

    // PDF Export Handler ("Download" button)
    document.getElementById('downloadChartsPdfBtn')?.addEventListener('click', () => {
        const { jsPDF } = window.jspdf;
        const pdf = new jsPDF({ orientation: 'landscape', unit: 'mm', format: 'a4' });

        // Header banner in Atelier Charcoal + Amber accent
        pdf.setFillColor(30, 33, 36);
        pdf.rect(0, 0, 297, 24, 'F');
        pdf.setFillColor(245, 166, 35);
        pdf.rect(0, 24, 297, 1.5, 'F');

        pdf.setTextColor(255, 255, 255);
        pdf.setFont('helvetica', 'bold');
        pdf.setFontSize(15);
        pdf.text('JakLoc — Executive Fleet & Loyalty Report', 14, 15);

        pdf.setFont('helvetica', 'normal');
        pdf.setFontSize(9);
        pdf.setTextColor(215, 195, 174);
        pdf.text('Generated on ' + new Date().toLocaleDateString('en-GB', {
            day: '2-digit', month: 'short', year: 'numeric'
        }), 283, 15, { align: 'right' });

        // Helper to paint each canvas onto a clean white background before capturing
        const canvasToWhitePng = (canvas) => {
            const tmp = document.createElement('canvas');
            tmp.width = canvas.width;
            tmp.height = canvas.height;
            const ctx = tmp.getContext('2d');
            ctx.fillStyle = '#ffffff';
            ctx.fillRect(0, 0, tmp.width, tmp.height);
            ctx.drawImage(canvas, 0, 0);
            return tmp.toDataURL('image/png', 1.0);
        };

        const cards = [
            { title: '1. Monthly Revenue (TND)',       canvas: revenueChart.canvas,  x: 14,  y: 34 },
            { title: '2. Most Loyal Clients (Top 5)',  canvas: loyalChart.canvas,    x: 152, y: 34 },
            { title: '3. Fleet Category Mix',          canvas: fleetChart.canvas,    x: 14,  y: 120 },
            { title: '4. Booking Pipeline Breakdown',  canvas: pipelineChart.canvas, x: 152, y: 120 }
        ];

        cards.forEach(({ title, canvas, x, y }) => {
            pdf.setDrawColor(235, 232, 227);
            pdf.setFillColor(255, 255, 255);
            pdf.roundedRect(x, y, 131, 78, 4, 4, 'FD');

            pdf.setTextColor(30, 33, 36);
            pdf.setFont('helvetica', 'bold');
            pdf.setFontSize(10.5);
            pdf.text(title, x + 6, y + 8);

            const imgData = canvasToWhitePng(canvas);
            pdf.addImage(imgData, 'PNG', x + 5, y + 12, 121, 61);
        });

        pdf.save('JakLoc-Admin-Analytics-' + new Date().toISOString().slice(0, 10) + '.pdf');
    });
})();
</script>
</body>
</html>