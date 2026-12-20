<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Attendance"/>
<c:set var="activeMenu" value="portal-attendance"/>
<c:set var="switchBase" value="/portal/attendance"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/portal/child-switcher.jspf" %>
<div class="row g-3 mb-3">
    <div class="col-6 col-lg-3"><div class="card"><div class="card-body"><div class="ss-stat-label">This year</div>
        <div class="ss-stat-value"><c:out value="${yearSummary.hasData ? yearSummary.percent : '-'}"/><c:if test="${yearSummary.hasData}">%</c:if></div></div></div></div>
    <div class="col-6 col-lg-3"><div class="card"><div class="card-body"><div class="ss-stat-label">Present</div><div class="ss-stat-value text-success"><c:out value="${yearSummary.present}"/></div></div></div></div>
    <div class="col-6 col-lg-3"><div class="card"><div class="card-body"><div class="ss-stat-label">Absent</div><div class="ss-stat-value text-danger"><c:out value="${yearSummary.absent}"/></div></div></div></div>
    <div class="col-6 col-lg-3"><div class="card"><div class="card-body"><div class="ss-stat-label">Late / leave</div><div class="ss-stat-value text-warning"><c:out value="${yearSummary.late + yearSummary.leave}"/></div></div></div></div>
</div>
<div class="card">
    <div class="card-header d-flex justify-content-between align-items-center">
        <span>Daily record</span>
        <form method="get" action="<c:url value='/portal/attendance'/>" class="d-flex gap-2">
            <input type="hidden" name="studentId" value="${student.id}">
            <input type="month" name="month" value="${month}" class="form-control form-control-sm" data-autosubmit aria-label="Month">
        </form>
    </div>
    <div class="table-responsive">
        <table class="table mb-0">
            <thead><tr><th>Date</th><th>Day</th><th>Status</th><th>Remarks</th></tr></thead>
            <tbody>
            <c:forEach var="a" items="${records}">
                <tr><td><c:out value="${a.attendanceDate}"/></td><td><c:out value="${a.attendanceDate.dayOfWeek}"/></td>
                    <td><ui:statusBadge value="${a.status}"/></td><td><c:out value="${a.remarks}"/></td></tr>
            </c:forEach>
            <c:if test="${empty records}"><tr><td colspan="4" class="ss-empty">No attendance recorded for this month.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
