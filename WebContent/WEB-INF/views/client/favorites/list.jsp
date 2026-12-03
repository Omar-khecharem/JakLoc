<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Favorites" />
<c:set var="activeNav" value="favorites" />
<%@ include file="/WEB-INF/views/client/includes/head.jspf" %>
<%@ include file="/WEB-INF/views/client/includes/header.jspf" %>

<main class="dashboard favorites-page">
    <section class="client-page-head">
        <p class="eyebrow">Saved cars</p>
        <h1>Favorites</h1>
        <p>
            Vehicles you save from the catalogue are collected here so you can
            compare them and book with one click.
        </p>
    </section>

    <c:if test="${param.removed eq '1'}">
        <div class="alert alert-success" role="status">
            The vehicle has been removed from your favorites.
        </div>
    </c:if>

    <section class="favorites-list" aria-labelledby="favorites-title">
        <div class="client-section-head">
            <div>
                <p class="eyebrow">Your selection</p>
                <h2 id="favorites-title">Saved vehicles</h2>
            </div>
            <span class="catalog-toolbar__count">
                <strong><c:out value="${fn:length(favorites)}" /></strong>
                saved car<c:if test="${fn:length(favorites) ne 1}">s</c:if>
            </span>
        </div>

        <c:choose>
            <c:when test="${empty favorites}">
                <div class="empty-state">
                    <span class="empty-state__icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" focusable="false">
                            <path d="M12 20s-7-4.35-7-10a4 4 0 0 1 7-2.65A4 4 0 0 1 19 10c0 5.65-7 10-7 10Z"
                                  fill="none" stroke="currentColor" stroke-width="1.6"
                                  stroke-linejoin="round"/>
                        </svg>
                    </span>
                    <h2>No favorites yet</h2>
                    <p>
                        Tap the heart on a vehicle in the catalogue or on its details
                        page and it will appear here.
                    </p>
                    <a class="btn btn-primary btn-sm" href="${ctx}/client/vehicles">Browse the fleet</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="vehicle-grid">
                    <c:forEach var="vehicle" items="${favorites}">
                        <%@ include file="/WEB-INF/views/client/includes/vehicle-card.jspf" %>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/client/includes/footer.jspf" %>
