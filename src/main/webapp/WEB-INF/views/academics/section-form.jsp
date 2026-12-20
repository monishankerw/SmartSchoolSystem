<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Edit section"/>
<c:set var="activeMenu" value="classes"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card" style="max-width:720px">
    <div class="card-body">
        <form:form modelAttribute="sectionForm" action="${pageContext.request.contextPath}/academics/sections" method="post">
            <form:hidden path="id"/>
            <div class="row g-3">
                <div class="col-md-6">
                    <form:label path="classId" cssClass="form-label required">Class</form:label>
                    <form:select path="classId" cssClass="form-select" items="${classes}" itemValue="id" itemLabel="name"/>
                </div>
                <ui:field path="name" label="Section" required="true" col="col-md-3" maxlength="10"/>
                <ui:field path="capacity" label="Capacity" type="number" required="true" col="col-md-3"/>
                <div class="col-md-8">
                    <form:label path="classTeacherId" cssClass="form-label">Class teacher</form:label>
                    <form:select path="classTeacherId" cssClass="form-select">
                        <form:option value="" label="None"/>
                        <c:forEach var="t" items="${teachers}"><form:option value="${t.id}"><c:out value="${t.fullName}"/></form:option></c:forEach>
                    </form:select>
                </div>
                <ui:field path="roomNo" label="Room" col="col-md-4" maxlength="20"/>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-3">
                <a class="btn btn-light" href="<c:url value='/academics/classes'/>">Cancel</a>
                <button class="btn btn-primary"><i class="bi bi-check2 me-1"></i>Save</button>
            </div>
        </form:form>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
