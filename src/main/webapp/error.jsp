<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="statusCode" value="${not empty requestScope['javax.servlet.error.status_code'] ? requestScope['javax.servlet.error.status_code'] : requestScope['jakarta.servlet.error.status_code']}" />

<!DOCTYPE html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Error ${not empty statusCode ? statusCode : ''} - Angler Catch Log & Weather Sync" scope="request"/>
    <c:import url="/WEB-INF/includes/head.jsp"/>
</head>
<body class="bg-light d-flex flex-column min-vh-100">
<c:import url="/WEB-INF/includes/navbar.jsp"/>

<div class="container flex-grow-1 d-flex align-items-center justify-content-center pb-5">
    <div class="col-md-7 col-lg-5">
        <div class="card shadow-sm border-0 text-center">
            <div class="card-body p-4">
                <h1 class="display-4 fw-bold text-dark mb-2">
                    <c:out value="${not empty statusCode ? statusCode : 'Error'}"/>
                </h1>

                <c:choose>
                    <c:when test="${statusCode == 403}">
                        <h2 class="h4 mb-3">Access Denied</h2>
                        <p class="text-muted mb-4">
                            You do not have permission to view or modify that catch log.
                        </p>
                    </c:when>
                    <c:when test="${statusCode == 404}">
                        <h2 class="h4 mb-3">Page Not Found</h2>
                        <p class="text-muted mb-4">
                            The page or catch record you were looking for could not be found.
                        </p>
                    </c:when>
                    <c:when test="${statusCode == 500}">
                        <h2 class="h4 mb-3">Server Error</h2>
                        <p class="text-muted mb-4">
                            Something went wrong on our end while processing your request. Please try again.
                        </p>
                    </c:when>
                    <c:otherwise>
                        <h2 class="h4 mb-3">Unexpected Error</h2>
                        <p class="text-muted mb-4">
                            We hit an unexpected issue handling your request.
                        </p>
                    </c:otherwise>
                </c:choose>

                <a href="${pageContext.request.contextPath}/home" class="btn btn-primary px-4">
                    Back to Dashboard
                </a>
            </div>
        </div>
    </div>
</div>

<c:import url="/WEB-INF/includes/footer.jsp"/>
</body>
</html>