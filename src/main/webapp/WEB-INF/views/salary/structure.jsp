<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty structureForm.id}"/>
<c:set var="pageTitle" value="Salary structures"/>
<c:set var="activeMenu" value="salary"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="row g-3">
    <div class="col-xl-8">
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-list-columns me-2"></i>Salary structures</span>
                <a class="btn btn-sm btn-light" href="<c:url value='/salary'/>"><i class="bi bi-arrow-left me-1"></i>Payroll</a>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead>
                    <tr><th>Employee</th><th class="text-end">Basic</th><th class="text-end">Gross</th><th class="text-end">Deductions</th><th class="text-end">Net</th><th>From</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="s" items="${structures}">
                        <tr>
                            <td><div class="fw-semibold"><c:out value="${s.employee.fullName}"/></div>
                                <div class="small text-secondary"><c:out value="${s.employee.employeeCode}"/> &middot; <c:out value="${s.employee.designation}"/></div></td>
                            <td class="text-end">&#8377;<fmt:formatNumber value="${s.basicPay}" minFractionDigits="2"/></td>
                            <td class="text-end">&#8377;<fmt:formatNumber value="${s.grossSalary}" minFractionDigits="2"/></td>
                            <td class="text-end">&#8377;<fmt:formatNumber value="${s.totalDeductions}" minFractionDigits="2"/></td>
                            <td class="text-end fw-semibold">&#8377;<fmt:formatNumber value="${s.netSalary}" minFractionDigits="2"/></td>
                            <td><c:out value="${s.effectiveFrom}"/></td>
                            <td class="text-end"><a class="btn btn-sm btn-light" href="<c:url value='/salary/structure?employeeId=${s.employee.id}'/>" title="Edit"><i class="bi bi-pencil"></i></a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty structures}"><tr><td colspan="7" class="ss-empty">No salary structures yet.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-xl-4">
        <div class="card">
            <div class="card-header"><i class="bi bi-pencil-square me-2"></i>${editing ? 'Edit structure' : 'New structure'}</div>
            <div class="card-body">
                <c:url var="structureAction" value="/salary/structure"/>
                <form:form modelAttribute="structureForm" action="${structureAction}" method="post" novalidate="novalidate">
                    <form:hidden path="id"/>
                    <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
                    <div class="row g-3">
                        <c:choose>
                            <c:when test="${editing}">
                                <form:hidden path="employeeId"/>
                                <c:forEach var="s" items="${structures}">
                                    <c:if test="${s.employee.id == structureForm.employeeId}">
                                        <div class="col-12"><div class="form-label">Employee</div><div class="fw-semibold"><c:out value="${s.employee.fullName}"/> (<c:out value="${s.employee.employeeCode}"/>)</div></div>
                                    </c:if>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <div class="col-12">
                                    <form:label path="employeeId" cssClass="form-label required">Employee</form:label>
                                    <form:select path="employeeId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                                        <form:option value="" label="Select"/>
                                        <c:forEach var="e" items="${missingStructures}">
                                            <form:option value="${e.id}"><c:out value="${e.fullName} (${e.employeeCode})"/></form:option>
                                        </c:forEach>
                                    </form:select>
                                    <form:errors path="employeeId" cssClass="invalid-feedback d-block" element="div"/>
                                    <c:if test="${empty missingStructures}"><div class="form-text">Every active employee already has a structure.</div></c:if>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="ss-form-section">Earnings (monthly)</div>
                    <div class="row g-3">
                        <ui:field path="basicPay" label="Basic pay" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="hra" label="HRA" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="da" label="DA" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="conveyance" label="Conveyance" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="otherAllowances" label="Other allowances" type="number" step="0.01" required="true" col="col-12"/>
                    </div>
                    <div class="ss-form-section">Deductions (monthly)</div>
                    <div class="row g-3">
                        <ui:field path="pfDeduction" label="Provident fund" type="number" step="0.01" required="true" col="col-6" help="Prorated by paid days"/>
                        <ui:field path="professionalTax" label="Professional tax" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="tds" label="TDS" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="otherDeductions" label="Other deductions" type="number" step="0.01" required="true" col="col-6"/>
                        <ui:field path="effectiveFrom" label="Effective from" type="date" required="true" col="col-12"/>
                    </div>
                    <div class="d-flex justify-content-end gap-2 mt-3">
                        <c:if test="${editing}"><a class="btn btn-light" href="<c:url value='/salary/structure'/>">New</a></c:if>
                        <button type="submit" class="btn btn-primary" data-loading-text="Saving..."><i class="bi bi-check2 me-1"></i>Save</button>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
