<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<c:set var="pageTitle" value="Branding & images"/>
<c:set var="activeMenu" value="settings"/>
<c:set var="pageScript" value="/js/branding.js"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="card mb-3">
    <div class="card-body d-flex flex-wrap align-items-center justify-content-between gap-3">
        <div>
            <h5 class="mb-1"><i class="bi bi-arrow-repeat me-2"></i>Automatic background change</h5>
            <div class="text-secondary small">When a page has more than one active background, it changes automatically.
                Currently: <strong><c:out value="${branding.rotationSeconds == 0 ? 'off' : branding.rotationSeconds.toString().concat(' seconds')}"/></strong></div>
        </div>
        <form method="post" action="<c:url value='/settings/branding/rotation'/>" class="d-flex gap-2 align-items-center">
            <sec:csrfInput/>
            <select name="seconds" class="form-select" aria-label="Rotation interval">
                <c:forEach var="sec" items="${[0, 5, 8, 10, 15, 30, 60]}">
                    <option value="${sec}" ${sec == branding.rotationSeconds ? 'selected' : ''}>${sec == 0 ? 'Off' : sec.toString().concat(' seconds')}</option>
                </c:forEach>
            </select>
            <button class="btn btn-primary" type="submit">Save</button>
        </form>
    </div>
</div>

<c:set var="kind" value="${terms.name().toLowerCase()}"/>
<div class="card mb-3">
    <div class="card-body d-flex flex-wrap align-items-center gap-3">
        <img src="<c:url value='/images/${kind}-3d-login.webp'/>" alt="3D school building" width="88" height="88" class="rounded-3">
        <div class="flex-grow-1">
            <h5 class="mb-1"><i class="bi bi-box me-2"></i>3D background</h5>
            <div class="text-secondary small" id="background3dMessage" role="status">Adds the 3D pictures to the sign-in page and the dashboard banner.</div>
        </div>
        <button type="button" class="btn btn-primary" id="use3dBackground" data-api="<c:url value='/api/media'/>"
                data-login="<c:url value='/images/${kind}-3d-login.webp'/>" data-dashboard="<c:url value='/images/${kind}-3d-banner.webp'/>">Use 3D background</button>
    </div>
</div>

<c:forEach var="entry" items="${imagesBySlot}">
    <c:set var="slot" value="${entry.key}"/>
    <div class="card mb-3" id="${slot}">
        <div class="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
            <span><c:out value="${slot.description}"/>
                <span class="badge text-bg-light border ms-1">${slot.multiple ? 'Multiple images, rotate' : 'Single image'}</span></span>
            <form method="post" action="<c:url value='/settings/branding/upload'/>" enctype="multipart/form-data" class="d-flex flex-wrap gap-2">
                <sec:csrfInput/>
                <input type="hidden" name="slot" value="${slot}">
                <input type="file" name="file" accept="image/png,image/jpeg,image/webp,image/gif" class="form-control form-control-sm" required aria-label="Image file">
                <input type="text" name="altText" class="form-control form-control-sm" placeholder="Description (optional)" maxlength="150" aria-label="Description">
                <button class="btn btn-sm btn-primary text-nowrap" type="submit" data-loading-text="Uploading..."><i class="bi bi-upload me-1"></i>Upload</button>
            </form>
        </div>
        <div class="card-body">
            <div class="row g-3">
                <c:set var="square" value="${slot == 'LOGO' or slot == 'FAVICON' or slot == 'STUDENT_PLACEHOLDER'}"/>
                <c:if test="${empty entry.value}">
                    <div class="col-sm-6 col-lg-3">
                        <img class="ss-media-thumb ${square ? 'square' : ''}" src="<c:url value='${slot.defaultPath}'/>" alt="Default image">
                        <div class="small text-secondary mt-1"><span class="badge text-bg-success">In use</span> Built-in default</div>
                    </div>
                </c:if>
                <c:forEach var="m" items="${entry.value}">
                    <div class="col-sm-6 col-lg-3">
                        <img class="ss-media-thumb ${square ? 'square' : ''}" src="<c:url value='${m.url}'/>" alt="<c:out value='${m.altText}'/>" loading="lazy">
                        <div class="small mt-1">
                            <c:choose>
                                <c:when test="${m.active}"><span class="badge text-bg-success">In use</span></c:when>
                                <c:otherwise><span class="badge text-bg-secondary">Hidden</span></c:otherwise>
                            </c:choose>
                            <span class="text-secondary"><c:out value="${m.width}"/>&times;<c:out value="${m.height}"/> &middot; <fmt:formatNumber value="${m.sizeBytes / 1024}" maxFractionDigits="0"/> KB</span>
                        </div>
                        <div class="small text-truncate text-secondary" title="<c:out value='${m.originalName}'/>"><c:out value="${m.originalName}"/></div>
                        <div class="d-flex flex-wrap gap-1 mt-2">
                            <form method="post" action="<c:url value='/settings/branding/${m.id}/active'/>">
                                <sec:csrfInput/><input type="hidden" name="active" value="${!m.active}">
                                <button class="btn btn-sm ${m.active ? 'btn-outline-secondary' : 'btn-outline-success'}" type="submit">${m.active ? 'Hide' : 'Use'}</button>
                            </form>
                            <c:if test="${slot.multiple}">
                                <form method="post" action="<c:url value='/settings/branding/${m.id}/order'/>" class="d-flex gap-1">
                                    <sec:csrfInput/>
                                    <input type="number" name="sortOrder" value="${m.sortOrder}" min="0" max="10000" class="form-control form-control-sm" style="width:5rem" aria-label="Display order">
                                    <button class="btn btn-sm btn-light" type="submit" title="Save order"><i class="bi bi-sort-numeric-down"></i></button>
                                </form>
                            </c:if>
                            <form method="post" action="<c:url value='/settings/branding/${m.id}/delete'/>" data-confirm="Delete this image permanently?">
                                <sec:csrfInput/><button class="btn btn-sm btn-light text-danger" type="submit" title="Delete"><i class="bi bi-trash"></i></button>
                            </form>
                        </div>
                    </div>
                </c:forEach>
            </div>
            <c:if test="${not empty entry.value and slot.multiple}">
                <div class="small text-secondary mt-3">Hide every upload to fall back to the built-in image. Lower order numbers are shown first.</div>
            </c:if>
        </div>
    </div>
</c:forEach>
<p class="small text-secondary">PNG, JPEG, WebP or GIF. Backgrounds: up to 5 MB, at least 800 px wide (1920&times;1080 recommended).
    Logo and placeholder: up to 1 MB. Favicon: up to 512 KB, square.</p>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
