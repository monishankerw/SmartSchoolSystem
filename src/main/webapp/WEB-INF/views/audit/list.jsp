<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Audit logs"/>
<c:set var="activeMenu" value="audit"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card">
    <div class="card-body">
        <div class="ss-toolbar">
            <form method="get" action="<c:url value='/audit'/>">
                <input type="search" name="q" class="form-control" value="<c:out value='${q}'/>" placeholder="User, entity or action">
                <button class="btn btn-outline-primary"><i class="bi bi-search"></i></button>
            </form>
        </div>
        <div class="table-responsive">
            <table class="table table-sm table-hover">
                <thead><tr><th>When</th><th>User</th><th>Action</th><th>Entity</th><th>Details</th><th>IP</th></tr></thead>
                <tbody>
                <c:forEach var="a" items="${logs.content}">
                    <tr>
                        <td class="text-nowrap small"><c:out value="${a.createdAt.toString().replace('T', ' ').substring(0, 19)}"/></td>
                        <td><c:out value="${a.username}"/></td>
                        <td><span class="badge text-bg-light border"><c:out value="${a.action}"/></span></td>
                        <td><c:out value="${a.entityName}"/> <span class="text-secondary">#<c:out value="${a.entityId}"/></span></td>
                        <td class="small"><c:out value="${a.details}"/></td>
                        <td class="small text-secondary"><c:out value="${a.ipAddress}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <c:if test="${logs.totalElements == 0}"><div class="ss-empty"><i class="bi bi-shield"></i>No audit entries.</div></c:if>
        </div>
        <ui:pagination page="${logs}" baseUrl="/audit" query="${pageQuery}"/>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
