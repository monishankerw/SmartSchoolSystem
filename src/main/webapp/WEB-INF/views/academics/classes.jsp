<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Classes & sections"/>
<c:set var="activeMenu" value="classes"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="row g-3">
    <div class="col-lg-5">
        <div class="card mb-3">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-building me-2"></i>Classes</span>
                <sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
                    <button class="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#classModal"><i class="bi bi-plus-lg"></i> Add class</button>
                </sec:authorize>
            </div>
            <div class="table-responsive">
                <table class="table table-hover mb-0">
                    <thead><tr><th>Level</th><th>Class</th><th>Description</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${classes}">
                        <tr>
                            <td><c:out value="${c.numericLevel}"/></td>
                            <td class="fw-semibold"><c:out value="${c.name}"/></td>
                            <td class="text-secondary"><c:out value="${c.description}"/></td>
                            <td class="text-end text-nowrap">
                                <sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
                                    <a class="btn btn-sm btn-light" href="<c:url value='/academics/classes/${c.id}/edit'/>"><i class="bi bi-pencil"></i></a>
                                    <form method="post" action="<c:url value='/academics/classes/${c.id}/delete'/>" class="d-inline"
                                          data-confirm="Delete <c:out value='${c.name}'/>?">
                                        <sec:csrfInput/><button class="btn btn-sm btn-light text-danger"><i class="bi bi-trash"></i></button>
                                    </form>
                                </sec:authorize>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-lg-7">
        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <span><i class="bi bi-diagram-3 me-2"></i>Sections</span>
                <sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
                    <button class="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#sectionModal"><i class="bi bi-plus-lg"></i> Add section</button>
                </sec:authorize>
            </div>
            <div class="table-responsive">
                <table class="table table-hover mb-0">
                    <thead><tr><th>Section</th><th>Class teacher</th><th>Room</th><th>Capacity</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="s" items="${sections}">
                        <tr>
                            <td class="fw-semibold"><a class="text-decoration-none" href="<c:url value='/students?sectionId=${s.id}&classId=${s.schoolClass.id}'/>"><c:out value="${s.displayName}"/></a></td>
                            <td><c:out value="${empty s.classTeacher ? '-' : s.classTeacher.fullName}"/></td>
                            <td><c:out value="${s.roomNo}"/></td>
                            <td><c:out value="${s.capacity}"/></td>
                            <td class="text-end text-nowrap">
                                <sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
                                    <a class="btn btn-sm btn-light" href="<c:url value='/academics/sections/${s.id}/edit'/>"><i class="bi bi-pencil"></i></a>
                                    <form method="post" action="<c:url value='/academics/sections/${s.id}/delete'/>" class="d-inline"
                                          data-confirm="Delete section <c:out value='${s.displayName}'/>? Students must be moved first.">
                                        <sec:csrfInput/><button class="btn btn-sm btn-light text-danger"><i class="bi bi-trash"></i></button>
                                    </form>
                                </sec:authorize>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty sections}"><tr><td colspan="5" class="ss-empty">No sections yet.</td></tr></c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
<div class="modal fade" id="classModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog"><div class="modal-content">
        <form:form modelAttribute="classForm" action="${pageContext.request.contextPath}/academics/classes" method="post">
            <div class="modal-header"><h5 class="modal-title">Add class</h5><button type="button" class="btn-close" data-bs-dismiss="modal"></button></div>
            <div class="modal-body"><div class="row g-3">
                <ui:field path="name" label="Class name" required="true" col="col-8" placeholder="Class 9" maxlength="40"/>
                <ui:field path="numericLevel" label="Level (0-12)" type="number" required="true" col="col-4"/>
                <ui:field path="description" label="Description" col="col-12" maxlength="255"/>
            </div></div>
            <div class="modal-footer"><button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button><button class="btn btn-primary">Save</button></div>
        </form:form>
    </div></div>
</div>
<div class="modal fade" id="sectionModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog"><div class="modal-content">
        <form:form modelAttribute="sectionForm" action="${pageContext.request.contextPath}/academics/sections" method="post">
            <div class="modal-header"><h5 class="modal-title">Add section</h5><button type="button" class="btn-close" data-bs-dismiss="modal"></button></div>
            <div class="modal-body"><div class="row g-3">
                <div class="col-6">
                    <form:label path="classId" cssClass="form-label required">Class</form:label>
                    <form:select path="classId" cssClass="form-select" required="required">
                        <form:option value="" label="Select"/>
                        <form:options items="${classes}" itemValue="id" itemLabel="name"/>
                    </form:select>
                </div>
                <ui:field path="name" label="Section" required="true" col="col-3" placeholder="A" maxlength="10"/>
                <ui:field path="capacity" label="Capacity" type="number" required="true" col="col-3"/>
                <div class="col-8">
                    <form:label path="classTeacherId" cssClass="form-label">Class teacher</form:label>
                    <form:select path="classTeacherId" cssClass="form-select">
                        <form:option value="" label="None"/>
                        <c:forEach var="t" items="${teachers}"><form:option value="${t.id}"><c:out value="${t.fullName}"/></form:option></c:forEach>
                    </form:select>
                </div>
                <ui:field path="roomNo" label="Room" col="col-4" maxlength="20"/>
            </div></div>
            <div class="modal-footer"><button type="button" class="btn btn-light" data-bs-dismiss="modal">Cancel</button><button class="btn btn-primary">Save</button></div>
        </form:form>
    </div></div>
</div>
</sec:authorize>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
