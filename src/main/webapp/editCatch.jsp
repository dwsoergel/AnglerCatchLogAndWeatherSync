<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Edit Catch - Angler Catch Log &amp; Weather Sync</title>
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
        <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light btn-sm">Dashboard</a>
    </div>
</nav>

<div class="container pb-5" style="max-width: 760px;">
    <div class="card shadow-sm p-4">
        <h1 class="h4 mb-3">Edit Catch</h1>

        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger" role="alert">
                <c:out value="${errorMessage}"/>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/editCatch" method="post">
            <input type="hidden" name="id" value="<c:out value='${catchLog.id}'/>">

            <div class="row g-3">
                <div class="col-md-6">
                    <label for="species" class="form-label">Species <span class="text-danger">*</span></label>
                    <input type="text" id="species" name="species" class="form-control"
                           value="<c:out value='${catchLog.species}'/>" required>
                </div>

                <div class="col-md-3">
                    <label for="weight" class="form-label">Weight (lbs) <span class="text-danger">*</span></label>
                    <input type="number" step="any" id="weight" name="weight" class="form-control"
                           value="<c:out value='${catchLog.weight}'/>" required>
                </div>

                <div class="col-md-3">
                    <label for="lengthIn" class="form-label">Length (in)</label>
                    <input type="number" step="any" id="lengthIn" name="lengthIn" class="form-control"
                           value="<c:out value='${catchLog.lengthIn}'/>">
                </div>

                <div class="col-md-6">
                    <label for="lureUsed" class="form-label">Lure Used</label>
                    <input type="text" id="lureUsed" name="lureUsed" class="form-control"
                           value="<c:out value='${catchLog.lureUsed}'/>">
                </div>

                <div class="col-md-6">
                    <label for="caughtAt" class="form-label">Caught At</label>
                    <input type="datetime-local" id="caughtAt" name="caughtAt" class="form-control"
                           value="<c:out value='${catchLog.caughtAt}'/>">
                </div>

                <div class="col-md-6">
                    <label for="latitude" class="form-label">Latitude</label>
                    <input type="number" step="any" id="latitude" name="latitude" class="form-control"
                           value="<c:out value='${catchLog.latitude}'/>">
                </div>

                <div class="col-md-6">
                    <label for="longitude" class="form-label">Longitude</label>
                    <input type="number" step="any" id="longitude" name="longitude" class="form-control"
                           value="<c:out value='${catchLog.longitude}'/>">
                </div>

                <div class="col-12">
                    <label for="notes" class="form-label">Notes</label>
                    <textarea id="notes" name="notes" rows="3" class="form-control"><c:out value="${catchLog.notes}"/></textarea>
                </div>
            </div>

            <div class="d-flex gap-2 mt-4">
                <button type="submit" class="btn btn-primary">Save Changes</button>
                <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>