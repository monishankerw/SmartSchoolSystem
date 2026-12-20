<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty noticeForm.id}"/>
<c:set var="pageTitle" value="${editing ? 'Edit notice' : 'New notice'}"/>
<c:set var="activeMenu" value="notices"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:url var="action" value="${editing ? '/notices/'.concat(noticeForm.id) : '/notices'}"/>
<form:form modelAttribute="noticeForm" action="${action}" method="post" novalidate="novalidate">
    <div class="card mb-3">
        <div class="card-header"><i class="bi bi-megaphone me-2"></i>Notice</div>
        <div class="card-body">
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <ui:field path="title" label="Title" required="true" col="col-md-8" maxlength="200"/>
                <div class="col-md-4">
                    <form:label path="audience" cssClass="form-label required">Audience</form:label>
                    <form:select path="audience" cssClass="form-select" cssErrorClass="form-select is-invalid" items="${audiences}"/>
                    <form:errors path="audience" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <div class="col-12">
                    <form:label path="content" cssClass="form-label required">Content</form:label>
                    <form:textarea path="content" cssClass="form-control" cssErrorClass="form-control is-invalid" rows="8" maxlength="4000"/>
                    <form:errors path="content" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <ui:field path="publishDate" label="Publish date" type="date" required="true" col="col-md-3"/>
                <ui:field path="expiryDate" label="Expiry date" type="date" col="col-md-3" help="Leave blank to keep it visible"/>
                <div class="col-md-6 d-flex flex-column justify-content-end gap-1">
                    <div class="form-check">
                        <form:checkbox path="pinned" cssClass="form-check-input" id="noticePinned"/>
                        <label class="form-check-label" for="noticePinned">Pin to the top</label>
                    </div>
                    <c:if test="${not editing}">
                        <div class="form-check">
                            <form:checkbox path="notifyUsers" cssClass="form-check-input" id="noticeNotify"/>
                            <label class="form-check-label" for="noticeNotify">Send an in-app notification to the audience</label>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </div>
    <div class="d-flex justify-content-end gap-2">
        <a href="<c:url value='${editing ? "/notices/".concat(noticeForm.id) : "/notices"}'/>" class="btn btn-light">Cancel</a>
        <button type="submit" class="btn btn-primary" data-loading-text="Saving..."><i class="bi bi-check2 me-1"></i>${editing ? 'Save changes' : 'Publish'}</button>
    </div>
</form:form>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
