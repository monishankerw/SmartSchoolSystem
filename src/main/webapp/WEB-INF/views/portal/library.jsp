<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Library"/>
<c:set var="activeMenu" value="portal-library"/>
<c:set var="switchBase" value="/portal/library"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/portal/child-switcher.jspf" %>
<div class="card">
    <div class="card-header">Borrowed books</div>
    <div class="table-responsive">
        <table class="table mb-0">
            <thead><tr><th>Book</th><th>Issued</th><th>Due</th><th>Returned</th><th class="text-end">Fine</th><th>Status</th></tr></thead>
            <tbody>
            <c:forEach var="i" items="${issues}">
                <c:set var="late" value="${i.status == 'ISSUED' and i.dueDate.isBefore(today)}"/>
                <tr class="${late ? 'table-danger' : ''}">
                    <td class="fw-semibold"><c:out value="${i.book.title}"/><div class="small text-secondary"><c:out value="${i.book.author}"/></div></td>
                    <td><c:out value="${i.issueDate}"/></td><td><c:out value="${i.dueDate}"/><c:if test="${late}"> <span class="badge text-bg-danger">Overdue</span></c:if></td>
                    <td><c:out value="${empty i.returnDate ? '-' : i.returnDate}"/></td>
                    <td class="text-end">&#8377;<fmt:formatNumber value="${i.fineAmount}" minFractionDigits="2"/></td>
                    <td><ui:statusBadge value="${i.status}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty issues}"><tr><td colspan="6" class="ss-empty">No books borrowed.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
