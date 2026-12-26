<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Users & roles"/>
<c:set var="activeMenu" value="users"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="card">
    <div class="card-body">
        <div class="ss-toolbar">
            <form method="get" action="<c:url value='/users'/>">
                <input type="search" name="q" class="form-control" value="<c:out value='${q}'/>" placeholder="Username, name or email">
                <button class="btn btn-outline-primary"><i class="bi bi-search"></i></button>
            </form>
            <div class="d-flex flex-wrap gap-2">
                <a class="btn btn-outline-primary" href="<c:url value='/users/requests'/>"><i class="bi bi-inbox me-1"></i>Requests<c:if test="${pendingRequests > 0}"> <span class="badge text-bg-danger">${pendingRequests}</span></c:if></a>
                <a class="btn btn-primary" href="<c:url value='/users/register'/>"><i class="bi bi-person-plus me-1"></i>Register</a>
                <a class="btn btn-outline-primary" href="<c:url value='/users/people'/>"><i class="bi bi-person-lock me-1"></i>Create login</a>
                <a class="btn btn-outline-primary" href="<c:url value='/users/new'/>"><i class="bi bi-person-plus me-1"></i>New office user</a>
            </div>
        </div>
        <div class="table-responsive">
            <table class="table table-hover">
                <thead><tr>
                    <th><ui:sortLink field="username" label="Username" baseUrl="/users" sort="${sort}" query="${filterQuery}"/></th>
                    <th><ui:sortLink field="fullName" label="Name" baseUrl="/users" sort="${sort}" query="${filterQuery}"/></th>
                    <th>Roles</th>
                    <th><ui:sortLink field="lastLoginAt" label="Last login" baseUrl="/users" sort="${sort}" query="${filterQuery}"/></th>
                    <th><ui:sortLink field="enabled" label="Active" baseUrl="/users" sort="${sort}" query="${filterQuery}"/></th>
                    <th class="text-end">Actions</th>
                </tr></thead>
                <tbody>
                <c:forEach var="u" items="${users.content}">
                    <tr>
                        <td class="fw-semibold"><c:out value="${u.username}"/></td>
                        <td><c:out value="${u.fullName}"/><div class="small text-secondary"><c:out value="${u.email}"/></div></td>
                        <td><c:forEach var="r" items="${u.roles}"><span class="badge text-bg-light border me-1"><c:out value="${fn:replace(r.name, 'ROLE_', '')}"/></span></c:forEach></td>
                        <td class="small"><c:out value="${empty u.lastLoginAt ? 'Never' : u.lastLoginAt.toString().replace('T', ' ').substring(0, 16)}"/></td>
                        <td><ui:statusBadge value="${u.enabled}"/></td>
                        <td class="text-end text-nowrap">
                            <a class="btn btn-sm btn-light" href="<c:url value='/users/${u.id}/edit'/>"><i class="bi bi-pencil"></i></a>
                            <c:if test="${u.id != currentUser.id}">
                                <form method="post" action="<c:url value='/users/${u.id}/toggle'/>" class="d-inline"
                                      data-confirm="${u.enabled ? 'Disable' : 'Enable'} account <c:out value='${u.username}'/>?">
                                    <sec:csrfInput/>
                                    <button class="btn btn-sm btn-light ${u.enabled ? 'text-danger' : 'text-success'}" title="${u.enabled ? 'Disable' : 'Enable'}">
                                        <i class="bi ${u.enabled ? 'bi-person-x' : 'bi-person-check'}"></i></button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <ui:pagination page="${users}" baseUrl="/users" query="${pageQuery}"/>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
