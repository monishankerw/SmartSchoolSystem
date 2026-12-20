<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Timetable"/>
<c:set var="activeMenu" value="portal-timetable"/>
<c:set var="switchBase" value="/portal/timetable"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/portal/child-switcher.jspf" %>
<div class="card">
    <div class="card-header d-flex justify-content-between"><span>Weekly timetable</span>
        <button class="btn btn-sm btn-light ss-no-print" data-print><i class="bi bi-printer"></i></button></div>
    <div class="table-responsive">
        <table class="table table-bordered ss-timetable mb-0">
            <thead><tr><th>Day</th><c:forEach var="p" items="${grid.periods}"><th>Period <c:out value="${p}"/></th></c:forEach></tr></thead>
            <tbody>
            <c:forEach var="row" items="${grid.rows}">
                <tr><th><c:out value="${row.day}"/></th>
                    <c:forEach var="cell" items="${row.cells}">
                        <td><c:if test="${not empty cell}"><div class="ss-slot">
                            <div class="fw-semibold"><c:out value="${cell.subject.name}"/></div>
                            <div class="small text-secondary"><c:out value="${cell.startTime}"/>&ndash;<c:out value="${cell.endTime}"/></div>
                            <c:if test="${not empty cell.teacher}"><div class="small"><c:out value="${cell.teacher.fullName}"/></div></c:if>
                        </div></c:if></td>
                    </c:forEach></tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
    <c:if test="${grid.entryCount == 0}"><div class="ss-empty"><i class="bi bi-calendar3-week"></i>The timetable has not been published yet.</div></c:if>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
