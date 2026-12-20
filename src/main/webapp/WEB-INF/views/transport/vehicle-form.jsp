<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty vehicleForm.id}"/>
<c:set var="pageTitle" value="${editing ? 'Edit vehicle' : 'Add vehicle'}"/>
<c:set var="activeMenu" value="transport"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:url var="action" value="${editing ? '/transport/vehicles/'.concat(vehicleForm.id) : '/transport/vehicles'}"/>
<form:form modelAttribute="vehicleForm" action="${action}" method="post" novalidate="novalidate">
    <div class="card mb-3">
        <div class="card-header"><i class="bi bi-bus-front me-2"></i>Vehicle details</div>
        <div class="card-body">
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <ui:field path="registrationNumber" label="Registration number" required="true" col="col-md-4" maxlength="20" placeholder="DL1PC1234"/>
                <div class="col-md-4">
                    <form:label path="vehicleType" cssClass="form-label required">Type</form:label>
                    <form:select path="vehicleType" cssClass="form-select" cssErrorClass="form-select is-invalid" items="${vehicleTypes}"/>
                    <form:errors path="vehicleType" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <ui:field path="capacity" label="Seating capacity" type="number" required="true" col="col-md-4"/>
                <ui:field path="model" label="Make / model" col="col-md-6" maxlength="80"/>
                <div class="col-md-6 d-flex align-items-end">
                    <div class="form-check">
                        <form:checkbox path="active" cssClass="form-check-input" id="vehicleActive"/>
                        <label class="form-check-label" for="vehicleActive">Vehicle in service</label>
                    </div>
                </div>
            </div>
            <div class="ss-form-section">Driver</div>
            <div class="row g-3">
                <ui:field path="driverName" label="Driver name" required="true" col="col-md-4" maxlength="120"/>
                <ui:field path="driverPhone" label="Driver mobile" type="tel" required="true" col="col-md-4" maxlength="10"/>
                <ui:field path="driverLicenseNo" label="Driving licence no" col="col-md-4" maxlength="30"/>
            </div>
            <div class="ss-form-section">Compliance</div>
            <div class="row g-3">
                <ui:field path="insuranceExpiry" label="Insurance expiry" type="date" col="col-md-4"/>
                <ui:field path="fitnessExpiry" label="Fitness certificate expiry" type="date" col="col-md-4"/>
            </div>
        </div>
    </div>
    <div class="d-flex justify-content-end gap-2">
        <a href="<c:url value='/transport/vehicles'/>" class="btn btn-light">Cancel</a>
        <button type="submit" class="btn btn-primary" data-loading-text="Saving..."><i class="bi bi-check2 me-1"></i>${editing ? 'Save changes' : 'Add vehicle'}</button>
    </div>
</form:form>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
