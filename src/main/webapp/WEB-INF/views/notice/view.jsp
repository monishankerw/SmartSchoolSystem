<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Notice"/>
<c:set var="activeMenu" value="notices"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card">
    <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
        <div>
            <c:if test="${notice.pinned}"><i class="bi bi-pin-angle-fill text-danger me-1" title="Pinned"></i></c:if>
            <span class="fw-semibold"><c:out value="${notice.title}"/></span>
        </div>
        <div class="d-flex gap-2 align-items-center">
            <ui:statusBadge value="${notice.audience}"/>
            <c:if test="${canManage and not active}"><span class="badge text-bg-secondary">Not currently visible</span></c:if>
        </div>
    </div>
    <div class="card-body">
        <div class="small text-secondary mb-3">
            Published <c:out value="${notice.publishDate}"/>
            <c:if test="${not empty notice.expiryDate}"> &middot; valid until <c:out value="${notice.expiryDate}"/></c:if>
            <c:if test="${not empty notice.postedBy}"> &middot; by <c:out value="${notice.postedBy.fullName}"/></c:if>
        </div>
        <div style="white-space: pre-line"><c:out value="${notice.content}"/></div>
    </div>
    <div class="card-footer bg-transparent d-flex gap-2 justify-content-end ss-no-print">
        <a class="btn btn-light" href="<c:url value='/notices'/>"><i class="bi bi-arrow-left me-1"></i>All notices</a>
        <button type="button" class="btn btn-light" data-print><i class="bi bi-printer"></i></button>
        <c:if test="${canManage}">
            <a class="btn btn-primary" href="<c:url value='/notices/${notice.id}/edit'/>"><i class="bi bi-pencil me-1"></i>Edit</a>
            <form method="post" action="<c:url value='/notices/${notice.id}/delete'/>" class="d-inline" data-confirm="Delete this notice?">
                <sec:csrfInput/>
                <button type="submit" class="btn btn-outline-danger"><i class="bi bi-trash me-1"></i>Delete</button>
            </form>
        </c:if>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
