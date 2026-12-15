// header.js – renders a role-aware header

function renderHeader() {
  const headerDiv = document.getElementById("header");
  if (!headerDiv) return;

  const logoHtml = `
    <div class="logo-section">
      <img src="/assets/images/logo/logo.png" alt="Hospital CMS Logo" class="logo-img">
      <span class="logo-title">Hospital CMS</span>
    </div>`;

  // Root / role-selection page: clear the session and show only the logo
  const path = window.location.pathname;
  if (path === "/" || path.endsWith("/index.html")) {
    localStorage.removeItem("userRole");
    localStorage.removeItem("token");
    headerDiv.innerHTML = `<header class="header">${logoHtml}</header>`;
    return;
  }

  const role = localStorage.getItem("userRole");
  const token = localStorage.getItem("token");

  // Protected roles need a token
  if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {
    localStorage.removeItem("userRole");
    alert("Session expired or invalid login. Please log in again.");
    window.location.href = "/";
    return;
  }

  let headerContent = `<header class="header">${logoHtml}<nav>`;

  if (role === "admin") {
    headerContent += `
      <button id="addDocBtn" class="adminBtn">Add Doctor</button>
      <a href="#" onclick="logout()">Logout</a>`;
  } else if (role === "doctor") {
    headerContent += `
      <button class="adminBtn" onclick="selectRole('doctor')">Home</button>
      <a href="#" onclick="logout()">Logout</a>`;
  } else if (role === "patient") {
    headerContent += `
      <button id="patientLogin" class="adminBtn">Login</button>
      <button id="patientSignup" class="adminBtn">Sign Up</button>`;
  } else if (role === "loggedPatient") {
    headerContent += `
      <button id="home" class="adminBtn" onclick="window.location.href='/pages/loggedPatientDashboard.html'">Home</button>
      <button id="patientAppointments" class="adminBtn" onclick="window.location.href='/pages/patientAppointments.html'">Appointments</button>
      <a href="#" onclick="logoutPatient()">Logout</a>`;
  }

  headerContent += `</nav></header>`;

  headerDiv.innerHTML = headerContent;
  attachHeaderButtonListeners();
}


// Login buttons for admin/doctor (when present) open their modals
function attachHeaderButtonListeners() {
  const adminLogin = document.getElementById("adminLogin");
  if (adminLogin) {
    adminLogin.addEventListener("click", () => window.openModal && window.openModal("adminLogin"));
  }
  const doctorLogin = document.getElementById("doctorLogin");
  if (doctorLogin) {
    doctorLogin.addEventListener("click", () => window.openModal && window.openModal("doctorLogin"));
  }
}


// Admin / doctor logout: clear the session and go back to role selection
function logout() {
  localStorage.removeItem("token");
  localStorage.removeItem("userRole");
  window.location.href = "/";
}


// Patient logout: clear the token but stay on the public patient dashboard
function logoutPatient() {
  localStorage.removeItem("token");
  localStorage.setItem("userRole", "patient");
  window.location.href = "/pages/patientDashboard.html";
}


renderHeader();
