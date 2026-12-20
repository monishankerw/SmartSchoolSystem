<%@ tag description="Pagination bar for a Spring Data Page" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="page" required="true" type="org.springframework.data.domain.Page" %>
<%@ attribute name="baseUrl" required="true" %>
<%@ attribute name="query" required="false" description="URL-encoded filter query string (without page)" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="sep" value="${empty query ? '' : '&'}"/>
<c:if test="${page.totalElements > 0}">
<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3">
    <div class="text-secondary small">
        Showing <strong>${page.number * page.size + 1}</strong>&ndash;<strong>${page.number * page.size + page.numberOfElements}</strong>
        of <strong>${page.totalElements}</strong>
    </div>
    <c:if test="${page.totalPages > 1}">
    <nav aria-label="Pagination">
        <ul class="pagination pagination-sm mb-0">
            <li class="page-item ${page.first ? 'disabled' : ''}">
                <a class="page-link" href="<c:url value='${baseUrl}'/>?<c:out value='${query}'/>${sep}page=${page.number - 1}&size=${page.size}" aria-label="Previous">&laquo;</a>
            </li>
            <c:set var="start" value="${page.number - 2 < 0 ? 0 : page.number - 2}"/>
            <c:set var="end" value="${start + 4 > page.totalPages - 1 ? page.totalPages - 1 : start + 4}"/>
            <c:forEach var="i" begin="${start}" end="${end}">
                <li class="page-item ${i == page.number ? 'active' : ''}">
                    <a class="page-link" href="<c:url value='${baseUrl}'/>?<c:out value='${query}'/>${sep}page=${i}&size=${page.size}">${i + 1}</a>
                </li>
            </c:forEach>
            <li class="page-item ${page.last ? 'disabled' : ''}">
                <a class="page-link" href="<c:url value='${baseUrl}'/>?<c:out value='${query}'/>${sep}page=${page.number + 1}&size=${page.size}" aria-label="Next">&raquo;</a>
            </li>
        </ul>
    </nav>
    </c:if>
</div>
</c:if>
