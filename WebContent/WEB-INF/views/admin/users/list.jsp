<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Users &middot; JakLoc</title>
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
      <h1 class="ac-title">Users</h1>
      <div class="topbar-actions">
        <a class="btn" data-kind="primary" href="${ctx}/admin/users?new=true">
          <span class="material-symbols-outlined">add</span>Add user
        </a>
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

    <c:if test="${param.saved eq 'true'}">
      <div class="ac-alert ac-alert--success">User saved successfully.</div>
    </c:if>
    <c:if test="${param.deleted eq 'true'}">
      <div class="ac-alert ac-alert--success">User deleted.</div>
    </c:if>

    <section class="ac-table-wrap">
      <c:choose>
        <c:when test="${empty users}">
          <div class="ac-empty">
            <span class="material-symbols-outlined" aria-hidden="true">group</span>
            <h2>No users yet</h2>
            <p><a href="${ctx}/admin/users?new=true">Add the first user</a> to get started.</p>
          </div>
        </c:when>
        <c:otherwise>
          <table class="ac-table">
            <thead>
              <tr>
                <th>#</th>
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Role</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="u" items="${users}">
                <tr>
                  <td><c:out value="${u.id}" /></td>
                  <td><strong><c:out value="${u.fullName}" /></strong></td>
                  <td><c:out value="${u.email}" /></td>
                  <td><c:out value="${u.phone}" /></td>
                  <td>
                    <span class="ac-status" data-tone="${u.role.name() eq 'ADMIN' ? 'pending' : 'validated'}">
                      <c:out value="${u.role}" />
                    </span>
                  </td>
                  <td class="ac-row-actions">
                    <a class="btn btn-sm btn-ghost" href="${ctx}/admin/users?id=${u.id}">
                      <span class="material-symbols-outlined">edit</span>
                    </a>
                    <c:if test="${sessionScope.authenticatedUser.id ne u.id}">
                      <form method="post" action="${ctx}/admin/users" onsubmit="return confirm('Delete ${u.fullName}?')">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${u.id}">
                        <button type="submit" class="btn btn-sm" data-kind="danger">
                          <span class="material-symbols-outlined">delete</span>
                        </button>
                      </form>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </c:otherwise>
      </c:choose>
    </section>
  </div>
</div>
</body>
</html>
