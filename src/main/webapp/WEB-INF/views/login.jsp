<%@ include file="/WEB-INF/views/common/taglibs.jspf" %>
<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in | SmartSchool ERP</title>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/favicon.svg'/>">
    <script src="<c:url value='/js/theme.js'/>"></script>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
          integrity="sha384-XGjxtQfXaH2tnPFa9x+ruJTuLE3Aa6LhHSWRr1XeTyhezb4abCG4ccI5AkVDxqC+" crossorigin="anonymous">
    <link rel="stylesheet" href="<c:url value='/css/app.css'/>">
</head>
<body>
<div class="ss-login">
    <section class="ss-login-art">
        <div class="d-flex align-items-center gap-3">
            <img src="<c:url value='/images/logo.svg'/>" alt="" width="48" height="48">
            <span class="fs-4 fw-bold">SmartSchool ERP</span>
        </div>
        <div>
            <h1>Run your entire school<br>from one place.</h1>
            <p class="lead text-white-50 mb-4">Admissions, attendance, fees, examinations, library, transport and payroll &mdash;
                built for Indian schools.</p>
            <div class="d-flex flex-wrap gap-4 small">
                <span><i class="bi bi-shield-lock me-1"></i>Role-based access</span>
                <span><i class="bi bi-receipt me-1"></i>Instant fee receipts</span>
                <span><i class="bi bi-graph-up me-1"></i>Live analytics</span>
            </div>
        </div>
        <div class="small text-white-50">Secure sign-in &middot; Sessions expire after 30 minutes of inactivity</div>
    </section>
    <section class="ss-login-form">
        <div class="ss-login-card">
            <div class="text-center mb-4">
                <img src="<c:url value='/images/logo.svg'/>" alt="SmartSchool" width="56" height="56" class="mb-3 d-lg-none">
                <h2 class="fw-bold mb-1">Welcome back</h2>
                <p class="text-secondary">Sign in to continue to your dashboard</p>
            </div>
            <c:if test="${param.error != null}">
                <div class="alert alert-danger d-flex align-items-center" role="alert">
                    <i class="bi bi-exclamation-triangle me-2"></i>Invalid username or password, or the account is disabled.
                </div>
            </c:if>
            <c:if test="${param.logout != null}">
                <div class="alert alert-success" role="status"><i class="bi bi-check-circle me-2"></i>You have been signed out.</div>
            </c:if>
            <c:if test="${param.expired != null}">
                <div class="alert alert-warning" role="status">Your session expired. Please sign in again.</div>
            </c:if>
            <form method="post" action="<c:url value='/login'/>" novalidate>
                <sec:csrfInput/>
                <div class="mb-3">
                    <label for="username" class="form-label">Username</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-person"></i></span>
                        <input type="text" id="username" name="username" class="form-control" required autofocus
                               autocomplete="username" maxlength="60">
                    </div>
                </div>
                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-lock"></i></span>
                        <input type="password" id="password" name="password" class="form-control" required
                               autocomplete="current-password" maxlength="72">
                    </div>
                </div>
                <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold" data-loading-text="Signing in...">
                    Sign in <i class="bi bi-arrow-right ms-1"></i>
                </button>
            </form>
            <p class="text-center text-secondary small mt-4 mb-0">Forgot your password? Contact the school office.</p>
        </div>
    </section>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz" crossorigin="anonymous"></script>
<script src="<c:url value='/js/app.js'/>"></script>
</body>
</html>
