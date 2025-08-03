
function validateForm() {
  // Select elements by their IDs
  const fname = document.getElementById("fname").value.trim();
  const lname = document.getElementById("lname").value.trim();
  const dobStr = document.getElementById("dob").value.trim();
  const email = document.getElementById("email").value.trim();
  const address = document.getElementById("address").value.trim();
  const contact = document.getElementById("contact").value.trim();
  
  // The div to show error messages
  const errorDiv = document.getElementById("error-message");

  // Clear previous errors
  errorDiv.innerHTML = "";

  const nameRegex = /^[A-Za-z ]{1,50}$/;
  const emailRegex = /^[^\s@]+@[^\s@]+\.(com|in)$/i;
  const contactRegex = /^[6-9][0-9]{9}$/;

  // --- Name Validation ---
  if (!nameRegex.test(fname)) {
    errorDiv.innerHTML = "First name must contain only letters and be up to 50 characters.";
    return false;
  }
  if (!nameRegex.test(lname)) {
    errorDiv.innerHTML = "Last name must contain only letters and be up to 50 characters.";
    return false;
  }

  // --- DOB Validation ---
  if (!dobStr) {
    errorDiv.innerHTML = "Please enter your Date of Birth.";
    return false;
  }

  const dob = new Date(dobStr);
  if (isNaN(dob.getTime())) {
    errorDiv.innerHTML = "Invalid Date of Birth.";
    return false;
  }

  const minDob = new Date("1924-01-01");
  if (dob < minDob) {
    errorDiv.innerHTML = "Date of birth must be after January 1, 1924.";
    return false;
  }

  const today = new Date();
  const eighteenYearsAgo = new Date();
  eighteenYearsAgo.setFullYear(today.getFullYear() - 18);

  if (dob > eighteenYearsAgo) {
    errorDiv.innerHTML = "You must be at least 18 years old to register.";
    return false;
  }

  // --- Email Validation ---
  if (!emailRegex.test(email)) {
    errorDiv.innerHTML = "Email must be a valid address and end with .com or .in";
    return false;
  }

  // --- Address Validation ---
  if (address.length > 100) {
    errorDiv.innerHTML = "Address cannot exceed 100 characters.";
    return false;
  }
  
  if (address.length === 0) {
    errorDiv.innerHTML = "Address is required.";
    return false;
  }

  // --- Contact Number Validation ---
  if (!contactRegex.test(contact)) {
     errorDiv.innerHTML = "Contact number must be 10 digits and start with 6, 7, 8, or 9.";
     return false;
  }
  
  // *** NEW VALIDATION ADDED HERE ***
  // Check if all digits in the contact number are the same
  if (new Set(contact.split('')).size === 1) {
    errorDiv.innerHTML = "Contact number cannot be a sequence of the same digit.";
    return false;
  }

  // If all validations pass, allow form submission
  return true; 
}
