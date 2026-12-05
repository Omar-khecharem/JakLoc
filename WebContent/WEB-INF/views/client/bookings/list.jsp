<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="My bookings" />
<c:set var="activeNav" value="bookings" />
<%@ include file="/WEB-INF/views/client/includes/head.jspf" %>
<%@ include file="/WEB-INF/views/client/includes/header.jspf" %>

<main class="dashboard bookings-page">
    <section class="client-page-head">
        <p class="eyebrow">Reservations</p>
        <h1>My bookings</h1>
        <p>
            Book a car, review your upcoming rentals and cancel a request when
            your plans change.
        </p>
    </section>

    <c:if test="${param.created eq '1'}">
        <div class="alert alert-success" role="status">
            Your booking request has been sent. It is waiting for confirmation.
        </div>
    </c:if>
    <c:if test="${param.cancelled eq '1'}">
        <div class="alert alert-success" role="status">
            Your booking has been cancelled.
        </div>
    </c:if>
    <c:if test="${not empty formError}">
        <div class="alert alert-error" role="alert">
            <c:out value="${formError}" />
        </div>
    </c:if>

    <c:choose>
        <c:when test="${not empty bookingVehicle}">
            <section class="booking-panel" aria-labelledby="booking-form-title">
                <div class="booking-vehicle">
                    <div class="booking-vehicle__media vehicle-card__media--${bookingVehicle.category.cssClass}">
                        <c:choose>
                            <c:when test="${not empty bookingVehicle.imageUrl}">
                                <c:set var="bookingVehicleImageSrc" value="${bookingVehicle.imageUrl}" />
                                <c:if test="${fn:startsWith(bookingVehicle.imageUrl, '/') and not fn:startsWith(bookingVehicle.imageUrl, '//') and (empty ctx or not fn:startsWith(bookingVehicle.imageUrl, ctx))}">
                                    <c:set var="bookingVehicleImageSrc" value="${ctx}${bookingVehicle.imageUrl}" />
                                </c:if>
                                <img src="${fn:escapeXml(bookingVehicleImageSrc)}"
                                     alt="${fn:escapeXml(bookingVehicle.displayName)}"
                                     referrerpolicy="no-referrer"
                                     data-fallback-src="${ctx}/assets/images/vehicles/vehicle-placeholder.svg"
                                     data-fallback-class="booking-vehicle__placeholder"
                                     width="800" height="500">
                            </c:when>
                            <c:otherwise>
                                <img class="booking-vehicle__placeholder"
                                     src="${ctx}/assets/images/vehicles/vehicle-placeholder.svg"
                                     alt="" width="800" height="500">
                            </c:otherwise>
                        </c:choose>
                        <span class="vehicle-card__category"><c:out value="${bookingVehicle.category.label}" /></span>
                    </div>
                    <div class="booking-vehicle__body">
                        <p class="vehicle-card__brand"><c:out value="${bookingVehicle.brand}" /></p>
                        <h2><c:out value="${bookingVehicle.model}" /></h2>
                        <p class="booking-vehicle__lead"><c:out value="${bookingVehicle.description}" /></p>
                        <dl class="account-list">
                            <div>
                                <dt>Daily rate</dt>
                                <dd>
                                    <c:choose>
                                        <c:when test="${not empty bookingVehicle.dailyRate}">
                                            TND <fmt:formatNumber value="${bookingVehicle.dailyRate}"
                                                                  minFractionDigits="0"
                                                                  maxFractionDigits="0" />
                                        </c:when>
                                        <c:otherwise>On request</c:otherwise>
                                    </c:choose>
                                </dd>
                            </div>
                            <div>
                                <dt>Pickup point</dt>
                                <dd><c:out value="${bookingVehicle.location}" /></dd>
                            </div>
                            <div>
                                <dt>Gearbox</dt>
                                <dd><c:out value="${bookingVehicle.transmission.label}" /></dd>
                            </div>
                            <div>
                                <dt>Seats</dt>
                                <dd><c:out value="${bookingVehicle.seats}" /></dd>
                            </div>
                        </dl>
                    </div>
                </div>

                <div class="booking-form-card">
                    <p class="eyebrow">New reservation</p>
                    <h2 id="booking-form-title">Book the <c:out value="${bookingVehicle.displayName}" /></h2>
                    <p class="booking-form-lead">
                        Choose your pickup and return dates. The total is calculated
                        from the daily rate and the number of days.
                    </p>

                    <form class="booking-form"
                          action="${ctx}/client/bookings"
                          method="post"
                          data-booking-form
                          data-daily-rate="${bookingVehicle.dailyRate}">
                        <input type="hidden" name="action" value="create">
                        <input type="hidden" name="vehicleId" value="${bookingVehicle.id}">

                        <div class="booking-date-grid">
                            <div class="field">
                                <label for="pickupDate">Pickup date</label>
                                <input class="input" type="date" id="pickupDate"
                                       name="pickupDate" required
                                       min="${today}"
                                       value="${fn:escapeXml(pickupDate)}"
                                       data-booking-pickup>
                            </div>
                            <div class="field">
                                <label for="returnDate">Return date</label>
                                <input class="input" type="date" id="returnDate"
                                       name="returnDate" required
                                       min="${today}"
                                       value="${fn:escapeXml(returnDate)}"
                                       data-booking-return>
                            </div>
                        </div>

                        <div class="booking-estimate">
                            <span>Estimated total</span>
                            <strong data-booking-total>
                                <c:choose>
                                    <c:when test="${not empty estimatedTotal}">
                                        TND <fmt:formatNumber value="${estimatedTotal}"
                                                              minFractionDigits="2"
                                                              maxFractionDigits="2" />
                                    </c:when>
                                    <c:otherwise>&mdash;</c:otherwise>
                                </c:choose>
                            </strong>
                            <small data-booking-duration>
                                <c:choose>
                                    <c:when test="${not empty estimatedDays}">
                                        <c:out value="${estimatedDays}" />
                                        day<c:if test="${estimatedDays ne 1}">s</c:if> selected
                                    </c:when>
                                    <c:otherwise>Select both dates</c:otherwise>
                                </c:choose>
                            </small>
                        </div>

                        <div class="booking-form-actions">
                            <button class="btn btn-primary" type="submit">Request booking</button>
                            <a class="btn btn-ghost" href="${ctx}/client/vehicles">Change vehicle</a>
                        </div>
                    </form>

                    <p class="booking-form-note">
                        Rates are per day in Tunisian dinars. Your request stays
                        pending until the JakLoc team confirms it.
                    </p>
                </div>
            </section>
        </c:when>
        <c:otherwise>
            <section class="booking-callout" aria-labelledby="booking-callout-title">
                <div>
                    <p class="eyebrow">Ready to book?</p>
                    <h2 id="booking-callout-title">Pick a car to start a reservation.</h2>
                    <p>Open the catalogue, choose an available vehicle and set your dates.</p>
                </div>
                <a class="btn btn-primary" href="${ctx}/client/vehicles">Browse the fleet</a>
            </section>
        </c:otherwise>
    </c:choose>

    <section class="booking-history" aria-labelledby="bookings-title">
        <div class="client-section-head">
            <div>
                <p class="eyebrow">History</p>
                <h2 id="bookings-title">Your reservations</h2>
            </div>
            <span class="catalog-toolbar__count">
                <strong><c:out value="${fn:length(bookings)}" /></strong>
                booking<c:if test="${fn:length(bookings) ne 1}">s</c:if>
            </span>
        </div>

        <c:choose>
            <c:when test="${empty bookings}">
                <div class="empty-state">
                    <span class="empty-state__icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" focusable="false">
                            <path d="M7 3v3M17 3v3M4 9h16M5 5h14a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1Z"
                                  fill="none" stroke="currentColor" stroke-width="1.7"
                                  stroke-linecap="round" stroke-linejoin="round"/>
                        </svg>
                    </span>
                    <h2>No bookings yet</h2>
                    <p>
                        You have not requested a car yet. Choose a vehicle from the
                        catalogue and your bookings will appear here.
                    </p>
                    <a class="btn btn-primary btn-sm" href="${ctx}/client/vehicles">Find a car</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="booking-list">
                    <c:forEach var="booking" items="${bookings}">
                        <article class="booking-card">
                            <div class="booking-card__main">
                                <c:choose>
                                    <c:when test="${not empty booking.vehicle}">
                                        <div class="booking-card__media vehicle-card__media--${booking.vehicle.category.cssClass}">
                                            <c:choose>
                                                <c:when test="${not empty booking.vehicle.imageUrl}">
                                                    <c:set var="bookingCardImageSrc" value="${booking.vehicle.imageUrl}" />
                                                    <c:if test="${fn:startsWith(booking.vehicle.imageUrl, '/') and not fn:startsWith(booking.vehicle.imageUrl, '//') and (empty ctx or not fn:startsWith(booking.vehicle.imageUrl, ctx))}">
                                                        <c:set var="bookingCardImageSrc" value="${ctx}${booking.vehicle.imageUrl}" />
                                                    </c:if>
                                                    <img src="${fn:escapeXml(bookingCardImageSrc)}"
                                                         alt="${fn:escapeXml(booking.vehicle.displayName)}"
                                                         referrerpolicy="no-referrer"
                                                         data-fallback-src="${ctx}/assets/images/vehicles/vehicle-placeholder.svg"
                                                         data-fallback-class="booking-card__placeholder"
                                                         width="240" height="180">
                                                </c:when>
                                                <c:otherwise>
                                                    <img class="booking-card__placeholder"
                                                         src="${ctx}/assets/images/vehicles/vehicle-placeholder.svg"
                                                         alt="" width="240" height="180">
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="booking-card__media vehicle-card__media--sedan">
                                            <img class="booking-card__placeholder"
                                                 src="${ctx}/assets/images/vehicles/vehicle-placeholder.svg"
                                                 alt="" width="240" height="180">
                                        </div>
                                    </c:otherwise>
                                </c:choose>

                                <div class="booking-card__copy">
                                    <div class="booking-card__head">
                                        <div>
                                            <p class="vehicle-card__brand">
                                                <c:choose>
                                                    <c:when test="${not empty booking.vehicle}">
                                                        <c:out value="${booking.vehicle.brand}" />
                                                    </c:when>
                                                    <c:otherwise>Vehicle</c:otherwise>
                                                </c:choose>
                                            </p>
                                            <h3><c:out value="${booking.vehicleDisplayName}" /></h3>
                                        </div>
                                        <span class="booking-status booking-status--${booking.status.cssClass}">
                                            <c:out value="${booking.status.label}" />
                                        </span>
                                    </div>

                                    <dl class="booking-facts">
                                        <div>
                                            <dt>Pickup</dt>
                                            <dd><c:out value="${booking.pickupDateLabel}" /></dd>
                                        </div>
                                        <div>
                                            <dt>Return</dt>
                                            <dd><c:out value="${booking.returnDateLabel}" /></dd>
                                        </div>
                                        <div>
                                            <dt>Duration</dt>
                                            <dd>
                                                <c:out value="${booking.durationDays}" />
                                                day<c:if test="${booking.durationDays ne 1}">s</c:if>
                                            </dd>
                                        </div>
                                        <div>
                                            <dt>Pickup point</dt>
                                            <dd>
                                                <c:choose>
                                                    <c:when test="${not empty booking.pickupLocation}">
                                                        <c:out value="${booking.pickupLocation}" />
                                                    </c:when>
                                                    <c:otherwise>&mdash;</c:otherwise>
                                                </c:choose>
                                            </dd>
                                        </div>
                                    </dl>
                                </div>
                            </div>

                            <div class="booking-card__aside">
                                <div class="booking-total">
                                    <span>Total</span>
                                    <strong>
                                        <c:choose>
                                            <c:when test="${not empty booking.totalAmount}">
                                                TND <fmt:formatNumber value="${booking.totalAmount}"
                                                                      minFractionDigits="2"
                                                                      maxFractionDigits="2" />
                                            </c:when>
                                            <c:otherwise>&mdash;</c:otherwise>
                                        </c:choose>
                                    </strong>
                                    <small>Booking #<c:out value="${booking.id}" /></small>
                                </div>

                                <c:if test="${booking.status.cancellable}">
                                    <form class="booking-cancel"
                                          action="${ctx}/client/bookings"
                                          method="post"
                                          data-confirm="Cancel this booking?">
                                        <input type="hidden" name="action" value="cancel">
                                        <input type="hidden" name="bookingId" value="${booking.id}">
                                        <button class="btn btn-ghost btn-sm" type="submit">
                                            Cancel booking
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/client/includes/footer.jspf" %>
