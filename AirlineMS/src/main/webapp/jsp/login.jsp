<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Sign in</title>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<link rel="stylesheet" type="text/css" href="../css/login.css">
<style>
  /* simple inline styles for the error box */
  #error {
    display: none;
    color: #b91c1c;
    background: #fee2e2;
    border: 1px solid #fecaca;
    padding: 10px 12px;
    border-radius: 6px;
    margin-bottom: 12px;
    font-size: 14px;
  }
</style>
</head>
<body>

<%
  String err = (String) request.getAttribute("error");
%>

<div class="login-box">
  <h2>Login</h2>

  <!-- Error box (visible when server sets request attribute "error") -->
  <div id="error" <% if (err != null && !err.isEmpty()) { %>style="display:block"<% } %>><%= (err != null ? err : "") %></div>

  <form action="<%=request.getContextPath()%>/auth/login" method="post" onsubmit="return validateLoginForm()">
    <div class="input-group">
      <i class="fa fa-user icon-left"></i>
      <input type="text" name="userOrEmail" id="userOrEmail" placeholder="User ID/Email ID" required>
    </div>
    <div class="input-group">
      <i class="fa fa-lock icon-left"></i>
      <input type="password" name="password" id="password" placeholder="Password" required>
      <i class="fa fa-eye icon-right" id="togglePassword" onclick="togglePassword()"></i>
    </div>
    <input type="submit" value="Login">
  </form>

  <p class="register-text">New user? <a href="signup.jsp">Register here</a></p>
</div>

<!-- Custom JS -->
<script src="../js/login.js"></script>
<script>
function validateLoginForm() {
  const userIdEl = document.getElementById("userOrEmail");
  const passwordEl = document.getElementById("password");
  const errorBox = document.getElementById("error");

  const userId = (userIdEl.value || "").trim();
  const password = (passwordEl.value || "").trim();

  // reset error
  if (errorBox) { errorBox.style.display = "none"; errorBox.textContent = ""; }

  if (userId === "" || password === "") {
    showError("Both fields are required.");
    return false;
  }

  // Allow only email or numeric Passenger ID
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const numericRegex = /^[0-9]+$/;

  if (!emailRegex.test(userId) && !numericRegex.test(userId)) {
    showError("Enter a valid Email ID or Passenger ID.");
    return false;
  }

  return true;
}

function showError(msg) {
  const errorBox = document.getElementById("error");
  if (errorBox) {
    errorBox.textContent = msg;
    errorBox.style.display = "block";
  } else {
    alert(msg);
  }
}

function togglePassword() {
  const passwordField = document.getElementById("password");
  const toggleIcon = document.getElementById("togglePassword");
  const isPassword = passwordField.type === "password";

  passwordField.type = isPassword ? "text" : "password";
  toggleIcon.classList.toggle("fa-eye");
  toggleIcon.classList.toggle("fa-eye-slash");
}
</script>

</body>
</html>
