<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Catch Details - Angler Catch Log" scope="request"/>
    <c:import url="/WEB-INF/includes/head.jsp"/>
</head>
<body class="bg-light">
<c:import url="/WEB-INF/includes/navbar.jsp"/>

<div class="container pb-5" style="max-width: 900px;">
    <div class="row g-4">
        <!-- Left Card: Catch Details -->
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header bg-dark text-white fw-bold">CATCH DETAILS</div>
                <div class="card-body">
                    <p><strong>Species:</strong> <c:out value="${catchLog.species}"/></p>
                    <p><strong>Weight:</strong> <c:out value="${catchLog.weight}"/> lbs</p>
                    <p><strong>Length:</strong> <c:out value="${catchLog.lengthIn}"/> in</p>
                    <p><strong>Lure / Tackle:</strong> <c:out value="${not empty catchLog.lureUsed ? catchLog.lureUsed : 'N/A'}"/></p>
                    <p><strong>Date &amp; Time:</strong> <c:out value="${catchLog.formattedCaughtAt}"/></p>
                    <p><strong>Coordinates:</strong>
                        <c:choose>
                            <c:when test="${not empty catchLog.latitude and not empty catchLog.longitude}">
                                <c:out value="${catchLog.latitude}"/>, <c:out value="${catchLog.longitude}"/>
                            </c:when>
                            <c:otherwise>N/A</c:otherwise>
                        </c:choose>
                    </p>
                    <p class="mb-0"><strong>Notes:</strong> <c:out value="${not empty catchLog.notes ? catchLog.notes : 'None'}"/></p>
                </div>
            </div>
        </div>

        <!-- Right Card: Weather Conditions -->
        <div class="col-md-6">
            <div class="card shadow-sm h-100">
                <div class="card-header bg-primary text-white fw-bold">WEATHER CONDITIONS</div>
                <div class="card-body">
                    <p><strong>Temperature:</strong>
                        <c:choose>
                            <c:when test="${not empty catchLog.temperatureF}">
                                <c:out value="${catchLog.temperatureF}"/> &deg;F
                            </c:when>
                            <c:otherwise>Unavailable</c:otherwise>
                        </c:choose>
                    </p>
                    <p><strong>Barometric Pressure:</strong>
                        <c:choose>
                            <c:when test="${not empty catchLog.pressureInHg}">
                                <c:out value="${catchLog.pressureInHg}"/> inHg
                            </c:when>
                            <c:otherwise>Unavailable</c:otherwise>
                        </c:choose>
                    </p>
                    <p><strong>Wind:</strong>
                        <c:choose>
                            <c:when test="${not empty catchLog.windSpeedMph and not empty catchLog.windDirection}">
                                <c:out value="${catchLog.windSpeedMph}"/> mph <c:out value="${catchLog.windDirection}"/>
                            </c:when>
                            <c:when test="${not empty catchLog.windSpeedMph}">
                                <c:out value="${catchLog.windSpeedMph}"/> mph
                            </c:when>
                            <c:when test="${not empty catchLog.windDirection}">
                                <c:out value="${catchLog.windDirection}"/>
                            </c:when>
                            <c:otherwise>Unavailable</c:otherwise>
                        </c:choose>
                    </p>
                    <p><strong>Humidity:</strong>
                        <c:choose>
                            <c:when test="${not empty catchLog.humidityPercent}">
                                <c:out value="${catchLog.humidityPercent}"/>%
                            </c:when>
                            <c:otherwise>Unavailable</c:otherwise>
                        </c:choose>
                    </p>
                    <p class="mb-0"><strong>Conditions:</strong>
                        <c:out value="${not empty catchLog.weatherCondition ? catchLog.weatherCondition : 'Unavailable'}"/>
                    </p>
                </div>
            </div>
        </div>
    </div>

    <!-- Action Bar -->
    <div class="mt-4 d-flex justify-content-between align-items-center">
        <a href="${pageContext.request.contextPath}/home" class="btn btn-secondary">Back to Dashboard</a>
        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/editCatch?id=${catchLog.id}" class="btn btn-primary">Edit Catch</a>
            <form action="${pageContext.request.contextPath}/catch-details" method="post"
                  onsubmit="return confirm('Delete this catch log?');">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${catchLog.id}">
                <button type="submit" class="btn btn-danger">Delete Catch</button>
            </form>
        </div>
    </div>
</div>

<c:import url="/WEB-INF/includes/footer.jsp"/>
</body>
</html>