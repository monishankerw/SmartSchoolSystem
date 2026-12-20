<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Pay salary"/>
<c:set var="activeMenu" value="salary"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="row g-3">
    <div class="col-lg-4">
        <div class="card">
            <div class="card-header"><i class="bi bi-person me-2"></i>Employee</div>
            <div class="card-body">
                <h5 class="mb-0"><c:out value="${employee.fullName}"/></h5>
                <div class="text-secondary mb-3"><c:out value="${employee.employeeCode}"/> &middot; <c:out value="${employee.designation}"/></div>
                <c:choose>
                    <c:when test="${not empty structure}">
                        <dl class="row ss-definition mb-0">
                            <dt class="col-7">Basic pay</dt><dd class="col-5 text-end">&#8377;<fmt:formatNumber value="${structure.basicPay}" minFractionDigits="2"/></dd>
                            <dt class="col-7">HRA</dt><dd class="col-5 text-end">&#8377;<fmt:formatNumber value="${structure.hra}" minFractionDigits="2"/></dd>
                            <dt class="col-7">DA</dt><dd class="col-5 text-end">&#8377;<fmt:formatNumber value="${structure.da}" minFractionDigits="2"/></dd>
                            <dt class="col-7">Conveyance</dt><dd class="col-5 text-end">&#8377;<fmt:formatNumber value="${structure.conveyance}" minFractionDigits="2"/></dd>
                            <dt class="col-7">Other allowances</dt><dd class="col-5 text-end">&#8377;<fmt:formatNumber value="${structure.otherAllowances}" minFractionDigits="2"/></dd>
                            <dt class="col-7">Gross / month</dt><dd class="col-5 text-end fw-semibold">&#8377;<fmt:formatNumber value="${structure.grossSalary}" minFractionDigits="2"/></dd>
                            <dt class="col-7">Deductions / month</dt><dd class="col-5 text-end">&#8377;<fmt:formatNumber value="${structure.totalDeductions}" minFractionDigits="2"/></dd>
                            <dt class="col-7">Net / month</dt><dd class="col-5 text-end fw-semibold text-success">&#8377;<fmt:formatNumber value="${structure.netSalary}" minFractionDigits="2"/></dd>
                        </dl>
                        <p class="small text-secondary mt-3 mb-0">Gross and PF are prorated by paid days / working days; professional tax, TDS
                            and other deductions are fixed. The net amount is never negative.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-warning mb-0">No salary structure. <a class="alert-link" href="<c:url value='/salary/structure?employeeId=${employee.id}'/>">Define one</a> first.</div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header"><i class="bi bi-cash me-2"></i>Salary payment</div>
            <div class="card-body">
                <c:url var="payAction" value="/salary/pay"/>
                <form:form modelAttribute="paymentForm" action="${payAction}" method="post" novalidate="novalidate">
                    <form:hidden path="employeeId"/>
                    <form:hidden path="paymentReference"/>
                    <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
                    <div class="row g-3">
                        <div class="col-md-4">
                            <form:label path="salaryMonth" cssClass="form-label required">Salary month</form:label>
                            <form:input path="salaryMonth" type="month" max="${currentMonth}" cssClass="form-control" cssErrorClass="form-control is-invalid"/>
                            <form:errors path="salaryMonth" cssClass="invalid-feedback d-block" element="div"/>
                        </div>
                        <ui:field path="workingDays" label="Working days" type="number" col="col-md-4" help="Default: days in the month"/>
                        <ui:field path="paidDays" label="Paid days" type="number" col="col-md-4" help="Default: from staff attendance"/>
                        <ui:field path="paymentDate" label="Payment date" type="date" required="true" col="col-md-4"/>
                        <div class="col-md-4">
                            <form:label path="paymentMode" cssClass="form-label required">Payment mode</form:label>
                            <form:select path="paymentMode" id="paymentMode" cssClass="form-select" cssErrorClass="form-select is-invalid">
                                <c:forEach var="m" items="${paymentModes}">
                                    <form:option value="${m}"><c:out value="${fn:replace(m, '_', ' ')}"/></form:option>
                                </c:forEach>
                            </form:select>
                        </div>
                        <div class="col-md-4" data-show-when="paymentMode=UPI|CARD|NET_BANKING|CHEQUE|BANK_TRANSFER">
                            <form:label path="transactionRef" cssClass="form-label required">Transaction / cheque ref</form:label>
                            <form:input path="transactionRef" cssClass="form-control" cssErrorClass="form-control is-invalid" maxlength="40"/>
                            <form:errors path="transactionRef" cssClass="invalid-feedback d-block" element="div"/>
                        </div>
                        <ui:field path="remarks" label="Remarks" type="textarea" col="col-12" maxlength="200"/>
                    </div>
                    <div class="d-flex justify-content-end gap-2 mt-3">
                        <c:url var="backUrl" value="/salary"><c:param name="month" value="${paymentForm.salaryMonth}"/></c:url>
                        <a class="btn btn-light" href="<c:out value='${backUrl}'/>">Cancel</a>
                        <c:if test="${not empty structure}">
                            <button type="submit" class="btn btn-success" data-loading-text="Processing..."><i class="bi bi-check2 me-1"></i>Pay salary</button>
                        </c:if>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
