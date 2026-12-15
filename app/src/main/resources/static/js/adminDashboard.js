// adminDashboard.js – manage doctors (list, filter, add)
import { openModal } from "./components/modals.js";
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";
import { createDoctorCard } from "./components/doctorCard.js";

// Make openModal available to inline handlers (e.g. the header's "Add Doctor" button)
window.openModal = openModal;


// Open the "Add Doctor" modal when the header button is clicked
const addDocBtn = document.getElementById('addDocBtn');
if (addDocBtn) {
  addDocBtn.addEventListener('click', () => openModal('addDoctor'));
}


// Load all doctors when the page is ready
document.addEventListener('DOMContentLoaded', () => {
  loadDoctorCards();
});


// Fetch all doctors and display them as cards
async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);
  } catch (error) {
    console.error("Failed to load doctors:", error);
  }
}


// Re-filter whenever the search text or a dropdown changes
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);


// Filter doctors by name, time (AM/PM) and specialty
async function filterDoctorsOnChange() {
  try {
    const searchValue = document.getElementById("searchBar").value.trim();
    const timeValue = document.getElementById("filterTime").value;
    const specialtyValue = document.getElementById("filterSpecialty").value;

    // Empty values become null so the backend ignores that filter
    const name = searchValue.length > 0 ? searchValue : null;
    const time = timeValue.length > 0 ? timeValue : null;
    const specialty = specialtyValue.length > 0 ? specialtyValue : null;

    const response = await filterDoctors(name, time, specialty);
    const doctors = response.doctors || [];

    if (doctors.length > 0) {
      renderDoctorCards(doctors);
    } else {
      document.getElementById("content").innerHTML =
        "<p class='noRecord'>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    console.error("Failed to filter doctors:", error);
    alert("❌ An error occurred while filtering doctors.");
  }
}


// Helper: render a list of doctors into the content area
function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";

  if (!doctors || doctors.length === 0) {
    contentDiv.innerHTML = "<p class='noRecord'>No doctors found.</p>";
    return;
  }

  doctors.forEach(doctor => {
    contentDiv.appendChild(createDoctorCard(doctor));
  });
}


// Collect the modal form data and save a new doctor
window.adminAddDoctor = async function () {
  const name = document.getElementById('doctorName').value.trim();
  const specialty = document.getElementById('specialization').value;
  const email = document.getElementById('doctorEmail').value.trim();
  const password = document.getElementById('doctorPassword').value;
  const phone = document.getElementById('doctorPhone').value.trim();
  const availableTimes = Array.from(
    document.querySelectorAll('input[name="availability"]:checked')
  ).map(cb => cb.value);

  if (!name || !specialty || !email || !password || !phone) {
    alert("Please fill in all the fields.");
    return;
  }

  const token = localStorage.getItem('token');
  if (!token) {
    alert("Session expired. Please log in again.");
    return;
  }

  const doctor = { name, specialty, email, password, phone, availableTimes };

  const { success, message } = await saveDoctor(doctor, token);

  if (success) {
    alert(message || "Doctor added successfully!");
    document.getElementById('modal').style.display = 'none';
    window.location.reload();
  } else {
    alert("Error: " + message);
  }
};
