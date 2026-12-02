<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="My bookings" />
<c:set var="activeNav" value="bookings" />
<%@ include file="/WEB-INF/views/client/includes/head.jspf" %>
<%@ include file="/WEB-INF/views/client/includes/header.jspf" %>

<main class="dashboard">
    <section class="client-page-head">
        <p class="eyebrow">Reservations</p>
        <h1>My bookings</h1>
    </section>

    <c:if test="${param.booked eq '1'}">
        <div class="alert alert-success" role="status">Reservation submitted. Waiting for admin approval.</div>
    </c:if>

    <c:choose>
        <c:when test="${empty bookings}">
            <div class="empty-state">
                <div class="empty-state__icon">
                    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 0 1 2.25-2.25h13.5A2.25 2.25 0 0 1 21 7.5v11.25m-18 0A2.25 2.25 0 0 0 5.25 21h13.5A2.25 2.25 0 0 0 21 18.75m-18 0v-7.5A2.25 2.25 0 0 1 5.25 9h13.5A2.25 2.25 0 0 1 21 11.25v7.5" />
                    </svg>
                </div>
                <h2>No bookings yet</h2>
                <p>Browse the fleet and reserve a vehicle to get started.</p>
                <a class="btn btn-primary btn-sm" href="${ctx}/client/vehicles">Browse vehicles</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="booking-grid">
                <c:forEach var="b" items="${bookings}">
                    <c:set var="statusLower" value="${b.status eq 'CONFIRMED' ? 'confirmed' : b.status eq 'REJECTED' ? 'rejected' : 'pending'}" />
                    <article class="booking-card booking-card--${statusLower}">

                        <%-- Coloured media strip --%>
                        <div class="booking-card__media">
                            <img src="${ctx}/assets/images/vehicles/vehicle-placeholder.svg"
                                 alt="${b.vehicleName}"
                                 class="booking-card__img" />
                            <span class="booking-card__status-badge
                                booking-card__status-badge--${b.status eq 'CONFIRMED' ? 'confirmed' : b.status eq 'REJECTED' ? 'rejected' : 'pending'}">
                                <c:choose>
                                    <c:when test="${b.status eq 'CONFIRMED'}">
                                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M16.704 4.153a.75.75 0 0 1 .143 1.052l-8 10.5a.75.75 0 0 1-1.127.075l-4.5-4.5a.75.75 0 0 1 1.06-1.06l3.894 3.893 7.48-9.817a.75.75 0 0 1 1.05-.143Z" clip-rule="evenodd" /></svg>
                                        Confirmed
                                    </c:when>
                                    <c:when test="${b.status eq 'REJECTED'}">
                                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor"><path d="M6.28 5.22a.75.75 0 0 0-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 1 0 1.06 1.06L10 11.06l3.72 3.72a.75.75 0 1 0 1.06-1.06L11.06 10l3.72-3.72a.75.75 0 0 0-1.06-1.06L10 8.94 6.28 5.22Z" /></svg>
                                        Rejected
                                    </c:when>
                                    <c:otherwise>
                                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M10 18a8 8 0 1 0 0-16 8 8 0 0 0 0 16Zm.75-13a.75.75 0 0 0-1.5 0v5c0 .414.336.75.75.75h4a.75.75 0 0 0 0-1.5h-3.25V5Z" clip-rule="evenodd" /></svg>
                                        Pending
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </div>

                        <%-- Card body --%>
                        <div class="booking-card__body">
                            <div class="booking-card__head">
                                <div>
                                    <p class="booking-card__ref">#<c:out value="${b.id}" /></p>
                                    <h3 class="booking-card__name"><c:out value="${b.vehicleName}" /></h3>
                                </div>
                                <div class="booking-card__price">
                                    <strong>
                                        TND <fmt:formatNumber value="${b.totalPrice}" minFractionDigits="0" maxFractionDigits="0" />
                                    </strong>
                                    <span>total</span>
                                </div>
                            </div>

                            <div class="booking-card__dates">
                                <div class="booking-card__date-item">
                                    <span class="booking-card__date-label">Pick-up</span>
                                    <strong><c:out value="${b.startDate}" /></strong>
                                </div>
                                <div class="booking-card__date-arrow">
                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M3 10a.75.75 0 0 1 .75-.75h10.638L10.23 5.29a.75.75 0 1 1 1.04-1.08l5.5 5.25a.75.75 0 0 1 0 1.08l-5.5 5.25a.75.75 0 1 1-1.04-1.08l4.158-3.96H3.75A.75.75 0 0 1 3 10Z" clip-rule="evenodd" /></svg>
                                </div>
                                <div class="booking-card__date-item booking-card__date-item--end">
                                    <span class="booking-card__date-label">Return</span>
                                    <strong><c:out value="${b.endDate}" /></strong>
                                </div>
                                <div class="booking-card__duration">
                                    <c:out value="${b.days}" /> day<c:if test="${b.days ne 1}">s</c:if>
                                </div>
                            </div>

                            <c:if test="${b.status eq 'CONFIRMED'}">
                                <div class="booking-card__info">
                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M18 10a8 8 0 1 1-16 0 8 8 0 0 1 16 0Zm-7-4a1 1 0 1 1-2 0 1 1 0 0 1 2 0ZM9 9a.75.75 0 0 0 0 1.5h.253a.25.25 0 0 1 .244.304l-.459 2.066A1.75 1.75 0 0 0 10.747 15H11a.75.75 0 0 0 0-1.5h-.253a.25.25 0 0 1-.244-.304l.459-2.066A1.75 1.75 0 0 0 9.253 9H9Z" clip-rule="evenodd" /></svg>
                                    Your reservation is confirmed. Please arrive on time.
                                </div>
                            </c:if>
                            <c:if test="${b.status eq 'REJECTED'}">
                                <div class="booking-card__info booking-card__info--rejected">
                                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor"><path fill-rule="evenodd" d="M8.485 2.495c.673-1.167 2.357-1.167 3.03 0l6.28 10.875c.673 1.167-.17 2.625-1.516 2.625H3.72c-1.347 0-2.189-1.458-1.515-2.625L8.485 2.495ZM10 5a.75.75 0 0 1 .75.75v3.5a.75.75 0 0 1-1.5 0v-3.5A.75.75 0 0 1 10 5Zm0 9a1 1 0 1 0 0-2 1 1 0 0 0 0 2Z" clip-rule="evenodd" /></svg>
                                    This request was not approved. Browse the fleet to book another vehicle.
                                </div>
                            </c:if>
                        </div>

                        <%-- Card footer --%>
                        <div class="booking-card__footer">
                            <a href="${ctx}/client/vehicles/${b.vehicleId}" class="btn btn-ghost btn-sm">View vehicle</a>
                            <c:if test="${b.status eq 'REJECTED'}">
                                <a href="${ctx}/client/vehicles" class="btn btn-primary btn-sm">Book again</a>
                            </c:if>
                        </div>

                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/client/includes/footer.jspf" %>
