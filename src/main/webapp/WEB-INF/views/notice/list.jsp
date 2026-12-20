<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Notice board"/>
<c:set var="activeMenu" value="notices"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card">
    <div class="card-body">
        <div class="ss-toolbar">
            <form method="get" action="<c:url value='/notices'/>" role="search">
                <input type="search" name="q" value="<c:out value='${q}'/>" class="form-control" placeholder="Search titles" style="min-width:220px">
                <button class="btn btn-outline-primary" type="submit"><i class="bi bi-search"></i></button>
            </form>
            <c:if test="${canManage}">
                <a class="btn btn-primary" href="<c:url value='/notices/new'/>"><i class="bi bi-megaphone me-1"></i>New notice</a>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${canManage}">
                <div class="table-responsive">
                    <table class="table table-hover align-middle">
                        <thead>
                        <tr>
                            <th><ui:sortLink field="title" label="Title" baseUrl="/notices" sort="${sort}" query="${filterQuery}"/></th>
                            <th><ui:sortLink field="audience" label="Audience" baseUrl="/notices" sort="${sort}" query="${filterQuery}"/></th>
                            <th><ui:sortLink field="publishDate" label="Published" baseUrl="/notices" sort="${sort}" query="${filterQuery}"/></th>
                            <th><ui:sortLink field="expiryDate" label="Expires" baseUrl="/notices" sort="${sort}" query="${filterQuery}"/></th>
                            <th>Posted by</th>
                            <th class="text-end">Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="n" items="${notices.content}">
                            <tr>
                                <td>
                                    <c:if test="${n.pinned}"><i class="bi bi-pin-angle-fill text-danger me-1" title="Pinned"></i></c:if>
                                    <a href="<c:url value='/notices/${n.id}'/>" class="fw-semibold text-decoration-none"><c:out value="${n.title}"/></a>
                                </td>
                                <td><ui:statusBadge value="${n.audience}"/></td>
                                <td class="text-nowrap"><c:out value="${n.publishDate}"/></td>
                                <td class="text-nowrap"><c:out value="${empty n.expiryDate ? '-' : n.expiryDate}"/></td>
                                <td><c:out value="${empty n.postedBy ? '-' : n.postedBy.fullName}"/></td>
                                <td class="text-end text-nowrap">
                                    <a class="btn btn-sm btn-light" href="<c:url value='/notices/${n.id}'/>" title="View"><i class="bi bi-eye"></i></a>
                                    <a class="btn btn-sm btn-light" href="<c:url value='/notices/${n.id}/edit'/>" title="Edit"><i class="bi bi-pencil"></i></a>
                                    <form method="post" action="<c:url value='/notices/${n.id}/delete'/>" class="d-inline"
                                          data-confirm="Delete the notice &quot;<c:out value='${n.title}'/>&quot;?">
                                        <sec:csrfInput/>
                                        <button type="submit" class="btn btn-sm btn-light text-danger" title="Delete"><i class="bi bi-trash"></i></button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="list-group list-group-flush">
                    <c:forEach var="n" items="${notices.content}">
                        <a href="<c:url value='/notices/${n.id}'/>" class="list-group-item list-group-item-action py-3">
                            <div class="d-flex justify-content-between align-items-start gap-2">
                                <div>
                                    <div class="fw-semibold">
                                        <c:if test="${n.pinned}"><i class="bi bi-pin-angle-fill text-danger me-1"></i></c:if>
                                        <c:out value="${n.title}"/>
                                    </div>
                                    <div class="small text-secondary"><c:out value="${fn:length(n.content) > 160 ? fn:substring(n.content, 0, 160).concat('...') : n.content}"/></div>
                                </div>
                                <span class="small text-secondary text-nowrap"><c:out value="${n.publishDate}"/></span>
                            </div>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
        <c:if test="${notices.totalElements == 0}">
            <div class="ss-empty"><i class="bi bi-megaphone"></i>No notices to show.</div>
        </c:if>
        <ui:pagination page="${notices}" baseUrl="/notices" query="${pageQuery}"/>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
