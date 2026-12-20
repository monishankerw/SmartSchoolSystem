<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Edit class"/>
<c:set var="activeMenu" value="classes"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card" style="max-width:640px">
    <div class="card-body">
        <form:form modelAttribute="classForm" action="${pageContext.request.contextPath}/academics/classes" method="post">
            <form:hidden path="id"/>
            <div class="row g-3">
                <ui:field path="name" label="Class name" required="true" col="col-md-8" maxlength="40"/>
                <ui:field path="numericLevel" label="Level (0-12)" type="number" required="true" col="col-md-4"/>
                <ui:field path="description" label="Description" col="col-12" maxlength="255"/>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-3">
                <a class="btn btn-light" href="<c:url value='/academics/classes'/>">Cancel</a>
                <button class="btn btn-primary"><i class="bi bi-check2 me-1"></i>Save</button>
            </div>
        </form:form>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
