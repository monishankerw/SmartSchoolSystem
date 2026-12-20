<%@ tag description="Sortable column header link" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="field" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="baseUrl" required="true" %>
<%@ attribute name="sort" required="false" description="Current sort, e.g. firstName,asc" %>
<%@ attribute name="query" required="false" description="Filter query string without sort/page" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isActive" value="${sort == field.concat(',asc') or sort == field.concat(',desc') or sort == field}"/>
<c:set var="nextDir" value="${sort == field.concat(',asc') or sort == field ? 'desc' : 'asc'}"/>
<c:set var="q" value="${empty query ? '' : query.concat('&')}"/>
<a href="<c:url value='${baseUrl}'/>?<c:out value='${q}'/>sort=${field},${nextDir}">
    <c:out value="${label}"/>
    <c:choose>
        <c:when test="${isActive and nextDir == 'desc'}"><i class="bi bi-caret-up-fill"></i></c:when>
        <c:when test="${isActive}"><i class="bi bi-caret-down-fill"></i></c:when>
        <c:otherwise><i class="bi bi-arrow-down-up opacity-25"></i></c:otherwise>
    </c:choose>
</a>
