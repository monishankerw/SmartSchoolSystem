<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Issue a book"/>
<c:set var="activeMenu" value="library"/>
<c:set var="libraryTab" value="issue"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/library/nav.jspf" %>

<c:url var="action" value="/library/issue"/>
<form:form modelAttribute="bookIssueForm" action="${action}" method="post" novalidate="novalidate">
    <div class="card mb-3">
        <div class="card-header"><i class="bi bi-box-arrow-up-right me-2"></i>Issue details</div>
        <div class="card-body">
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <div class="col-md-8">
                    <form:label path="bookId" cssClass="form-label required">Book</form:label>
                    <form:select path="bookId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                        <form:option value="" label="Select a book"/>
                        <c:forEach var="b" items="${books}">
                            <form:option value="${b.id}"><c:out value="${b.title}"/> &mdash; <c:out value="${b.author}"/> (${b.availableCopies} available)</form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="bookId" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <div class="col-md-4">
                    <form:label path="borrowerType" cssClass="form-label required">Borrower type</form:label>
                    <form:select path="borrowerType" cssClass="form-select" cssErrorClass="form-select is-invalid">
                        <form:option value="STUDENT" label="Student"/>
                        <form:option value="EMPLOYEE" label="Staff member"/>
                    </form:select>
                    <form:errors path="borrowerType" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <div class="col-md-8" data-show-when="borrowerType=STUDENT">
                    <form:label path="studentId" cssClass="form-label required">Student</form:label>
                    <form:select path="studentId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                        <form:option value="" label="Select a student"/>
                        <c:forEach var="s" items="${students}">
                            <form:option value="${s.id}"><c:out value="${s.fullName}"/> &middot; <c:out value="${s.admissionNo}"/> &middot; <c:out value="${s.section.displayName}"/></form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="studentId" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <div class="col-md-8" data-show-when="borrowerType=EMPLOYEE">
                    <form:label path="employeeId" cssClass="form-label required">Staff member</form:label>
                    <form:select path="employeeId" cssClass="form-select" cssErrorClass="form-select is-invalid">
                        <form:option value="" label="Select a staff member"/>
                        <c:forEach var="e" items="${employees}">
                            <form:option value="${e.id}"><c:out value="${e.fullName}"/> &middot; <c:out value="${e.employeeCode}"/> &middot; <c:out value="${e.designation}"/></form:option>
                        </c:forEach>
                    </form:select>
                    <form:errors path="employeeId" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <div class="w-100"></div>
                <ui:field path="issueDate" label="Issue date" type="date" required="true" col="col-md-4"/>
                <ui:field path="dueDate" label="Due date" type="date" col="col-md-4" help="Leave blank for ${loanDays} days from the issue date"/>
            </div>
        </div>
    </div>
    <div class="d-flex justify-content-end gap-2">
        <a href="<c:url value='/library/issues'/>" class="btn btn-light">Cancel</a>
        <button type="submit" class="btn btn-primary" data-loading-text="Issuing..."><i class="bi bi-check2 me-1"></i>Issue book</button>
    </div>
</form:form>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
