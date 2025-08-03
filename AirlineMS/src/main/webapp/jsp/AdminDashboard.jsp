<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%
  String ctx = request.getContextPath();
  com.airlinems.model.User admin = (com.airlinems.model.User) session.getAttribute("user");
  if (admin == null || admin.getRole() == null || !admin.getRole().equalsIgnoreCase("Admin")) {
      response.sendRedirect(ctx + "/jsp/login.jsp");
      return;
  }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Admin Dashboard</title>
  <link rel="stylesheet"
        href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
  <link rel="stylesheet" href="<%=ctx%>/css/AdminDashboard.css" />
</head>
<body>

  <header class="topbar">
    <div class="brand">
      <i class="fa-solid fa-plane-up"></i>
      <span>Admin Dashboard</span>
    </div>
    <div class="actions">
      <span class="who">Hello, <strong><%= admin.getUserName() %></strong></span>
      <a class="btn outline" href="<%=ctx%>/auth/logout" title="Logout">
        <i class="fa-solid fa-right-from-bracket"></i> Logout
      </a>
    </div>
  </header>

  <main class="wrap">
    <section class="grid">
      <!-- Carrier -->
      <article class="tile">
        <div class="tile-icon carrier">
          <i class="fa-solid fa-plane-departure"></i>
        </div>
        <h3>Carrier</h3>
        <p>Add, update, and manage airline carriers and discounts.</p>
        <a class="btn" href="<%=ctx%>/jsp/carrier.jsp">
          Manage Carrier <i class="fa-solid fa-arrow-right"></i>
        </a>
      </article>

      <!-- Flight -->
      <article class="tile">
        <div class="tile-icon flight">
          <i class="fa-solid fa-plane"></i>
        </div>
        <h3>Flight</h3>
        <p>Create and maintain flights, fares, and seat capacities.</p>
        <a class="btn" href="<%=ctx%>/jsp/flight.jsp">
          Manage Flight <i class="fa-solid fa-arrow-right"></i>
        </a>
      </article>

      <!-- User -->
      <article class="tile">
        <div class="tile-icon user">
          <i class="fa-solid fa-users"></i>
        </div>
        <h3>User</h3>
        <p>View customers, set roles, and handle user status.</p>
        <a class="btn" href="<%=ctx%>/jsp/users.jsp">
          Manage Users <i class="fa-solid fa-arrow-right"></i>
        </a>
      </article>

      <!-- Statics (Statistics) -->
      <article class="tile">
        <div class="tile-icon stats">
          <i class="fa-solid fa-chart-line"></i>
        </div>
        <h3>Statics</h3>
        <p>See bookings, revenue, and traffic trends at a glance.</p>
        <a class="btn" href="<%=ctx%>/jsp/statics.jsp">
          View Statics <i class="fa-solid fa-arrow-right"></i>
        </a>
      </article>
    </section>
  </main>

</body>
</html>
