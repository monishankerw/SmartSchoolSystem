<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Subjects"/>
<c:set var="activeMenu" value="subjects"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="row g-3">
    <div class="col-lg-8">
        <div class="card">
            <div class="card-body">
                <div class="ss-toolbar">
                    <form method="get" action="<c:url value='/academics/subjects'/>">
                        <select name="classId" class="form-select" data-autosubmit>
                            <option value="">All classes</option>
                            <c:forEach var="c" items="${classes}"><option value="${c.id}" ${c.id == classId ? 'selected' : ''}><c:out value="${c.name}"/></option></c:forEach>
                        </select>
                    </form>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead><tr><th>Class</th><th>Code</th><th>Subject</th><th>Max marks</th><th>Pass marks</th><th></th></tr></thead>
                        <tbody>
                        <c:forEach var="s" items="${subjects}">
                            <tr>
                                <td><c:out value="${s.schoolClass.name}"/></td>
                                <td><span class="badge text-bg-light border"><c:out value="${s.code}"/></span></td>
                                <td class="fw-semibold"><c:out value="${s.name}"/></td>
                                <td><fmt:formatNumber value="${s.maxMarks}" maxFractionDigits="0"/></td>
                                <td><fmt:formatNumber value="${s.passMarks}" maxFractionDigits="0"/></td>
                                <td class="text-end text-nowrap">
                                    <sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
                                        <a class="btn btn-sm btn-light" href="<c:url value='/academics/subjects/${s.id}/edit'/>"><i class="bi bi-pencil"></i></a>
                                        <form method="post" action="<c:url value='/academics/subjects/${s.id}/delete'/>" class="d-inline"
                                              data-confirm="Delete subject <c:out value='${s.name}'/>?">
                                            <sec:csrfInput/><button class="btn btn-sm btn-light text-danger"><i class="bi bi-trash"></i></button>
                                        </form>
                                    </sec:authorize>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                    <c:if test="${empty subjects}"><div class="ss-empty"><i class="bi bi-journal"></i>No subjects.</div></c:if>
                </div>
            </div>
        </div>
    </div>
    <sec:authorize access="hasAnyRole('ADMIN','PRINCIPAL')">
    <div class="col-lg-4">
        <div class="card">
            <div class="card-header"><i class="bi bi-plus-circle me-2"></i>Add subject</div>
            <div class="card-body">
                <form:form modelAttribute="subjectForm" action="${pageContext.request.contextPath}/academics/subjects" method="post">
                    <div class="row g-3">
                        <div class="col-12">
                            <form:label path="classId" cssClass="form-label required">Class</form:label>
                            <form:select path="classId" cssClass="form-select" required="required">
                                <form:option value="" label="Select"/>
                                <form:options items="${classes}" itemValue="id" itemLabel="name"/>
                            </form:select>
                        </div>
                        <ui:field path="name" label="Subject name" required="true" col="col-8" maxlength="80"/>
                        <ui:field path="code" label="Code" required="true" col="col-4" maxlength="20"/>
                        <ui:field path="maxMarks" label="Max marks" type="number" required="true" col="col-6"/>
                        <ui:field path="passMarks" label="Pass marks" type="number" required="true" col="col-6"/>
                    </div>
                    <button class="btn btn-primary w-100 mt-3"><i class="bi bi-check2 me-1"></i>Save subject</button>
                </form:form>
            </div>
        </div>
    </div>
    </sec:authorize>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
