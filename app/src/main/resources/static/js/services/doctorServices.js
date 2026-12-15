// doctorServices.js
import { API_BASE_URL } from "../config/config.js";

const DOCTOR_API = API_BASE_URL + '/doctor';


// Fetch the list of all doctors
export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API);
    const data = await response.json();
    return data.doctors || [];
  } catch (error) {
    console.error("Error :: getDoctors :: ", error);
    return [];
  }
}


// Delete a doctor by ID (admin only, requires token)
export async function deleteDoctor(id, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${id}/${token}`, {
      method: "DELETE"
    });
    const data = await response.json();
    return {
      success: response.ok,
      message: data.message || (response.ok ? "Doctor deleted" : "Failed to delete doctor")
    };
  } catch (error) {
    console.error("Error :: deleteDoctor :: ", error);
    return { success: false, message: "Network error. Could not delete doctor." };
  }
}


// Create a new doctor (admin only, requires token)
export async function saveDoctor(doctor, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${token}`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(doctor)
    });
    const data = await response.json();
    return {
      success: response.ok,
      message: data.message || (response.ok ? "Doctor saved" : "Failed to save doctor")
    };
  } catch (error) {
    console.error("Error :: saveDoctor :: ", error);
    return { success: false, message: "Network error. Could not save doctor." };
  }
}


// Filter doctors by name, available time (AM/PM) and specialty.
// Empty filters are sent as "null", which the backend treats as "no filter".
export async function filterDoctors(name, time, specialty) {
  try {
    const response = await fetch(`${DOCTOR_API}/filter/${name}/${time}/${specialty}`, {
      method: "GET",
      headers: {
        "Content-Type": "application/json"
      }
    });

    if (response.ok) {
      const data = await response.json();
      return data;
    } else {
      console.error("Failed to filter doctors:", response.statusText);
      return { doctors: [] };
    }
  } catch (error) {
    console.error("Error :: filterDoctors :: ", error);
    alert("Something went wrong while filtering doctors!");
    return { doctors: [] };
  }
}
