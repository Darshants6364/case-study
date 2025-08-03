<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%
  com.airlinems.model.User p = (com.airlinems.model.User) request.getAttribute("profile");
  if (p == null) { p = (com.airlinems.model.User) session.getAttribute("user"); }
  request.setAttribute("p", p);

  Boolean flashShow = (Boolean) session.getAttribute("flash_showToast");
  String  flashText = (String)  session.getAttribute("flash_toastText");
  String  flashMsg  = (String)  session.getAttribute("flash_msg");
%>
<!DOCTYPE html>
<html>
<head>
  <title>My Profile</title>
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
  <link rel="stylesheet" type="text/css" href="<%=request.getContextPath()%>/css/profile.css">
  <style>
    #error-message {
      color:#b91c1c; background:#fee2e2; border:1px solid #fecaca;
      padding:10px 12px; border-radius:6px; margin-bottom:12px; font-size:14px; display:none;
    }
    #editForm { display:none; }
    .edit-form .form-grid { display:grid; grid-template-columns:180px 1fr; gap:10px; }
    .edit-form input[type="text"], .edit-form input[type="email"], .edit-form input[type="date"], .edit-form input[type="password"] {
      width:100%; padding:8px 10px; border:1px solid #d1d5db; border-radius:6px; font-size:14px; box-sizing:border-box;
    }
    .edit-form input:disabled { background:#f3f4f6; color:#6b7280; }
    .toast {
      position:fixed; top:20px; right:20px; z-index:9999;
      background:#0ea5a5; color:#fff; padding:10px 14px;
      border-radius:8px; box-shadow:0 6px 18px rgba(0,0,0,.25);
      opacity:0; transform:translateY(-10px);
      transition:opacity .3s ease, transform .3s ease;
    }
    .toast.show { opacity:1; transform:translateY(0); }
  </style>
</head>
<body>

  <!-- Toast (shown if flash is set by servlet) -->
  <div id="toast" class="toast"><%= flashText != null ? flashText : "" %></div>

  <div class="page-wrap">
    <div class="card">
      <div class="card-header">
        <h2><i class="fa-solid fa-id-card-clip"></i> My Profile</h2>
        <div style="display:flex; gap:8px;">
          <button class="copy-btn" onclick="copyUserId()" title="Copy User ID"><i class="fa-regular fa-copy"></i></button>
          <button class="btn" id="editBtn" type="button" onclick="enterEdit()"><i class="fa-solid fa-pen"></i> Edit</button>
        </div>
      </div>

      <!-- VIEW MODE -->
      <div id="viewMode">
        <div class="row"><div class="label">User ID</div><div class="value" id="uid">${p.userId}</div></div>
        <div class="row"><div class="label">User Name</div><div class="value">${p.userName}</div></div>
        <div class="row"><div class="label">Email</div><div class="value">${p.emailId}</div></div>
        <div class="row"><div class="label">Role</div><div class="value">${p.role}</div></div>
        <div class="row"><div class="label">Customer Category</div><div class="value">${p.customerCategory}</div></div>
        <div class="row"><div class="label">Phone</div><div class="value">${p.phone != null ? p.phone : '-'}</div></div>
        <div class="row"><div class="label">Address 1</div><div class="value">${p.address1}</div></div>
        <div class="row"><div class="label">DOB</div><div class="value">${p.dob}</div></div>
      </div>

      <!-- EDIT MODE -->
      <div id="error-message"<%= (flashMsg != null ? " style='display:block;'" : "") %>>
        <%= flashMsg != null ? flashMsg : "" %>
      </div>

      <form id="editForm" class="edit-form"
            action="<%=request.getContextPath()%>/customer/profile/update"
            method="post"
            onsubmit="return validateProfileForm()">
        <input type="hidden" name="userId" value="${p.userId}">

        <!-- Preserve fields not displayed via hidden inputs -->
        <input type="hidden" name="address2" value="${p.address2}">
        <input type="hidden" name="city"     value="${p.city}">
        <input type="hidden" name="state"    value="${p.state}">
        <input type="hidden" name="country"  value="${p.country}">
        <input type="hidden" name="zipCode"  value="${p.zipCode}">

        <div class="form-grid">
          <div class="label">User ID</div>
          <div><input type="text" value="${p.userId}" disabled></div>

          <div class="label">Email</div>
          <div><input type="email" value="${p.emailId}" disabled></div>

          <div class="label">User Name</div>
          <div><input type="text" name="userName" id="userName" value="${p.userName}" maxlength="100" required></div>

          <div class="label">Phone</div>
          <div><input type="text" name="phone" id="phone" value="${p.phone}" maxlength="10" placeholder="10 digits starting 6-9"></div>

          <div class="label">Address 1</div>
          <div><input type="text" name="address1" id="address1" value="${p.address1}" maxlength="200" required></div>

          <div class="label">New Password</div>
          <div><input type="password" name="newPassword" id="newPassword" minlength="6" maxlength="64" placeholder="Leave blank to keep current password"></div>

          <div class="label">Confirm Password</div>
          <div>
            <!-- IMPORTANT: added name="confirmPassword" -->
            <input type="password" name="confirmPassword" id="confirmPassword" maxlength="64" placeholder="Re-enter new password">
          </div>

          <div class="label">DOB</div>
          <div><input type="date" name="dob" id="dob" value="${p.dob}"></div>
        </div>

        <div class="actions" style="margin-top:16px;">
          <button type="button" class="btn outline" onclick="cancelEdit()"><i class="fa-solid fa-xmark"></i> Cancel</button>
          <button type="submit" class="btn"><i class="fa-solid fa-floppy-disk"></i> Save</button>
        </div>
      </form>

      <div class="actions">
        <a class="btn" href="<%=request.getContextPath()%>/jsp/customerHome.jsp"><i class="fa-solid fa-house"></i> Home</a>
        <a class="btn outline" href="<%=request.getContextPath()%>/auth/logout"><i class="fa-solid fa-right-from-bracket"></i> Logout</a>
      </div>
    </div>
  </div>

  <script>
    // Toast on load if flash set
    (function () {
      var shouldShow = "<%= String.valueOf(flashShow) %>" === "true";
      var el = document.getElementById('toast');
      if (shouldShow && el) {
        el.classList.add('show');
        setTimeout(function(){ el.classList.remove('show'); }, 3500);
      }
    })();
  </script>
<%
  // clear flash after render
  session.removeAttribute("flash_showToast");
  session.removeAttribute("flash_toastText");
  session.removeAttribute("flash_msg");
%>

  <script>
    function enterEdit() {
      document.getElementById('viewMode').style.display = 'none';
      document.getElementById('editForm').style.display = 'block';
    }
    function cancelEdit() {
      document.getElementById('editForm').reset();
      document.getElementById('editForm').style.display = 'none';
      document.getElementById('viewMode').style.display = 'block';
      var e = document.getElementById('error-message'); if (e) { e.style.display='none'; e.innerHTML=''; }
    }

    function toast(msg) {
      var t = document.createElement('div');
      t.textContent = msg;
      t.className = 'toast show';
      document.body.appendChild(t);
      setTimeout(function(){ t.remove(); }, 2500);
    }

    function copyUserId() {
      var el = document.getElementById('uid'); if (!el) return;
      var txt = (el.textContent || el.innerText || '').trim(); if (!txt) return;
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(txt).then(function(){ toast('User ID copied'); }, function(){ toast('Copy failed'); });
      } else {
        var ta = document.createElement('textarea'); ta.value = txt; document.body.appendChild(ta); ta.select();
        try { document.execCommand('copy'); toast('User ID copied'); } catch(e){ toast('Copy failed'); }
        ta.remove();
      }
    }

    function validateProfileForm() {
      var errorDiv = document.getElementById("error-message");
      var showError = function(msg){ errorDiv.style.display='block'; errorDiv.innerHTML = msg; };

      if (errorDiv) { errorDiv.style.display = 'none'; errorDiv.innerHTML = ""; }

      var userName = (document.getElementById("userName")||{}).value || "";
      var address1 = (document.getElementById("address1")||{}).value || "";
      var phone    = (document.getElementById("phone")||{}).value || "";
      var dobStr   = (document.getElementById("dob")||{}).value || "";
      var newPwd   = (document.getElementById("newPassword")||{}).value || "";
      var confPwd  = (document.getElementById("confirmPassword")||{}).value || "";

      userName = userName.trim(); address1 = address1.trim(); phone = phone.trim(); dobStr = dobStr.trim();
      newPwd = newPwd.trim(); confPwd = confPwd.trim();

      var nameRegex    = /^[A-Za-z ]{1,50}$/;
      var contactRegex = /^[6-9][0-9]{9}$/;

      if (newPwd) {
        if (newPwd.length < 6) { showError("Password must be at least 6 characters."); return false; }
        if (newPwd !== confPwd) { showError("Password and Confirm Password do not match."); return false; }
      }

      if (!nameRegex.test(userName)) { showError("User Name must contain only letters/spaces and be up to 50 characters."); return false; }
      if (address1.length === 0) { showError("Address 1 is required."); return false; }
      if (address1.length > 200) { showError("Address 1 must not exceed 200 characters."); return false; }

      if (phone) {
        if (!contactRegex.test(phone)) { showError("Phone must be 10 digits starting with 6/7/8/9."); return false; }
        if (new Set(phone).size === 1) { showError("Phone cannot be all the same digit."); return false; }
      }

      if (dobStr) {
        var dob = new Date(dobStr);
        if (isNaN(dob.getTime())) { showError("Invalid Date of Birth."); return false; }
        var minDob = new Date("1924-01-01");
        var today = new Date();
        var eighteen = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate());
        if (dob < minDob) { showError("DOB must be after Jan 1, 1924."); return false; }
        if (dob > eighteen) { showError("You must be at least 18 years old."); return false; }
      }
      return true;
    }
  </script>
</body>
</html>
