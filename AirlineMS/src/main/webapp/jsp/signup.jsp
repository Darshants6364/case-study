<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Passenger Registration</title>
<link rel="stylesheet" type="text/css" href="../css/signup.css">
<script src="../js/signup.js" defer></script>
</head>
<body>
  <div class="form-container">
        <h2>Register</h2>
        
      
        <div id="error-message" style="color: red; margin-bottom: 15px;"></div>

      <form action="<%=request.getContextPath()%>/auth/signup" method="post" onsubmit="return validateForm()">
            <label>First Name:</label>
          
            <input type="text" id="fname" name="fname" maxlength="50" required>

            <label>Last Name:</label>
           
            <input type="text" id="lname" name="lname" maxlength="50" required>

            <label>DOB:</label>
           
            <input type="date" id="dob" name="dob" required>

            <label>Email ID:</label>
           
            <input type="email" id="email" name="email" required>

            <label>Address:</label>
            
            <textarea id="address" name="address" maxlength="100" rows="3" required></textarea>

            <label>Contact Number:</label>
            
            <input type="text" id="contact" name="contact" maxlength="10" required>

            <div class="btn-group">
                <input type="submit" value="Register">
                <input type="reset" value="Reset">
            </div>
            <p class="login-text">Already have an account? <a href="login.jsp">Login</a></p>
        </form>
    </div>
</body>
</html>