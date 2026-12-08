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
      <a class="ac-nav-item" href="${ctx}/admin/analytics"><span class="material-symbols-outlined">bar_chart</span>Analytics</a>
      <a class="ac-nav-item" href="${ctx}/admin/vehicles"><span class="material-symbols-outlined">car_rental</span>Vehicle Registry</a>
      <a class="ac-nav-item" href="${ctx}/admin/users"><span class="material-symbols-outlined">group</span>Users</a>
    </nav>
  </aside>

  <div class="ac-main">

    <header class="topbar">
      <h1 class="ac-title">Rental Requests &amp; Validation</h1>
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

    <div class="ac-filters" role="tablist" aria-label="Filter requests">
      <a class="ac-pill ${activeFilter eq 'all'       ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=all">All (<c:out value="${stats.total}" />)</a>
      <a class="ac-pill ${activeFilter eq 'pending'   ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=pending">Pending (<c:out value="${stats.pending}" />)</a>
      <a class="ac-pill ${activeFilter eq 'confirmed' ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=confirmed">Confirmed (<c:out value="${stats.confirmed}" />)</a>
      <a class="ac-pill ${activeFilter eq 'rejected'  ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=rejected">Rejected (<c:out value="${stats.rejected}" />)</a>
      <a class="ac-pill ${activeFilter eq 'cancelled' ? 'is-active' : ''}" href="${ctx}/admin/dashboard?filter=cancelled">Cancelled (<c:out value="${stats.cancelled}" />)</a>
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
</body>
</html>