<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty studentTransportForm.id}"/>
<c:set var="pageTitle" value="${editing ? 'Edit transport assignment' : 'Assign student to route'}"/>
<c:set var="activeMenu" value="transport"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:url var="action" value="${editing ? '/transport/students/'.concat(studentTransportForm.id) : '/transport/students/assign'}"/>
<form:form modelAttribute="studentTransportForm" action="${action}" method="post" novalidate="novalidate">
    <div class="card mb-3">
        <div class="card-header"><i class="bi bi-bus-front me-2"></i>Transport assignment</div>
        <div class="card-body">
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <div class="col-md-6">
                    <form:label path="studentId" cssClass="form-label required">Student</form:label>
                    <c:choose>
                        <c:when test="${editing}">
                            <form:hidden path="studentId"/>
                            <div class="form-control-plaintext fw-semibold"><c:out value="${assignment.student.fullName}"/> &middot; <c:out value="${assignment.student.admissionNo}"/></div>
                        </c:when>
                        <c:otherwise>
                            <form:select path="studentId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                                <form:option value="" label="Select a student"/>
                                <c:forEach var="s" items="${students}">
                                    <form:option value="${s.id}"><c:out value="${s.fullName}"/> &middot; <c:out value="${s.admissionNo}"/> &middot; <c:out value="${s.section.displayName}"/></form:option>
                                </c:forEach>
                            </form:select>
                        </c:otherwise>
                    </c:choose>
                    <form:errors path="studentId" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <div class="col-md-6">
                    <form:label path="routeId" cssClass="form-label required">Route</form:label>
                    <form:select path="routeId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                        <form:option value="" label="Select a route"/>
                        <c:forEach var="r" items="${routes}">
                            <c:set var="count" value="${empty studentCounts[r.id] ? 0 : studentCounts[r.id]}"/>
                            <form:option value="${r.id}"><c:out value="${r.routeCode}"/> &middot; <c:out value="${r.name}"/> (${count}/${empty r.vehicle ? 'no vehicle' : r.vehicle.capacity})</form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="routeId" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <ui:field path="pickupPoint" label="Pickup point" required="true" col="col-md-6" maxlength="120"/>
                <ui:field path="startDate" label="Start date" type="date" required="true" col="col-md-3"/>
                <ui:field path="endDate" label="End date" type="date" col="col-md-3"/>
                <div class="col-md-6">
                    <div class="form-check">
                        <form:checkbox path="active" cssClass="form-check-input" id="assignmentActive"/>
                        <label class="form-check-label" for="assignmentActive">Active</label>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <div class="d-flex justify-content-end gap-2">
        <a href="<c:url value='/transport/students'/>" class="btn btn-light">Cancel</a>
        <button type="submit" class="btn btn-primary" data-loading-text="Saving..."><i class="bi bi-check2 me-1"></i>${editing ? 'Save changes' : 'Assign'}</button>
    </div>
</form:form>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
