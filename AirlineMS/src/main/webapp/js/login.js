
function validateLoginForm() {
    const userId = document.forms[0]["userId"].value.trim();
    const password = document.forms[0]["password"].value.trim();

    if (userId === "" || password === "") {
        alert("Both fields are required.");
        return false;
    }

    // Allow only email or numeric Passenger ID
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const numericRegex = /^[0-9]+$/;

    if (!emailRegex.test(userId) && !numericRegex.test(userId)) {
        alert("Enter a valid Email ID or Passenger ID.");
        return false;
    }

    return true;
}
function togglePassword() {
    const passwordField = document.getElementById("password");
    const toggleIcon = document.getElementById("togglePassword");
    const isPassword = passwordField.type === "password";

    passwordField.type = isPassword ? "text" : "password";
    toggleIcon.classList.toggle("fa-eye");
    toggleIcon.classList.toggle("fa-eye-slash");
}