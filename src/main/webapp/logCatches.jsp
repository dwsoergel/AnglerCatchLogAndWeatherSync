<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Log New Catch - Angler Catch Log</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4 mb-4">
    <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/home">
        Angler Catch Log &amp; Weather Sync
    </a>
    <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-light btn-sm">Back to Dashboard</a>
</nav>

<div class="container pb-5" style="max-width: 760px;">
    <div class="card shadow-sm">
        <div class="card-header bg-dark text-white">
            <h4 class="mb-0">Log New Catch &amp; Sync Weather</h4>
        </div>
        <div class="card-body">
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger"><c:out value="${errorMessage}"/></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/log-catch" method="post">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="species" class="form-label">Species *</label>
                        <input type="text" id="species" name="species" class="form-control"
                               placeholder="e.g., Largemouth Bass" required>
                    </div>
                    <div class="col-md-3">
                        <label for="weight" class="form-label">Weight (lbs) *</label>
                        <input type="number" step="0.1" min="0" id="weight" name="weight"
                               class="form-control" required>
                    </div>
                    <div class="col-md-3">
                        <label for="lengthIn" class="form-label">Length (in)</label>
                        <input type="number" step="0.1" min="0" id="lengthIn" name="lengthIn"
                               class="form-control">
                    </div>

                    <div class="col-md-6">
                        <label for="lureUsed" class="form-label">Lure / Tackle Used</label>
                        <input type="text" id="lureUsed" name="lureUsed" class="form-control"
                               placeholder="e.g., Green Pumpkin Senko">
                    </div>
                    <div class="col-md-6">
                        <label for="caughtAt" class="form-label">Date &amp; Time</label>
                        <input type="datetime-local" id="caughtAt" name="caughtAt" class="form-control"
                               value="${defaultDateTime}">
                    </div>

                    <div class="col-md-6">
                        <label for="latitude" class="form-label">Latitude (for Xweather Sync)</label>
                        <input type="number" step="any" id="latitude" name="latitude" class="form-control"
                               placeholder="e.g., 42.8350">
                    </div>
                    <div class="col-md-6">
                        <label for="longitude" class="form-label">Longitude (for Xweather Sync)</label>
                        <input type="number" step="any" id="longitude" name="longitude" class="form-control"
                               placeholder="e.g., -89.0676">
                    </div>

                    <div class="col-12">
                        <label for="notes" class="form-label">Notes / Observations</label>
                        <textarea id="notes" name="notes" rows="3" class="form-control"
                                  placeholder="Water clarity, depth, structure, retrieve speed..."></textarea>
                    </div>
                </div>

                <div class="mt-4 d-flex gap-2">
                    <button type="submit" class="btn btn-success">Save Catch &amp; Fetch Weather</button>
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary">Cancel</a>
                </div>
            </form>
        </div>
    </div>
</div>
</body>
</html>