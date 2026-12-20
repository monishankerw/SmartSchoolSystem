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
            <dt class="col-sm-4">Email</dt><dd class="col-sm-8"><c:out value="${empty user.email ? '-' : user.email}"/></dd>
            <dt class="col-sm-4">Phone</dt><dd class="col-sm-8"><c:out value="${empty user.phone ? '-' : user.phone}"/></dd>
            <dt class="col-sm-4">Last login</dt><dd class="col-sm-8"><c:out value="${empty user.lastLoginAt ? '-' : user.lastLoginAt.toString().replace('T', ' ').substring(0, 16)}"/></dd>
        </dl>
        <a class="btn btn-primary" href="<c:url value='/profile/password'/>"><i class="bi bi-key me-1"></i>Change password</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
