<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Notifications"/>
<c:set var="activeMenu" value="notifications"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card">
    <div class="card-body">
        <div class="ss-toolbar">
            <div class="text-secondary small"><strong>${unreadNotifications}</strong> unread</div>
            <c:if test="${unreadNotifications > 0}">
                <form method="post" action="<c:url value='/notifications/read-all'/>">
                    <sec:csrfInput/>
                    <button type="submit" class="btn btn-outline-primary"><i class="bi bi-check2-all me-1"></i>Mark all as read</button>
                </form>
            </c:if>
        </div>
        <div class="list-group list-group-flush">
            <c:forEach var="n" items="${notifications.content}">
                <div class="list-group-item py-3 ${n.seen ? '' : 'bg-soft-primary'}">
                    <div class="d-flex justify-content-between align-items-start gap-3">
                        <div>
                            <div class="${n.seen ? '' : 'fw-semibold'}">
                                <c:if test="${not n.seen}"><i class="bi bi-circle-fill text-primary me-1" style="font-size:.5rem"></i></c:if>
                                <c:out value="${n.title}"/>
                            </div>
                            <div class="small text-secondary"><c:out value="${n.message}"/></div>
                            <div class="small text-secondary mt-1"><c:out value="${fn:replace(n.createdAt, 'T', ' ')}"/></div>
                        </div>
                        <c:if test="${not n.seen or not empty n.link}">
                            <form method="post" action="<c:url value='/notifications/${n.id}/read'/>" class="text-nowrap">
                                <sec:csrfInput/>
                                <button type="submit" class="btn btn-sm btn-light">
                                    <c:choose>
                                        <c:when test="${not empty n.link}"><i class="bi bi-box-arrow-up-right me-1"></i>Open</c:when>
                                        <c:otherwise><i class="bi bi-check2 me-1"></i>Mark read</c:otherwise>
                                    </c:choose>
                                </button>
                            </form>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
        <c:if test="${notifications.totalElements == 0}">
            <div class="ss-empty"><i class="bi bi-bell-slash"></i>You have no notifications.</div>
        </c:if>
        <ui:pagination page="${notifications}" baseUrl="/notifications"/>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
