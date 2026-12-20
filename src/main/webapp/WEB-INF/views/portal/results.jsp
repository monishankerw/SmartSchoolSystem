<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Results"/>
<c:set var="activeMenu" value="portal-results"/>
<c:set var="switchBase" value="/portal/results"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/portal/child-switcher.jspf" %>
<div class="card">
    <div class="table-responsive">
        <table class="table mb-0">
            <thead><tr><th>Examination</th><th>Dates</th><th class="text-end">Marks</th><th class="text-end">Percentage</th><th>Grade</th><th>Rank</th><th>Result</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${results}">
                <tr>
                    <td class="fw-semibold"><c:out value="${r.exam.name}"/></td>
                    <td class="small"><c:out value="${r.exam.startDate}"/> &ndash; <c:out value="${r.exam.endDate}"/></td>
                    <td class="text-end"><fmt:formatNumber value="${r.totalObtained}" maxFractionDigits="1"/> / <fmt:formatNumber value="${r.totalMax}" maxFractionDigits="0"/></td>
                    <td class="text-end fw-bold"><c:out value="${r.percentage}"/>%</td>
                    <td><span class="badge text-bg-primary"><c:out value="${r.grade}"/></span></td>
                    <td><c:out value="${r.classRank}"/></td>
                    <td><ui:statusBadge value="${r.status}"/></td>
                    <td class="text-end"><a class="btn btn-sm btn-outline-primary" target="_blank" rel="noopener"
                        href="<c:url value='/portal/results/${r.exam.id}/report-card?studentId=${student.id}'/>"><i class="bi bi-file-pdf me-1"></i>Report card</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty results}"><tr><td colspan="8" class="ss-empty">No results have been published yet.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
