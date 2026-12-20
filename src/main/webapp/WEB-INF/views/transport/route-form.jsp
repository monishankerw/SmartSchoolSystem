<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty routeForm.id}"/>
<c:set var="pageTitle" value="${editing ? 'Edit route' : 'New route'}"/>
<c:set var="activeMenu" value="transport"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:url var="action" value="${editing ? '/transport/routes/'.concat(routeForm.id) : '/transport/routes'}"/>
<form:form modelAttribute="routeForm" action="${action}" method="post" novalidate="novalidate">
    <div class="card mb-3">
        <div class="card-header"><i class="bi bi-signpost-split me-2"></i>Route details</div>
        <div class="card-body">
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <ui:field path="routeCode" label="Route code" required="true" col="col-md-3" maxlength="20" placeholder="R-03"/>
                <ui:field path="name" label="Route name" required="true" col="col-md-9" maxlength="120"/>
                <ui:field path="startPoint" label="Start point" required="true" col="col-md-6" maxlength="120"/>
                <ui:field path="endPoint" label="End point" required="true" col="col-md-6" maxlength="120"/>
                <ui:field path="stops" label="Stops" type="textarea" col="col-md-12" maxlength="1000" help="Comma separated, in pickup order"/>
                <ui:field path="distanceKm" label="Distance (km)" type="number" step="0.1" col="col-md-3"/>
                <ui:field path="monthlyFee" label="Monthly fee (Rs.)" type="number" step="0.01" required="true" col="col-md-3"/>
                <div class="col-md-6">
                    <form:label path="vehicleId" cssClass="form-label">Vehicle</form:label>
                    <form:select path="vehicleId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                        <form:option value="" label="Not assigned"/>
                        <c:forEach var="v" items="${vehicles}">
                            <form:option value="${v.id}"><c:out value="${v.registrationNumber}"/> &middot; <c:out value="${v.vehicleType}"/> &middot; ${v.capacity} seats<c:if test="${not v.active}"> (inactive)</c:if></form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="vehicleId" cssClass="invalid-feedback d-block" element="div"/>
                </div>
            </div>
        </div>
    </div>
    <div class="d-flex justify-content-end gap-2">
        <a href="<c:url value='/transport/routes'/>" class="btn btn-light">Cancel</a>
        <button type="submit" class="btn btn-primary" data-loading-text="Saving..."><i class="bi bi-check2 me-1"></i>${editing ? 'Save changes' : 'Create route'}</button>
    </div>
</form:form>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
