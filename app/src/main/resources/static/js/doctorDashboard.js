// doctorDashboard.js – view and filter the logged-in doctor's appointments
import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";


const tableBody = document.getElementById("patientTableBody");
let selectedDate = new Date().toISOString().split("T")[0]; // YYYY-MM-DD
const token = localStorage.getItem("token");
let patientName = null;


// Search by patient name
document.getElementById("searchBar").addEventListener("input", (e) => {
  const value = e.target.value.trim();
  patientName = value !== "" ? value : "null"; // backend expects "null" for no filter
  loadAppointments();
});


// "Today" button resets the filter to today's date
document.getElementById("todayButton").addEventListener("click", () => {
  selectedDate = new Date().toISOString().split("T")[0];
  document.getElementById("datePicker").value = selectedDate;
  loadAppointments();
});


// Date picker filters by a specific date
document.getElementById("datePicker").addEventListener("change", (e) => {
  selectedDate = e.target.value;
  loadAppointments();
});


// Fetch and display appointments for the selected date and optional patient name
async function loadAppointments() {
  try {
    const response = await getAllAppointments(selectedDate, patientName, token);
    const appointments = response.appointments || [];

    tableBody.innerHTML = "";

    if (appointments.length === 0) {
      tableBody.innerHTML =
        `<tr><td colspan="5" class="noPatientRecord">No Appointments found for today.</td></tr>`;
      return;
    }

    appointments.forEach(appointment => {
      // Works with either a nested patient object or flat DTO fields
      const p = appointment.patient || {};
      const patient = {
        id: p.id ?? appointment.patientId,
        name: p.name ?? appointment.patientName,
        phone: p.phone ?? appointment.patientPhone,
        email: p.email ?? appointment.patientEmail
      };
      const doctorId = appointment.doctor?.id ?? appointment.doctorId;

      const row = createPatientRow(patient, appointment.id, doctorId);
      tableBody.appendChild(row);
    });
  } catch (error) {
    console.error("Error loading appointments:", error);
    tableBody.innerHTML =
      `<tr><td colspan="5" class="noPatientRecord">Error loading appointments. Try again later.</td></tr>`;
  }
}


// Initial load
document.addEventListener("DOMContentLoaded", () => {
  document.getElementById("datePicker").value = selectedDate;
  if (typeof renderContent === "function") renderContent();
  loadAppointments();
});
