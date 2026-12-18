<nav class="navbar navbar-dark bg-dark px-4 mb-4">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/home">
        Angler Catch Log &amp; Weather Sync
    </a>
    <div class="d-flex align-items-center gap-3 text-white">
        <c:choose>
            <c:when test="${not empty sessionScope.userName}">
                <span>Welcome, <c:out value="${sessionScope.userName}"/></span>
            </c:when>
            <c:when test="${not empty angler.username}">
                <span>Welcome, <c:out value="${angler.username}"/></span>
            </c:when>
        </c:choose>
        <c:if test="${empty sessionScope.user}">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-light btn-sm">Log In</a>
        </c:if>
        <a href="${pageContext.request.contextPath}/log-catch" class="btn btn-success btn-sm">+ Log New Catch</a>
    </div>
</nav>