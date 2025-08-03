(function () {
  function toast(msg) {
    const t = document.createElement('div');
    t.textContent = msg;
    t.style.position = 'fixed';
    t.style.bottom = '20px';
    t.style.right = '20px';
    t.style.background = '#0ea5a5';
    t.style.color = '#fff';
    t.style.padding = '10px 14px';
    t.style.borderRadius = '8px';
    t.style.boxShadow = '0 6px 18px rgba(0,0,0,.25)';
    t.style.zIndex = '9999';
    document.body.appendChild(t);
    setTimeout(() => t.remove(), 2500);
  }

  window.copyUserId = function () {
    const el = document.getElementById('uid');
    if (!el) return;
    const txt = el.textContent || el.innerText;
    navigator.clipboard?.writeText(txt).then(
      () => toast('User ID copied'),
      () => toast('Copy failed')
    );
  };
})();

// --- existing helpers (keep) ---
(function () {
  function toast(msg) {
    const t = document.createElement('div');
    t.textContent = msg;
    t.style.position = 'fixed';
    t.style.bottom = '20px';
    t.style.right = '20px';
    t.style.background = '#0ea5a5';
    t.style.color = '#fff';
    t.style.padding = '10px 14px';
    t.style.borderRadius = '8px';
    t.style.boxShadow = '0 6px 18px rgba(0,0,0,.25)';
    t.style.zIndex = '9999';
    document.body.appendChild(t);
    setTimeout(() => t.remove(), 2500);
  }

  window.copyUserId = function () {
    const el = document.getElementById('uid');
    if (!el) return;
    const txt = (el.textContent || el.innerText || '').trim();
    if (!txt) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(txt).then(() => toast('User ID copied'), () => toast('Copy failed'));
    } else {
      // fallback
      const ta = document.createElement('textarea');
      ta.value = txt; document.body.appendChild(ta); ta.select();
      try { document.execCommand('copy'); toast('User ID copied'); } catch(e){ toast('Copy failed'); }
      ta.remove();
    }
  };
})();

// --- NEW: profile form validation (aligned with your signup rules) ---
function validateProfileForm() {
  const errorDiv = document.getElementById("error-message");
  const showError = (msg) => { if (errorDiv) { errorDiv.style.display = 'block'; errorDiv.innerHTML = msg; } };

  // Clear previous errors
  if (errorDiv) { errorDiv.style.display = 'none'; errorDiv.innerHTML = ""; }

  // Get values
  const userName = (document.getElementById("userName")?.value || "").trim();
  const address1 = (document.getElementById("address1")?.value || "").trim();
  const address2 = (document.getElementById("address2")?.value || "").trim();
  const phone    = (document.getElementById("phone")?.value || "").trim();
  const city     = (document.getElementById("city")?.value || "").trim();
  const state    = (document.getElementById("state")?.value || "").trim();
  const country  = (document.getElementById("country")?.value || "").trim();
  const zipCode  = (document.getElementById("zipCode")?.value || "").trim();
  const dobStr   = (document.getElementById("dob")?.value || "").trim();

  // Regexes (same spirit as signup)
  const nameRegex    = /^[A-Za-z ]{1,50}$/;         // letters & spaces only, up to 50
  const contactRegex = /^[6-9][0-9]{9}$/;           // 10 digits starting 6-9
  const cityRegex    = /^[A-Za-z ]{1,100}$/;        // letters & spaces for city/state/country
  const zipRegex     = /^[0-9]{1,10}$/;             // up to 10 digits

  // --- User Name (like first/last name rule) ---
  if (!nameRegex.test(userName)) {
    showError("User Name must contain only letters/spaces and be up to 50 characters.");
    return false;
  }

  // --- Address 1 required, <= 200 ---
  if (address1.length === 0) {
    showError("Address 1 is required.");
    return false;
  }
  if (address1.length > 200) {
    showError("Address 1 cannot exceed 200 characters.");
    return false;
  }

  // --- Address 2 optional, <= 200 ---
  if (address2.length > 200) {
    showError("Address 2 cannot exceed 200 characters.");
    return false;
  }

  // --- City/State/Country optional, but if provided must be names ---
  if (city && !cityRegex.test(city)) {
    showError("City must contain only letters/spaces and be up to 100 characters.");
    return false;
  }
  if (state && !cityRegex.test(state)) {
    showError("State must contain only letters/spaces and be up to 100 characters.");
    return false;
  }
  if (country && !cityRegex.test(country)) {
    showError("Country must contain only letters/spaces and be up to 100 characters.");
    return false;
  }

  // --- Zip optional numeric up to 10 ---
  if (zipCode && !zipRegex.test(zipCode)) {
    showError("Zip Code must be numeric and up to 10 digits.");
    return false;
  }

  // --- Phone same as signup (10 digits starting 6-9 + not all same digit) ---
  if (phone && !contactRegex.test(phone)) {
    showError("Contact number must be 10 digits and start with 6, 7, 8, or 9.");
    return false;
  }
  if (phone && new Set(phone.split('')).size === 1) {
    showError("Contact number cannot be a sequence of the same digit.");
    return false;
  }

  // --- DOB: optional here. If provided, must be valid, >= 18, and after 1924-01-01 ---
  if (dobStr) {
    const dob = new Date(dobStr);
    if (isNaN(dob.getTime())) {
      showError("Invalid Date of Birth.");
      return false;
    }
    const minDob = new Date("1924-01-01");
    if (dob < minDob) {
      showError("Date of birth must be after January 1, 1924.");
      return false;
    }
    const today = new Date();
    const eighteenYearsAgo = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate());
    if (dob > eighteenYearsAgo) {
      showError("You must be at least 18 years old.");
      return false;
    }
  }

  return true; // allow submit
}
