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
<title>${isNew ? 'Add user' : 'Edit user'} &middot; JakLoc</title>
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
      <a class="ac-nav-item" href="${ctx}/admin/vehicles"><span class="material-symbols-outlined">car_rental</span>Vehicle Registry</a>
      <a class="ac-nav-item is-active" href="${ctx}/admin/users"><span class="material-symbols-outlined">group</span>Users</a>
    </nav>
  </aside>

  <div class="ac-main">
    <header class="topbar">
      <h1 class="ac-title">${isNew ? 'Add user' : 'Edit user'}</h1>
      <div class="topbar-actions">
        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/users">Back to list</a>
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
      <form class="ac-form" method="post" action="${ctx}/admin/users">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id"     value="${user.id}">

        <div class="ac-form-row">
          <div class="ac-field">
            <label for="fullName">Full name</label>
            <input id="fullName" name="fullName" type="text" required value="<c:out value='${user.fullName}' />">
          </div>
          <div class="ac-field">
            <label for="email">Email</label>
            <input id="email" name="email" type="email" required value="<c:out value='${user.email}' />">
          </div>
        </div>

        <div class="ac-form-row">
          <div class="ac-field">
            <label for="phone">Phone</label>
            <input id="phone" name="phone" type="text" required value="<c:out value='${user.phone}' />">
          </div>
          <div class="ac-field">
            <label for="role">Role</label>
            <select id="role" name="role" required>
              <c:forEach var="r" items="${roles}">
                <option value="${r}" ${user.role eq r ? 'selected' : ''}><c:out value="${r}" /></option>
              </c:forEach>
            </select>
          </div>
          <div class="ac-field">
            <label for="password">${isNew ? 'Password' : 'New password (optional)'}</label>
            <input id="password" name="password" type="password" ${isNew ? 'required' : ''}>
          </div>
        </div>

        <div class="ac-form-actions">
          <a class="btn btn-ghost" href="${ctx}/admin/users">Cancel</a>
          <button class="btn" data-kind="primary" type="submit">${isNew ? 'Add user' : 'Save changes'}</button>
        </div>
      </form>
    </section>
  </div>
</div>
</body>
</html>
