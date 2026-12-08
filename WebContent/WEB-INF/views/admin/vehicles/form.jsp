<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx"   value="${pageContext.request.contextPath}" />
<c:set var="isNew" value="${formMode eq 'add'}" />
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>${isNew ? 'Add vehicle' : 'Edit vehicle'} &middot; JakLoc</title>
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
      <a class="ac-nav-item" href="${ctx}/admin/analytics"><span class="material-symbols-outlined">bar_chart</span>Analytics</a>
      <a class="ac-nav-item is-active" href="${ctx}/admin/vehicles"><span class="material-symbols-outlined">car_rental</span>Vehicle Registry</a>
      <a class="ac-nav-item" href="${ctx}/admin/users"><span class="material-symbols-outlined">group</span>Users</a>
    </nav>
  </aside>

  <div class="ac-main">

    <header class="topbar">
      <h1 class="ac-title">${isNew ? 'Add vehicle' : 'Edit vehicle'}</h1>
      <div class="topbar-actions">
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/vehicles">Back to list</a>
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

    <c:if test="${not empty error}">
      <div class="ac-alert ac-alert--error"><c:out value="${error}" /></div>
    </c:if>

    <section class="ac-form-wrap">
      <form class="ac-form" method="post" action="${ctx}/admin/vehicles">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id"     value="${vehicle.id}">

        <div class="ac-form-row">
          <div class="ac-field">
            <label for="brand">Brand</label>
            <input id="brand" name="brand" type="text" required
                   value="<c:out value='${vehicle.brand}' />">
          </div>
          <div class="ac-field">
            <label for="model">Model</label>
            <input id="model" name="model" type="text" required
                   value="<c:out value='${vehicle.model}' />">
          </div>
        </div>

        <div class="ac-form-row">
          <div class="ac-field">
            <label for="category">Category</label>
            <select id="category" name="category" required>
              <option value="">-- select --</option>
              <c:forEach var="c" items="${categories}">
                <option value="${c}" ${vehicle.category eq c ? 'selected' : ''}><c:out value="${c}" /></option>
              </c:forEach>
            </select>
          </div>
          <div class="ac-field">
            <label for="transmission">Transmission</label>
            <select id="transmission" name="transmission" required>
              <option value="">-- select --</option>
              <c:forEach var="t" items="${transmissions}">
                <option value="${t}" ${vehicle.transmission eq t ? 'selected' : ''}><c:out value="${t}" /></option>
              </c:forEach>
            </select>
          </div>
          <div class="ac-field">
            <label for="fuelType">Fuel type</label>
            <select id="fuelType" name="fuelType" required>
              <option value="">-- select --</option>
              <c:forEach var="f" items="${fuelTypes}">
                <option value="${f}" ${vehicle.fuelType eq f ? 'selected' : ''}><c:out value="${f}" /></option>
              </c:forEach>
            </select>
          </div>
        </div>

        <div class="ac-form-row">
          <div class="ac-field">
            <label for="year">Year</label>
            <input id="year" name="year" type="number" min="1900" max="2100" required
                   value="${vehicle.year > 0 ? vehicle.year : ''}">
          </div>
          <div class="ac-field">
            <label for="seats">Seats</label>
            <input id="seats" name="seats" type="number" min="1" max="20" required
                   value="${vehicle.seats > 0 ? vehicle.seats : ''}">
          </div>
          <div class="ac-field">
            <label for="doors">Doors</label>
            <input id="doors" name="doors" type="number" min="1" max="10" required
                   value="${vehicle.doors > 0 ? vehicle.doors : ''}">
          </div>
        </div>

        <div class="ac-form-row">
          <div class="ac-field">
            <label for="dailyRate">Daily rate (TND)</label>
            <input id="dailyRate" name="dailyRate" type="number" min="0.01" step="0.01" required
                   value="<c:out value='${vehicle.dailyRate}' />">
          </div>
          <div class="ac-field">
            <label for="mileage">Mileage (km)</label>
            <input id="mileage" name="mileage" type="number" min="0"
                   value="${vehicle.mileage}">
          </div>
          <div class="ac-field">
            <label for="status">Status</label>
            <select id="status" name="status">
              <c:forEach var="s" items="${statuses}">
                <option value="${s}" ${vehicle.status eq s ? 'selected' : ''}><c:out value="${s}" /></option>
              </c:forEach>
            </select>
          </div>
        </div>

        <div class="ac-form-row">
          <div class="ac-field ac-field--wide">
            <label for="location">Location</label>
            <input id="location" name="location" type="text"
                   value="<c:out value='${vehicle.location}' />">
          </div>
          <div class="ac-field ac-field--wide">
            <label for="imageUrl">Image URL</label>
            <input id="imageUrl" name="imageUrl" type="text"
                   placeholder="https://example.com/car.jpg or /assets/images/..."
                   value="<c:out value='${vehicle.imageUrl}' />">
          </div>
        </div>

        <div class="ac-field">
          <label for="description">Description</label>
          <textarea id="description" name="description" rows="3"><c:out value="${vehicle.description}" /></textarea>
        </div>

        <div class="ac-form-actions">
          <a class="btn btn-ghost" href="${ctx}/admin/vehicles">Cancel</a>
          <button class="btn" data-kind="primary" type="submit">
            ${isNew ? 'Add vehicle' : 'Save changes'}
          </button>
        </div>

      </form>
    </section>

  </div>
</div>

</body>
</html>
