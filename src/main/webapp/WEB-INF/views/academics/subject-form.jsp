<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="${empty subjectForm.id ? 'Add subject' : 'Edit subject'}"/>
<c:set var="activeMenu" value="subjects"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card" style="max-width:640px">
    <div class="card-body">
        <form:form modelAttribute="subjectForm" action="${pageContext.request.contextPath}/academics/subjects" method="post">
            <form:hidden path="id"/>
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <div class="col-md-6">
                    <form:label path="classId" cssClass="form-label required">Class</form:label>
                    <form:select path="classId" cssClass="form-select">
                        <form:option value="" label="Select"/>
                        <form:options items="${classes}" itemValue="id" itemLabel="name"/>
                    </form:select>
                </div>
                <ui:field path="code" label="Code" required="true" col="col-md-6" maxlength="20"/>
                <ui:field path="name" label="Subject name" required="true" col="col-12" maxlength="80"/>
                <ui:field path="maxMarks" label="Max marks" type="number" required="true" col="col-md-6"/>
                <ui:field path="passMarks" label="Pass marks" type="number" required="true" col="col-md-6"/>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-3">
                <a class="btn btn-light" href="<c:url value='/academics/subjects'/>">Cancel</a>
                <button class="btn btn-primary"><i class="bi bi-check2 me-1"></i>Save</button>
            </div>
        </form:form>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
