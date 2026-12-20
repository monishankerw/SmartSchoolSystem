<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="editing" value="${not empty bookForm.id}"/>
<c:set var="pageTitle" value="${editing ? 'Edit book' : 'Add book'}"/>
<c:set var="activeMenu" value="library"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:url var="action" value="${editing ? '/library/books/'.concat(bookForm.id) : '/library/books'}"/>
<form:form modelAttribute="bookForm" action="${action}" method="post" novalidate="novalidate">
    <div class="card mb-3">
        <div class="card-header"><i class="bi bi-book me-2"></i>Book details</div>
        <div class="card-body">
            <form:errors path="*" cssClass="alert alert-danger d-block" element="div"/>
            <div class="row g-3">
                <ui:field path="isbn" label="ISBN" required="true" col="col-md-4" maxlength="17" help="ISBN-10 or ISBN-13; hyphens are ignored"/>
                <ui:field path="title" label="Title" required="true" col="col-md-8" maxlength="200"/>
                <ui:field path="author" label="Author" required="true" col="col-md-6" maxlength="150"/>
                <ui:field path="publisher" label="Publisher" col="col-md-6" maxlength="150"/>
                <div class="col-md-4">
                    <form:label path="category" cssClass="form-label">Category</form:label>
                    <form:input path="category" cssClass="form-control" cssErrorClass="form-control is-invalid" list="bookCategories" maxlength="60"/>
                    <datalist id="bookCategories">
                        <c:forEach var="cat" items="${categories}"><option value="<c:out value='${cat}'/>"></option></c:forEach>
                    </datalist>
                    <form:errors path="category" cssClass="invalid-feedback d-block" element="div"/>
                </div>
                <ui:field path="edition" label="Edition" col="col-md-4" maxlength="30"/>
                <ui:field path="publishedYear" label="Published year" type="number" col="col-md-4"/>
                <ui:field path="totalCopies" label="Total copies" type="number" required="true" col="col-md-4"
                          help="${editing ? 'Available copies are recalculated from copies currently issued' : ''}"/>
                <ui:field path="rackNumber" label="Rack number" col="col-md-4" maxlength="20"/>
                <ui:field path="price" label="Price (Rs.)" type="number" step="0.01" col="col-md-4" help="Charged as the fine if a copy is lost"/>
            </div>
        </div>
    </div>
    <div class="d-flex justify-content-end gap-2">
        <a href="<c:url value='/library/books'/>" class="btn btn-light">Cancel</a>
        <button type="submit" class="btn btn-primary" data-loading-text="Saving..."><i class="bi bi-check2 me-1"></i>${editing ? 'Save changes' : 'Add book'}</button>
    </div>
</form:form>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
