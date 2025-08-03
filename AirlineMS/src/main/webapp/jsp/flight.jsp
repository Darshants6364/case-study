<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%@ page import="java.util.List" %>
<%@ page import="com.airlinems.model.Flight"%>
<%@ page import="com.airlinems.model.Carrier"%>
<%
  String ctx = request.getContextPath();
  com.airlinems.model.User admin = (com.airlinems.model.User) session.getAttribute("user");
  if (admin == null || admin.getRole() == null || !admin.getRole().equalsIgnoreCase("Admin")) {
      response.sendRedirect(ctx + "/jsp/login.jsp"); return;
  }
  @SuppressWarnings("unchecked")
  List<Flight> flights = (List<Flight>) request.getAttribute("flights");
  @SuppressWarnings("unchecked")
  List<Carrier> carrierOptions = (List<Carrier>) request.getAttribute("carrierOptions");
  if (flights == null || carrierOptions == null) { response.sendRedirect(ctx + "/admin/flight"); return; }

  String flash = (String) session.getAttribute("flash_success");
  if (flash != null) { session.removeAttribute("flash_success"); }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Flight Management</title>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
  <link rel="stylesheet" href="<%=ctx%>/css/flight.css">
  <style>
    .action-btn { border:none; background:transparent; cursor:pointer; padding:.35rem .45rem; border-radius:6px; }
    .action-btn.edit { color:#2563eb; }
    .action-btn.delete { color:#dc2626; }
    .action-btn:hover { background: rgba(0,0,0,.06); }
    .toast {
      position: fixed; right: 20px; bottom: 20px; z-index: 2000;
      background: #10b981; color: #fff; padding: 10px 14px; border-radius: 8px;
      box-shadow: 0 8px 20px rgba(0,0,0,.15);
    }
    .modal .danger { background:#dc2626; color:#fff; }
    .modal .danger.outline { background:transparent; color:#dc2626; border:2px solid #dc2626; }
    .modal .danger.outline:hover { background:#dc2626; color:#fff; }
    /* Error box */
    #error {
      display:none; margin:0 0 12px 0; padding:10px 12px;
      border:1px solid #fecaca; background:#fee2e2; color:#b91c1c;
      border-radius:6px; font-size:14px;
    }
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
    <i class="fa-solid fa-plane"></i>
    <span>Flight Management</span>
  </div>
  <div class="right">
    <span class="who">Hello, <strong><%= admin.getUserName() %></strong></span>
    <a class="btn outline" href="<%=ctx%>/auth/logout" title="Logout">
      <i class="fa-solid fa-right-from-bracket"></i> Logout
    </a>
  </div>
</header>

<main class="wrap">
  <section class="card">
    <h2><i class="fa-solid fa-plane"></i> All Flights</h2>
    <table class="data-table">
      <thead>
      <tr>
        <th>ID</th>
        <th>Flight Name</th>
        <th>Carrier</th>
        <th>Origin</th>
        <th>Destination</th>
        <th>Price</th>
        <th>Seats</th>
        <th>Action</th>
      </tr>
      </thead>
      <tbody id="flightsTableBody">
      <%
        if (!flights.isEmpty()) {
          for (Flight f : flights) {
      %>
        <tr
          data-id="<%=f.getFlightId()%>"
          data-name="<%=f.getFlightName()%>"
          data-carrier="<%=f.getCarrierId()%>"
          data-origin="<%=f.getOrigin()%>"
          data-destination="<%=f.getDestination()%>"
          data-price="<%=f.getPrice()%>"
          data-economy="<%=f.getEconomySeats()%>"
          data-business="<%=f.getBusinessSeats()%>"
          data-executive="<%=f.getExecutiveSeats()%>">
          <td><%= f.getFlightId() %></td>
          <td><%= f.getFlightName() %></td>
          <td><%= f.getCarrierId() %></td>
          <td><%= f.getOrigin() %></td>
          <td><%= f.getDestination() %></td>
          <td><%= f.getPrice() %></td>
          <td>
            E: <%= f.getEconomySeats() %><br>
            B: <%= f.getBusinessSeats() %><br>
            X: <%= f.getExecutiveSeats() %>
          </td>
          <td>
            <button class="action-btn edit" title="Edit" onclick="editFlight(this)">
              <i class="fa-solid fa-pen-to-square"></i>
            </button>
            <button class="action-btn delete" title="Delete" onclick="askDelete(this)">
              <i class="fa-solid fa-trash"></i>
            </button>
          </td>
        </tr>
      <%
          }
        } else {
      %>
        <tr><td colspan="8" style="text-align:center;">No flights found.</td></tr>
      <% } %>
      </tbody>
    </table>
  </section>

  <section class="grid">
    <article class="tile">
      <div class="tile-icon flight"><i class="fa-solid fa-plus"></i></div>
      <h3>Add Flight</h3>
      <p>Add new flight details to the system</p>
      <button class="btn" id="addFlightBtn">Add Flight <i class="fa-solid fa-arrow-right"></i></button>
    </article>

    <article class="tile">
      <div class="tile-icon bulk"><i class="fa-solid fa-file-import"></i></div>
      <h3>Add Bulk Flights</h3>
      <p>Upload CSV / Excel with multiple flights</p>
      <button class="btn" id="addBulkFlightsBtn">Upload Flights <i class="fa-solid fa-arrow-right"></i></button>
    </article>

    <!-- NEW: Flight Schedule tile (no icon color changes) -->
    <article class="tile">
      <div class="tile-icon"><i class="fa-solid fa-calendar-days"></i></div>
      <h3>Flight Schedule</h3>
      <p>View and manage flight schedules</p>
      <a class="btn" href="<%=ctx%>/jsp/flightschedule.jsp">
        Go to Schedule <i class="fa-solid fa-arrow-right"></i>
      </a>
    </article>
  </section>
</main>

<!-- Add/Edit Flight Modal -->
<div class="modal" id="addFlightModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2 id="modalTitle"><i class="fa-solid fa-plus"></i> Add New Flight</h2>

    <!-- Error box -->
    <div id="error"></div>

    <form id="addFlightForm" action="<%=ctx%>/admin/flight/save" method="post">
      <input type="hidden" name="flightId" id="flightId">
      <div class="form-row">
        <div class="input-group"><label for="flightName">Flight Name</label>
          <input type="text" id="flightName" name="flightName" required></div>

        <div class="input-group"><label for="carrierId">Carrier</label>
          <select id="carrierId" name="carrierId" required>
            <option value="">-- Select Carrier --</option>
            <% for (Carrier c : carrierOptions) { %>
              <option value="<%=c.getCarrierId()%>"><%=c.getCarrierId()%> - <%=c.getCarrierName()%></option>
            <% } %>
          </select>
        </div>
      </div>

      <div class="form-row">
        <div class="input-group"><label for="origin">Origin</label>
          <input type="text" id="origin" name="origin" required></div>
        <div class="input-group"><label for="destination">Destination</label>
          <input type="text" id="destination" name="destination" required></div>
      </div>

      <div class="form-row">
        <div class="input-group"><label for="price">Price (₹)</label>
          <input type="number" id="price" name="price" min="0" step="0.01" required></div>
      </div>

      <div class="form-row">
        <div class="input-group"><label for="economySeats">Economy Seats</label>
          <input type="number" id="economySeats" name="economySeats" min="0" required></div>
        <div class="input-group"><label for="businessSeats">Business Seats</label>
          <input type="number" id="businessSeats" name="businessSeats" min="0" required></div>
        <div class="input-group"><label for="executiveSeats">Executive Seats</label>
          <input type="number" id="executiveSeats" name="executiveSeats" min="0" required></div>
      </div>

      <div class="form-actions">
        <button type="submit" class="btn" id="saveBtn">Save Flight</button>
        <button type="button" class="btn outline" id="cancelAddFlight">Cancel</button>
      </div>
    </form>
  </div>
</div>

<!-- Bulk Modal -->
<div class="modal" id="addBulkFlightsModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2><i class="fa-solid fa-file-import"></i> Add Bulk Flights</h2>
    <form id="addBulkFlightsForm" action="<%=ctx%>/admin/flight/bulk" method="post" enctype="multipart/form-data">
      <div class="input-group">
        <label for="bulkFlightsFile">Upload CSV or Excel</label>
        <input type="file" id="bulkFlightsFile" name="bulkFlightsFile" accept=".csv,.xlsx,.xls" required>
        <p class="file-requirements">
          Header: FlightName,CarrierId,Origin,Destination,Price,EconomySeats,BusinessSeats,ExecutiveSeats
        </p>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn">Upload Flights</button>
        <button type="button" class="btn outline" id="cancelBulkFlights">Cancel</button>
      </div>
    </form>
  </div>
</div>

<!-- Delete Confirm Modal -->
<div class="modal" id="deleteModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2><i class="fa-solid fa-triangle-exclamation"></i> Confirm Delete</h2>
    <p id="deleteText" style="margin:10px 0 16px;"></p>
    <form id="deleteForm" action="<%=ctx%>/admin/flight/delete" method="post">
      <input type="hidden" name="flightId" id="deleteFlightId">
      <div class="form-actions">
        <button type="submit" class="btn danger">Yes, Delete</button>
        <button type="button" class="btn danger outline" id="cancelDelete">No</button>
      </div>
    </form>
  </div>
</div>

<script>
  <% if (flash != null) { %>
    (function(){ const t=document.createElement('div'); t.className='toast'; t.textContent='<%=flash.replace("'", "\\'")%>'; document.body.appendChild(t); setTimeout(()=>t.remove(),2500); })();
  <% } %>
</script>

<script src="<%=ctx%>/js/flight.js"></script>
</body>
</html>
