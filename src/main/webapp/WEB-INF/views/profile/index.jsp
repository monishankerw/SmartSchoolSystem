<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="My profile"/>
<c:set var="activeMenu" value="profile"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card mx-auto" style="max-width:640px">
    <div class="card-body text-center p-4">
        <span class="ss-avatar ss-avatar-lg mb-3"><c:out value="${currentUser.initials}"/></span>
        <h4 class="mb-0"><c:out value="${user.fullName}"/></h4>
        <div class="text-secondary mb-3">@<c:out value="${user.username}"/> &middot; <c:out value="${currentUser.roleNames}"/></div>
        <dl class="row text-start ss-definition">
            <dt class="col-sm-4">Email</dt>
            <dd class="col-sm-8"><c:out value="${empty user.email ? '-' : user.email}"/>
                <c:if test="${not empty user.email}">
                    <c:choose>
                        <c:when test="${user.emailVerified}"><span class="badge text-bg-success ms-1"><i class="bi bi-patch-check"></i> Verified</span></c:when>
                        <c:otherwise><span class="badge text-bg-warning ms-1">Not verified</span></c:otherwise>
                    </c:choose>
                </c:if></dd>
            <dt class="col-sm-4">Phone</dt><dd class="col-sm-8"><c:out value="${empty user.phone ? '-' : user.phone}"/></dd>
            <dt class="col-sm-4">Last login</dt><dd class="col-sm-8"><c:out value="${empty user.lastLoginAt ? '-' : user.lastLoginAt.toString().replace('T', ' ').substring(0, 16)}"/></dd>
        </dl>
        <c:if test="${not empty user.email and not user.emailVerified}">
            <div class="border rounded p-3 mb-3 text-start">
                <div class="fw-semibold mb-2"><i class="bi bi-shield-lock me-1"></i>Verify your email address</div>
                <form method="post" action="<c:url value='/profile/email/send-code'/>" class="mb-2">
                    <sec:csrfInput/><button class="btn btn-sm btn-outline-primary" type="submit">${codeSent ? 'Send a new code' : 'Send verification code'}</button>
                </form>
                <c:if test="${codeSent}">
                    <form method="post" action="<c:url value='/profile/email/verify'/>" class="d-flex gap-2">
                        <sec:csrfInput/>
                        <input type="text" name="code" class="form-control" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required placeholder="6-digit code" aria-label="Verification code" autocomplete="one-time-code">
                        <button class="btn btn-primary" type="submit">Verify</button>
                    </form>
                </c:if>
            </div>
        </c:if>
        <a class="btn btn-primary" href="<c:url value='/profile/password'/>"><i class="bi bi-key me-1"></i>Change password</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
