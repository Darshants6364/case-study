<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%@ page import="java.util.*" %>
<%@ page import="com.airlinems.model.Flight" %>
<%@ page import="com.airlinems.model.FlightSchedule" %>
<%
  String ctx = request.getContextPath();
  com.airlinems.model.User admin = (com.airlinems.model.User) session.getAttribute("user");
  if (admin == null || admin.getRole() == null || !admin.getRole().equalsIgnoreCase("Admin")) {
      response.sendRedirect(ctx + "/jsp/login.jsp"); return;
  }

  @SuppressWarnings("unchecked")
  List<FlightSchedule> schedules = (List<FlightSchedule>) request.getAttribute("schedules");
  @SuppressWarnings("unchecked")
  List<Flight> flights = (List<Flight>) request.getAttribute("flights");
  @SuppressWarnings("unchecked")
  Map<Integer, Flight> flightMap = (Map<Integer, Flight>) request.getAttribute("flightMap");
  @SuppressWarnings("unchecked")
  Map<String, String> carrierNameById = (Map<String, String>) request.getAttribute("carrierNameById");

  if (schedules == null || flights == null || flightMap == null || carrierNameById == null) {
      response.sendRedirect(ctx + "/admin/flightschedule"); return;
  }

  String flash = (String) session.getAttribute("flash_success");
  if (flash != null) { session.removeAttribute("flash_success"); }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Flight Schedule</title>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>
  <link rel="stylesheet" href="<%=ctx%>/css/flightschedule.css">
  <style>
    .toast { position: fixed; right: 20px; bottom: 20px; z-index: 2000; background: #10b981; color: #fff; padding: 10px 14px; border-radius: 8px; box-shadow: 0 8px 20px rgba(0,0,0,.15); }
    .action-btn { border:none; background:transparent; cursor:pointer; padding:.35rem .45rem; border-radius:6px; }
    .action-btn.edit { color:#2563eb; }
    .action-btn.cancel { color:#dc2626; }
    .action-btn:hover { background: rgba(0,0,0,.06); }
    #error { display:none; margin:0 0 12px; padding:10px 12px; border:1px solid #fecaca; background:#fee2e2; color:#b91c1c; border-radius:6px; font-size:14px; }
  </style>
</head>
<body>

<header class="topbar">
  <div class="left">
    <a href="<%=ctx%>/jsp/AdminDashboard.jsp" class="home-link" title="Go to Dashboard">
      <i id="home-icon" class="fa-solid fa-house"></i>
    </a>
  </div>
  <div class="center">
    <i class="fa-solid fa-calendar-days"></i>
    <span>Flight Schedule</span>
  </div>
  <div class="right">
    <span class="who">Hello, <strong><%= admin.getUserName() %></strong></span>
    <a class="btn outline" href="<%=ctx%>/auth/logout" title="Logout">
      <i class="fa-solid fa-right-from-bracket"></i> Logout
    </a>
  </div>
</header>

<main class="wrap">
  <!-- Controls -->
  <section class="grid">
    <article class="tile">
      <div class="tile-icon flight"><i class="fa-solid fa-plus"></i></div>
      <h3>Add Schedule</h3>
      <p>Create a new flight schedule</p>
      <button class="btn" id="addScheduleBtn">Add Schedule <i class="fa-solid fa-arrow-right"></i></button>
    </article>
  </section>

  <!-- Table card -->
  <section class="card">
    <h2><i class="fa-solid fa-calendar-days"></i> All Schedules</h2>
    <table class="data-table">
      <thead>
      <tr>
        <th>Schedule ID</th>
        <th>Flight ID</th>
        <th>Flight Name</th>
        <th>Carrier</th>
        <th>Origin</th>
        <th>Arrival</th>
        <th>Date of Travel</th>
        <th>Arrival Date</th>
        <th>Status</th>
        <th>Action</th>
      </tr>
      </thead>
      <tbody>
      <%
        if (!schedules.isEmpty()) {
          for (FlightSchedule s : schedules) {
            Flight f = flightMap.get(s.getFlightId());
            String flightName = f != null ? f.getFlightName() : "-";
            String carrierId  = f != null ? f.getCarrierId()  : "-";
            String carrierNm  = carrierNameById.getOrDefault(carrierId, "-");
            String origin     = f != null ? f.getOrigin()      : "-";
            String arrival    = f != null ? f.getDestination() : "-";
            String status     = (s.getCancelStatus() != null && s.getCancelStatus()) ? "Cancelled" : "Active";
      %>
        <tr
          data-schedule-id="<%= s.getFlightScheduleId() %>"
          data-flight-id="<%= s.getFlightId() %>"
          data-flight-name="<%= flightName %>"
          data-carrier-name="<%= carrierNm %>"
          data-dep="<%= s.getDateOfTravel() %>"
          data-arr="<%= s.getArrivalDate() %>">
          <td><%= s.getFlightScheduleId() %></td>
          <td><%= s.getFlightId() %></td>
          <td><%= flightName %></td>
          <td><%= carrierNm %></td>
          <td><%= origin %></td>
          <td><%= arrival %></td>
          <td><%= s.getDateOfTravel() %></td>
          <td><%= s.getArrivalDate() %></td>
          <td><%= status %></td>
          <td>
            <button class="action-btn edit" title="Edit" onclick="editSchedule(this)">
              <i class="fa-solid fa-pen-to-square"></i>
            </button>
            <% if (!(s.getCancelStatus()!=null && s.getCancelStatus())) { %>
              <button class="action-btn cancel" title="Cancel" onclick="askCancel(this)">
                <i class="fa-solid fa-ban"></i>
              </button>
            <% } else { %>
              —
            <% } %>
          </td>
        </tr>
      <%
          }
        } else {
      %>
        <tr><td colspan="10" style="text-align:center;">No schedules found.</td></tr>
      <% } %>
      </tbody>
    </table>
  </section>
</main>

<!-- Add/Edit Schedule Modal -->
<div class="modal" id="addScheduleModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2 id="modalTitle"><i class="fa-solid fa-plus"></i> Add Flight Schedule</h2>
    <div id="error"></div>
    <form id="scheduleForm" action="<%=ctx%>/admin/flightschedule/save" method="post">
      <input type="hidden" name="flightScheduleId" id="flightScheduleId">
      <div class="form-row">
        <div class="input-group">
          <label for="flightId">Flight</label>
          <select id="flightId" name="flightId" required>
            <option value="">-- Select Flight --</option>
            <% for (Flight f : flights) {
                 String carrNm = carrierNameById.getOrDefault(f.getCarrierId(), "-");
            %>
              <option value="<%=f.getFlightId()%>">
                <%=f.getFlightId()%> - <%=f.getFlightName()%> ( <%=carrNm%> )
              </option>
            <% } %>
          </select>
        </div>
        <div class="input-group">
          <label for="dateOfTravel">Date & Time (Departure)</label>
          <input type="datetime-local" id="dateOfTravel" name="dateOfTravel" required>
        </div>
        <div class="input-group">
          <label for="arrivalDate">Arrival Date & Time</label>
          <input type="datetime-local" id="arrivalDate" name="arrivalDate" required>
        </div>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn" id="saveBtn">Save Schedule</button>
        <button type="button" class="btn outline" id="cancelAddSchedule">Cancel</button>
      </div>
    </form>
  </div>
</div>

<!-- Cancel Confirm Modal -->
<div class="modal" id="cancelModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2><i class="fa-solid fa-triangle-exclamation"></i> Confirm Cancel</h2>
    <p id="cancelText" style="margin:10px 0 16px; text-align:center;"></p>
    <form id="cancelForm" action="<%=ctx%>/admin/flightschedule/cancel" method="post">
      <input type="hidden" name="flightScheduleId" id="cancelScheduleId">
      <div class="form-actions">
        <button type="submit" class="btn danger">Yes, Cancel</button>
        <button type="button" class="btn danger outline" id="cancelClose">No</button>
      </div>
    </form>
  </div>
</div>

<script>
  <% if (flash != null) { %>
    (function(){ const t=document.createElement('div'); t.className='toast'; t.textContent='<%=flash.replace("'", "\\'")%>'; document.body.appendChild(t); setTimeout(()=>t.remove(),2500); })();
  <% } %>
</script>

<script src="<%=ctx%>/js/flightschedule.js"></script>
</body>
</html>
