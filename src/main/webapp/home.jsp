<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Angler Catch Log &amp; Weather Sync</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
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

<div class="container pb-5">
    <!-- Summary Metric Cards -->
    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <div class="card shadow-sm text-center p-3">
                <div class="text-muted small text-uppercase">Total Catches</div>
                <div class="fs-2 fw-bold"><c:out value="${totalCatches}"/></div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm text-center p-3">
                <div class="text-muted small text-uppercase">Personal Best</div>
                <div class="fs-4 fw-bold">
                    <c:choose>
                        <c:when test="${not empty personalBest}">
                            <c:out value="${personalBest.weight}"/> lbs (<c:out value="${personalBest.species}"/>)
                        </c:when>
                        <c:otherwise>N/A</c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm text-center p-3">
                <div class="text-muted small text-uppercase">Favorite Lure</div>
                <div class="fs-4 fw-bold"><c:out value="${favoriteLure}"/></div>
            </div>
        </div>
    </div>

    <!-- Filter Bar -->
    <form action="${pageContext.request.contextPath}/home" method="get" class="card card-body shadow-sm mb-4">
        <div class="row g-3 align-items-end">
            <div class="col-md-4">
                <label for="species" class="form-label">Filter by Species</label>
                <select id="species" name="species" class="form-select">
                    <option value="">All Species</option>
                    <c:forEach var="sp" items="${speciesOptions}">
                        <option value="<c:out value='${sp}'/>" ${sp eq selectedSpecies ? 'selected' : ''}>
                            <c:out value="${sp}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-4">
                <label for="lure" class="form-label">Filter by Lure</label>
                <select id="lure" name="lure" class="form-select">
                    <option value="">All Lures</option>
                    <c:forEach var="lr" items="${lureOptions}">
                        <option value="<c:out value='${lr}'/>" ${lr eq selectedLure ? 'selected' : ''}>
                            <c:out value="${lr}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">Apply Filters</button>
                <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary">Reset</a>
            </div>
        </div>
    </form>

    <!-- Catch History Table -->
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-dark">
                <tr>
                    <th>Date</th>
                    <th>Species</th>
                    <th>Weight / Length</th>
                    <th>Lure</th>
                    <th>Temp / Pressure</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty catches}">
                        <tr>
                            <td colspan="6" class="text-center py-4 text-muted">
                                No catches logged yet. Click <strong>+ Log New Catch</strong> to record your first catch!
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="c" items="${catches}">
                            <tr>
                                <td><c:out value="${c.formattedCaughtAt}"/></td>
                                <td class="fw-semibold"><c:out value="${c.species}"/></td>
                                <td><c:out value="${c.weight}"/> lbs / <c:out value="${c.lengthIn}"/> in</td>
                                <td><c:out value="${not empty c.lureUsed ? c.lureUsed : 'N/A'}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty c.temperatureF}">
                                            <c:out value="${c.temperatureF}"/> &deg;F / <c:out value="${c.barometricPressure}"/>
                                        </c:when>
                                        <c:otherwise>N/A</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/catch-details?id=${c.id}"
                                       class="btn btn-sm btn-outline-primary">View</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>