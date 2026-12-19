<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<nav class="navbar navbar-dark bg-dark px-4 mb-4">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/home">
        Angler Catch Log &amp; Weather Sync
    </a>
    <div class="d-flex align-items-center gap-3 text-white">
        <c:if test="${not empty sessionScope.userName}">
            <span>Welcome, <c:out value="${sessionScope.userName}"/></span>
        </c:if>
        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Sign Out</a>
        <a href="${pageContext.request.contextPath}/log-catch" class="btn btn-success btn-sm">+ Log New Catch</a>
    </div>
</nav>