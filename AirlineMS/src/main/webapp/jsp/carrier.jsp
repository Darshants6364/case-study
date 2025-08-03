<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%@ page import="java.util.List" %>
<%@ page import="com.airlinems.model.Carrier" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.Comparator" %>

<%
  String ctx = request.getContextPath();
  com.airlinems.model.User admin = (com.airlinems.model.User) session.getAttribute("user");
  if (admin == null || admin.getRole() == null || !admin.getRole().equalsIgnoreCase("Admin")) {
      response.sendRedirect(ctx + "/jsp/login.jsp"); return;
  }
  @SuppressWarnings("unchecked")
  List<Carrier> carriers = (List<Carrier>) request.getAttribute("carriers");
  if (carriers == null) { response.sendRedirect(ctx + "/admin/carrier"); return; }

  String flash = (String) session.getAttribute("flash_success");
  if (flash != null) { session.removeAttribute("flash_success"); }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Carrier Management</title>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
  <link rel="stylesheet" href="<%=ctx%>/css/carrier.css">
  <style>
    /* small additions for action buttons + toast */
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
    <i class="fa-solid fa-plane-up"></i>
    <span>Carrier Management</span>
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
    <h2><i class="fa-solid fa-plane-departure"></i> All Carriers</h2>
    <table class="data-table">
      <thead>
      <tr>
        <th>ID</th><th>Name</th><th>30d%</th><th>60d%</th><th>90d%</th>
        <th>Bulk%</th><th>Refund2%</th><th>Refund10%</th><th>Refund20%</th>
        <th>Silver%</th><th>Gold%</th><th>Platinum%</th><th>Action</th>
      </tr>
      </thead>
      <tbody id="carriersTableBody">
      <%
        if (!carriers.isEmpty()) {
        	
        	Collections.sort(carriers, new Comparator<Carrier>() {
        	      public int compare(Carrier c1, Carrier c2) {
        	        return Integer.compare(c1.getCarrierId(), c2.getCarrierId());
        	      }
        	    });
        	
          for (Carrier c : carriers) {
      %>
        <tr
          data-id="<%=c.getCarrierId()%>"
          data-name="<%=c.getCarrierName()%>"
          data-disc30="<%=c.getDisc30()%>"
          data-disc60="<%=c.getDisc60()%>"
          data-disc90="<%=c.getDisc90()%>"
          data-bulk="<%=c.getBulkDiscount()%>"
          data-ref2="<%=c.getRefund2()%>"
          data-ref10="<%=c.getRefund10()%>"
          data-ref20="<%=c.getRefund20()%>"
          data-silver="<%=c.getSilverDisc()%>"
          data-gold="<%=c.getGoldDisc()%>"
          data-platinum="<%=c.getPlatinumDisc()%>">
          <td><%= c.getCarrierId() %></td>
          <td><%= c.getCarrierName() %></td>
          <td><%= c.getDisc30() %></td>
          <td><%= c.getDisc60() %></td>
          <td><%= c.getDisc90() %></td>
          <td><%= c.getBulkDiscount() %></td>
          <td><%= c.getRefund2() %></td>
          <td><%= c.getRefund10() %></td>
          <td><%= c.getRefund20() %></td>
          <td><%= c.getSilverDisc() %></td>
          <td><%= c.getGoldDisc() %></td>
          <td><%= c.getPlatinumDisc() %></td>
          <td>
            <button class="action-btn edit" title="Edit" onclick="editCarrier(this)">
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
        <tr><td colspan="13" style="text-align:center;">No carriers found.</td></tr>
      <% } %>
      </tbody>
    </table>
  </section>

  <section class="grid">
    <article class="tile">
      <div class="tile-icon carrier"><i class="fa-solid fa-plus"></i></div>
      <h3>Add Carrier</h3>
      <p>Add new airline carrier details to the system</p>
      <button class="btn" id="addCarrierBtn">Add Carrier <i class="fa-solid fa-arrow-right"></i></button>
    </article>

    <article class="tile">
      <div class="tile-icon bulk"><i class="fa-solid fa-file-import"></i></div>
      <h3>Add Bulk Carriers</h3>
      <p>Upload CSV / Excel with multiple carriers</p>
      <button class="btn" id="addBulkCarriersBtn">Upload Carriers <i class="fa-solid fa-arrow-right"></i></button>
    </article>
  </section>
</main>

<!-- Add/Edit Carrier Modal -->
<div class="modal" id="addCarrierModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2 id="modalTitle"><i class="fa-solid fa-plus"></i> Add New Carrier</h2>
    <form id="addCarrierForm" action="<%=ctx%>/admin/carrier/save" method="post">
      <input type="hidden" name="carrierId" id="carrierId">
      <div class="form-row">
        <div class="input-group"><label for="carrierName">Carrier Name</label>
          <input type="text" id="carrierName" name="carrierName" required></div>
      </div>
      <div class="form-row">
        <div class="input-group"><label>30 Days %</label><input type="number" name="discount30Days" id="discount30Days" min="0" max="100" value="2" required></div>
        <div class="input-group"><label>60 Days %</label><input type="number" name="discount60Days" id="discount60Days" min="0" max="100" value="3" required></div>
      </div>
      <div class="form-row">
        <div class="input-group"><label>90 Days %</label><input type="number" name="discount90Days" id="discount90Days" min="0" max="100" value="5" required></div>
        <div class="input-group"><label>Bulk Booking %</label><input type="number" name="bulkDiscount" id="bulkDiscount" min="0" max="100" value="2" required></div>
      </div>
      <div class="form-row">
        <div class="input-group"><label>Refund 2d %</label><input type="number" name="refund2Days" id="refund2Days" min="0" max="100" value="40" required></div>
        <div class="input-group"><label>Refund 10d %</label><input type="number" name="refund10Days" id="refund10Days" min="0" max="100" value="70" required></div>
      </div>
      <div class="form-row">
        <div class="input-group"><label>Refund 20+d %</label><input type="number" name="refund20Days" id="refund20Days" min="0" max="100" value="95" required></div>
      </div>
      <div class="form-row">
        <div class="input-group"><label>Silver %</label><input type="number" name="silverDiscount" id="silverDiscount" min="0" max="100" value="1" required></div>
        <div class="input-group"><label>Gold %</label><input type="number" name="goldDiscount" id="goldDiscount" min="0" max="100" value="2" required></div>
        <div class="input-group"><label>Platinum %</label><input type="number" name="platinumDiscount" id="platinumDiscount" min="0" max="100" value="4" required></div>
      </div>
      <div class="form-actions">
        <button type="submit" class="btn" id="saveBtn">Save Carrier</button>
        <button type="button" class="btn outline" id="cancelAddCarrier">Cancel</button>
      </div>
    </form>
  </div>
</div>

<!-- Bulk Modal -->
<div class="modal" id="addBulkCarriersModal">
  <div class="modal-content">
    <span class="close">&times;</span>
    <h2><i class="fa-solid fa-file-import"></i> Add Bulk Carriers</h2>
    <form id="addBulkCarriersForm" action="<%=ctx%>/admin/carrier/bulk" method="post" enctype="multipart/form-data">
      <div class="input-group">
        <label for="bulkCarriersFile">Upload CSV or Excel</label>
        <input type="file" id="bulkCarriersFile" name="bulkCarriersFile" accept=".csv,.xlsx,.xls" required>
        
        <!--<p class="file-requirements">Header: CarrierName,discount30Days,discount60Days,discount90Days,bulkDiscount,refund2Days,refund10Days,refund20Days,silverDiscount,goldDiscount,platinumDiscount</p>-->
      
      </div>
      <div class="form-actions">
        <button type="submit" class="btn">Upload Carriers</button>
        <button type="button" class="btn outline" id="cancelBulkCarriers">Cancel</button>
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
    <form id="deleteForm" action="<%=ctx%>/admin/carrier/delete" method="post">
      <input type="hidden" name="carrierId" id="deleteCarrierId">
      <div class="form-actions">
        <button type="submit" class="btn danger">Yes, Delete</button>
        <button type="button" class="btn danger outline" id="cancelDelete">No</button>
      </div>
    </form>
  </div>
</div>

<script>
  // Toast after operations
  <% if (flash != null) { %>
    (function(){ const t = document.createElement('div'); t.className='toast'; t.textContent='<%=flash.replace("'", "\\'")%>'; document.body.appendChild(t); setTimeout(()=>t.remove(), 2500); })();
  <% } %>
</script>

<script src="<%=ctx%>/js/carrier.js"></script>
</body>
</html>
