<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
  <title>Registration Acknowledgement</title>
  <link rel="stylesheet" type="text/css" href="../css/acknowledgement.css">
</head>
<body>
  <!-- Toast -->
  <div id="toast" class="toast">
    <%= (String) session.getAttribute("flash_toastText") %>
  </div>

  <div class="form-container">
    <h2 style="color: green;">Passenger Registration is successful.</h2>

    <p><strong>Passenger ID:</strong> <%= session.getAttribute("flash_userId") %></p>
    <p><strong>Temporary Password:</strong> <%= session.getAttribute("flash_tempPassword") %></p>

    <p><strong>Name:</strong> <%= session.getAttribute("flash_fname") %> <%= session.getAttribute("flash_lname") %></p>
    <p><strong>DOB:</strong> <%= session.getAttribute("flash_dob") %></p>
    <p><strong>Email:</strong> <%= session.getAttribute("flash_email") %></p>
    <p><strong>Address:</strong> <%= session.getAttribute("flash_address") %></p>
    <p><strong>Contact:</strong> <%= session.getAttribute("flash_contact") %></p>

    <br>
    <form action="login.jsp">
      <input type="submit" value="Go to Login" style="background-color: teal; color: white; padding: 10px 20px; border: none; border-radius: 6px;">
    </form>
  </div>

  <script>
    document.addEventListener('DOMContentLoaded', function () {
      var toast = document.getElementById('toast');
      var shouldShow = '<%= String.valueOf(session.getAttribute("flash_showToast")) %>' === 'true';
      if (toast && shouldShow) {
        toast.classList.add('show');
        setTimeout(function(){ toast.classList.remove('show'); }, 4000);
      }
    });
  </script>

<%
  // ---- clear flash so refresh won't show it again ----
  session.removeAttribute("flash_userId");
  session.removeAttribute("flash_tempPassword");
  session.removeAttribute("flash_fname");
  session.removeAttribute("flash_lname");
  session.removeAttribute("flash_dob");
  session.removeAttribute("flash_email");
  session.removeAttribute("flash_address");
  session.removeAttribute("flash_contact");
  session.removeAttribute("flash_showToast");
  session.removeAttribute("flash_toastText");
%>
</body>
</html>
