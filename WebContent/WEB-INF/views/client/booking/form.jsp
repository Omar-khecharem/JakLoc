<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Book ${vehicle.displayName}" />
<c:set var="activeNav" value="vehicles" />
<%@ include file="/WEB-INF/views/client/includes/head.jspf" %>
<%@ include file="/WEB-INF/views/client/includes/header.jspf" %>

<main class="dashboard">
    <nav class="detail-breadcrumb" aria-label="Breadcrumb">
        <a href="${ctx}/client/vehicles">Vehicles</a>
        <span aria-hidden="true">/</span>
        <a href="${ctx}/client/vehicles/${vehicle.id}"><c:out value="${vehicle.displayName}" /></a>
        <span aria-hidden="true">/</span>
        <span aria-current="page">Book</span>
    </nav>

    <section class="client-page-head">
        <p class="eyebrow">New reservation</p>
        <h1>Book the <c:out value="${vehicle.displayName}" /></h1>
        <p>TND <fmt:formatNumber value="${vehicle.dailyRate}" minFractionDigits="0" maxFractionDigits="0" /> per day &middot; <c:out value="${vehicle.location}" /></p>
    </section>

    <c:if test="${not empty error}">
        <div class="alert alert-error" role="alert"><c:out value="${error}" /></div>
    </c:if>

    <form class="auth-form" style="max-width:480px" method="post" action="${ctx}/client/booking">
        <input type="hidden" name="vehicleId" value="${vehicle.id}">

        <div class="field">
            <label for="startDate">Pick-up date</label>
            <input class="input" type="date" id="startDate" name="startDate" required>
        </div>

        <div class="field">
            <label for="endDate">Return date</label>
            <input class="input" type="date" id="endDate" name="endDate" required>
        </div>

        <button class="btn btn-primary btn-block" type="submit">Confirm reservation</button>
        <a class="btn btn-ghost btn-block" href="${ctx}/client/vehicles/${vehicle.id}">Cancel</a>
    </form>
</main>

<%@ include file="/WEB-INF/views/client/includes/footer.jspf" %>
