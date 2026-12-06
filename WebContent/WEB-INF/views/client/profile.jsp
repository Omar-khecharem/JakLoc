<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Profile" />
<c:set var="activeNav" value="profile" />
<c:set var="currentUser" value="${sessionScope.authenticatedUser}" />
<c:set var="formFullName" value="${profileFullName != null ? profileFullName : currentUser.fullName}" />
<c:set var="formEmail" value="${profileEmail != null ? profileEmail : currentUser.email}" />
<c:set var="formPhone" value="${profilePhone != null ? profilePhone : currentUser.phone}" />
<%@ include file="/WEB-INF/views/client/includes/head.jspf" %>
<%@ include file="/WEB-INF/views/client/includes/header.jspf" %>

<main class="dashboard client-profile">
    <section class="client-page-head">
        <p class="eyebrow">Account</p>
        <h1>Your profile</h1>
        <p>
            Update the personal details linked to your account, or choose a new
            password. Changes are saved immediately.
        </p>
    </section>

    <c:if test="${param.updated eq '1' or param.passwordUpdated eq '1' or param.avatarUpdated eq '1'}">
        <div class="profile-alerts" aria-live="polite">
            <c:if test="${param.avatarUpdated eq '1'}">
                <div class="alert alert-success" role="status">Your profile picture has been updated.</div>
            </c:if>
            <c:if test="${param.updated eq '1'}">
                <div class="alert alert-success" role="status">Your profile has been updated.</div>
            </c:if>
            <c:if test="${param.passwordUpdated eq '1'}">
                <div class="alert alert-success" role="status">Your password has been updated.</div>
            </c:if>
        </div>
    </c:if>

    <div class="profile-layout">
        <div class="profile-main">

            <section class="info-card profile-card" aria-labelledby="profile-avatar-title">
                <p class="eyebrow">Profile picture</p>
                <h2 id="profile-avatar-title">Avatar</h2>
                <p>Upload a JPG, PNG, or WebP image (max 2 MB).</p>

                <c:if test="${not empty avatarError}">
                    <div class="alert alert-error profile-form-alert" role="alert">
                        <p><c:out value="${avatarError}" /></p>
                    </div>
                </c:if>

                <form class="profile-form"
                      action="${ctx}/client/profile"
                      method="post"
                      enctype="multipart/form-data"
                      novalidate>
                    <input type="hidden" name="action" value="avatar">

                    <div class="profile-avatar-preview" style="display: flex; align-items: center; gap: 1rem; margin-bottom: 1rem;">
                        <c:choose>
                            <c:when test="${not empty currentUser.avatarFilename}">
                                <img src="${ctx}/uploads/avatars/${fn:escapeXml(currentUser.avatarFilename)}"
                                     alt="${fn:escapeXml(currentUser.fullName)}"
                                     width="72"
                                     height="72"
                                     style="width: 72px; height: 72px; border-radius: 50%; object-fit: cover;">
                            </c:when>
                            <c:otherwise>
                                <div class="avatar-fallback"
                                     aria-hidden="true"
                                     style="width: 72px; height: 72px; border-radius: 50%; display: grid; place-items: center; font-weight: 700; font-size: 1.5rem; background: var(--surface-2, #e2e8f0); color: var(--text-1, #0f172a);">
                                    <c:out value="${fn:toUpperCase(fn:substring(currentUser.fullName, 0, 1))}" />
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <div class="field" style="flex: 1; margin: 0;">
                            <label for="avatar">Choose image</label>
                            <input class="input"
                                   type="file"
                                   id="avatar"
                                   name="avatar"
                                   accept="image/jpeg,image/png,image/webp"
                                   required
                                   aria-invalid="${not empty avatarError ? 'true' : 'false'}"
                                   aria-describedby="${not empty avatarError ? 'avatar-error' : 'avatar-hint'}">
                            <c:choose>
                                <c:when test="${not empty avatarError}">
                                    <p class="field-error" id="avatar-error"><c:out value="${avatarError}" /></p>
                                </c:when>
                                <c:otherwise>
                                    <p class="field-hint" id="avatar-hint">JPG, PNG, or WebP up to 2 MB.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="profile-form__actions">
                        <button class="btn btn-primary" type="submit">Upload avatar</button>
                    </div>
                </form>
            </section>

            <section class="info-card profile-card" aria-labelledby="profile-details-title">
                <p class="eyebrow">Personal information</p>
                <h2 id="profile-details-title">Edit your details</h2>
                <p>This information appears on your bookings and in the header.</p>

                <c:if test="${not empty profileErrors}">
                    <div class="alert alert-error profile-form-alert" role="alert">
                        <p>Please fix the following:</p>
                        <ul>
                            <c:forEach var="error" items="${profileErrors}">
                                <li><c:out value="${error.value}" /></li>
                            </c:forEach>
                        </ul>
                    </div>
                </c:if>

                <form class="profile-form" action="${ctx}/client/profile" method="post" novalidate>
                    <input type="hidden" name="action" value="profile">

                    <div class="field">
                        <label for="fullName">Full name</label>
                        <input class="input"
                               type="text"
                               id="fullName"
                               name="fullName"
                               value="${fn:escapeXml(formFullName)}"
                               placeholder="Omar Khecherem"
                               autocomplete="name"
                               maxlength="80"
                               required
                               aria-invalid="${not empty profileErrors.fullName ? 'true' : 'false'}"
                               aria-describedby="${not empty profileErrors.fullName ? 'fullName-error' : ''}">
                        <c:if test="${not empty profileErrors.fullName}">
                            <p class="field-error" id="fullName-error"><c:out value="${profileErrors.fullName}" /></p>
                        </c:if>
                    </div>

                    <div class="profile-form__row">
                        <div class="field">
                            <label for="email">Email address</label>
                            <input class="input"
                                   type="email"
                                   id="email"
                                   name="email"
                                   value="${fn:escapeXml(formEmail)}"
                                   placeholder="you@example.com"
                                   autocomplete="email"
                                   maxlength="254"
                                   required
                                   aria-invalid="${not empty profileErrors.email ? 'true' : 'false'}"
                                   aria-describedby="${not empty profileErrors.email ? 'email-error' : ''}">
                            <c:if test="${not empty profileErrors.email}">
                                <p class="field-error" id="email-error"><c:out value="${profileErrors.email}" /></p>
                            </c:if>
                        </div>

                        <div class="field">
                            <label for="phone">Phone number</label>
                            <input class="input"
                                   type="tel"
                                   id="phone"
                                   name="phone"
                                   value="${fn:escapeXml(formPhone)}"
                                   placeholder="+216 20 123 456"
                                   autocomplete="tel"
                                   maxlength="20"
                                   required
                                   aria-invalid="${not empty profileErrors.phone ? 'true' : 'false'}"
                                   aria-describedby="${not empty profileErrors.phone ? 'phone-error' : ''}">
                            <c:if test="${not empty profileErrors.phone}">
                                <p class="field-error" id="phone-error"><c:out value="${profileErrors.phone}" /></p>
                            </c:if>
                        </div>
                    </div>

                    <div class="profile-form__actions">
                        <button class="btn btn-primary" type="submit">Save changes</button>
                        <a class="btn btn-ghost" href="${ctx}/client/dashboard">Cancel</a>
                    </div>
                </form>
            </section>

            <section class="info-card profile-card" aria-labelledby="profile-password-title">
                <p class="eyebrow">Security</p>
                <h2 id="profile-password-title">Change password</h2>
                <p>Enter your current password, then choose a new one.</p>

                <c:if test="${not empty passwordErrors}">
                    <div class="alert alert-error profile-form-alert" role="alert">
                        <p>Please fix the following:</p>
                        <ul>
                            <c:forEach var="error" items="${passwordErrors}">
                                <li><c:out value="${error.value}" /></li>
                            </c:forEach>
                        </ul>
                    </div>
                </c:if>

                <form class="profile-form" action="${ctx}/client/profile" method="post" novalidate>
                    <input type="hidden" name="action" value="password">

                    <div class="field">
                        <label for="currentPassword">Current password</label>
                        <input class="input"
                               type="password"
                               id="currentPassword"
                               name="currentPassword"
                               placeholder="Your current password"
                               autocomplete="current-password"
                               maxlength="64"
                               required
                               aria-invalid="${not empty passwordErrors.currentPassword ? 'true' : 'false'}"
                               aria-describedby="${not empty passwordErrors.currentPassword ? 'currentPassword-error' : ''}">
                        <c:if test="${not empty passwordErrors.currentPassword}">
                            <p class="field-error" id="currentPassword-error"><c:out value="${passwordErrors.currentPassword}" /></p>
                        </c:if>
                    </div>

                    <div class="profile-form__row">
                        <div class="field">
                            <label for="newPassword">New password</label>
                            <input class="input"
                                   type="password"
                                   id="newPassword"
                                   name="newPassword"
                                   placeholder="At least 8 characters"
                                   autocomplete="new-password"
                                   maxlength="64"
                                   required
                                   aria-invalid="${not empty passwordErrors.newPassword ? 'true' : 'false'}"
                                   aria-describedby="${not empty passwordErrors.newPassword ? 'newPassword-error' : 'password-policy'}">
                            <c:choose>
                                <c:when test="${not empty passwordErrors.newPassword}">
                                    <p class="field-error" id="newPassword-error"><c:out value="${passwordErrors.newPassword}" /></p>
                                </c:when>
                                <c:otherwise>
                                    <p class="field-hint" id="password-policy">
                                        8 to 64 characters, including a letter and a number.
                                    </p>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <div class="field">
                            <label for="confirmPassword">Confirm new password</label>
                            <input class="input"
                                   type="password"
                                   id="confirmPassword"
                                   name="confirmPassword"
                                   placeholder="Repeat the new password"
                                   autocomplete="new-password"
                                   maxlength="64"
                                   required
                                   aria-invalid="${not empty passwordErrors.confirmPassword ? 'true' : 'false'}"
                                   aria-describedby="${not empty passwordErrors.confirmPassword ? 'confirmPassword-error' : ''}">
                            <c:if test="${not empty passwordErrors.confirmPassword}">
                                <p class="field-error" id="confirmPassword-error"><c:out value="${passwordErrors.confirmPassword}" /></p>
                            </c:if>
                        </div>
                    </div>

                    <div class="profile-form__actions">
                        <button class="btn btn-primary" type="submit">Update password</button>
                    </div>
                </form>
            </section>
        </div>

        <aside class="info-card profile-aside" aria-labelledby="profile-account-title">
            <p class="eyebrow">Account</p>
            <h2 id="profile-account-title">Account summary</h2>
            <dl class="account-list">
                <div>
                    <dt>Account type</dt>
                    <dd><c:out value="${currentUser.role}" /></dd>
                </div>
                <div>
                    <dt>Member since</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${not empty currentUser.createdAt}">
                                <c:out value="${fn:substring(currentUser.createdAt, 0, 10)}" />
                            </c:when>
                            <c:otherwise>&mdash;</c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div>
                    <dt>Email</dt>
                    <dd><c:out value="${currentUser.email}" /></dd>
                </div>
            </dl>
            <p class="field-hint">
                Your email is also your sign-in identifier. Changing it updates
                the address you use to sign in.
            </p>
        </aside>
    </div>
</main>

<%@ include file="/WEB-INF/views/client/includes/footer.jspf" %>