<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.time.LocalDate" %>
<%
    LocalDate minDate = LocalDate.now().plusDays(1);
%>
<!DOCTYPE html>
<html>
<head>
    <title>Customer Home</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/css/customerHome.css" />
    <link href="https://unpkg.com/boxicons@2.1.4/css/boxicons.min.css" rel="stylesheet" />
    <script src="<%=request.getContextPath()%>/js/customerhome.js" defer></script>
</head>
<body>
<jsp:include page="/jsp/common/header.jsp" />
    <div class="container">
        <h2>Search Flights</h2>
        <form id="flightSearchForm" action="SearchFlightsServlet" method="get">
	<label for="origin">Origin:</label>
    <div class="input-icon-group">
        <i class='bx bx-map input-icon'></i>
        <input type="text" id="origin" name="origin" placeholder="Enter origin" required>
    </div>

	<label for="destination">Destination:</label>
    <div class="input-icon-group">
        <i class='bx bx-map input-icon'></i>
        <input type="text" id="destination" name="destination" placeholder="Enter destination" required>
    </div>

    <label for="date">Date:</label>
    <input type="date" id="date" name="date" min="<%=minDate.toString()%>" required>

    <label for="time">Time:</label>
    <input type="time" id="time" name="time" required>
    <div id="formattedTime"></div>

    <button type="submit">Search</button>
</form>
    </div>
</body>
</html>


