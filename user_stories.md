# Smart Clinic Management System – User Stories

## User Story Template

**Title:**
_As a [user role], I want [feature/goal], so that [reason]._

**Acceptance Criteria:**
1. [Criteria 1]
2. [Criteria 2]
3. [Criteria 3]

**Priority:** [High/Medium/Low]
**Story Points:** [Estimated Effort in Points]
**Notes:**
- [Additional information or edge cases]

---

## Admin User Stories

### 1. Admin Login
**Title:**
_As an admin, I want to log into the portal with my username and password, so that I can manage the platform securely._

**Acceptance Criteria:**
1. The admin can enter a username and password on the login page.
2. Valid credentials take the admin to the Admin Dashboard.
3. Invalid credentials show an error message.

**Priority:** High
**Story Points:** 3
**Notes:**
- Secure the session with a token (JWT).

### 2. Admin Logout
**Title:**
_As an admin, I want to log out of the portal, so that I can protect system access._

**Acceptance Criteria:**
1. A logout button is visible on the Admin Dashboard.
2. Clicking it ends the session and removes the stored token.
3. The admin is sent back to the login page.

**Priority:** High
**Story Points:** 1
**Notes:**
- Pressing the browser back button after logout must not reopen the dashboard.

### 3. Add Doctor
**Title:**
_As an admin, I want to add doctors to the portal, so that patients can find and book them._

**Acceptance Criteria:**
1. The admin can open an "Add Doctor" form.
2. The form takes the name, specialty, email, phone, password and available times.
3. Once saved, the new doctor appears in the doctor list.

**Priority:** High
**Story Points:** 3
**Notes:**
- Reject duplicate email addresses.

### 4. Delete Doctor
**Title:**
_As an admin, I want to delete a doctor's profile, so that the list of doctors stays accurate._

**Acceptance Criteria:**
1. Each doctor card has a delete option.
2. The admin must confirm before the profile is deleted.
3. The doctor is removed from the list and the database.

**Priority:** Medium
**Story Points:** 2
**Notes:**
- Decide how to handle the doctor's existing appointments.

### 5. Monthly Appointment Report
**Title:**
_As an admin, I want to run a stored procedure in the MySQL CLI to get the number of appointments per month, so that I can track usage statistics._

**Acceptance Criteria:**
1. A stored procedure returns appointment counts grouped by month.
2. The admin can run it from the MySQL CLI.
3. The results show the month and its count.

**Priority:** Low
**Story Points:** 2
**Notes:**
- Can later be shown on the dashboard.

---

## Patient User Stories

### 6. Browse Doctors Without Login
**Title:**
_As a patient, I want to view a list of doctors without logging in, so that I can explore options before registering._

**Acceptance Criteria:**
1. The doctor list is visible on the public landing page.
2. Each doctor shows their name, specialty and available times.
3. Clicking "Book" asks the patient to log in or sign up.

**Priority:** Medium
**Story Points:** 2
**Notes:**
- No personal data is shown publicly.

### 7. Patient Sign Up
**Title:**
_As a patient, I want to sign up with my email and password, so that I can book appointments._

**Acceptance Criteria:**
1. The sign-up form takes the name, email, password, phone and address.
2. The email must be unique and the fields must be valid.
3. A successful sign-up shows a confirmation and allows login.

**Priority:** High
**Story Points:** 3
**Notes:**
- Store passwords hashed.

### 8. Patient Login and Logout
**Title:**
_As a patient, I want to log in and log out of the portal, so that I can manage my bookings securely._

**Acceptance Criteria:**
1. Valid credentials take the patient to their dashboard.
2. Invalid credentials show an error message.
3. Logging out ends the session and returns the patient to the home page.

**Priority:** High
**Story Points:** 2
**Notes:**
- Use the same token approach as admin login.

### 9. Book Appointment
**Title:**
_As a patient, I want to book an hour-long appointment with a doctor, so that I can consult with them._

**Acceptance Criteria:**
1. The patient chooses a doctor, a date and an available time slot.
2. Slots that are already booked cannot be chosen.
3. The booking is saved and a confirmation is shown.

**Priority:** High
**Story Points:** 5
**Notes:**
- Check doctor availability in the service layer.

### 10. View Upcoming Appointments
**Title:**
_As a patient, I want to view my upcoming appointments, so that I can prepare accordingly._

**Acceptance Criteria:**
1. The patient dashboard lists upcoming appointments.
2. Each entry shows the doctor, date, time and status.
3. Past appointments are listed separately.

**Priority:** Medium
**Story Points:** 2
**Notes:**
- Allow filtering by doctor name.

---

## Doctor User Stories

### 11. Doctor Login and Logout
**Title:**
_As a doctor, I want to log in and log out of the portal, so that I can manage my appointments securely._

**Acceptance Criteria:**
1. Valid credentials take the doctor to the Doctor Dashboard.
2. Invalid credentials show an error message.
3. Logging out ends the session and returns the doctor to the login page.

**Priority:** High
**Story Points:** 2
**Notes:**
- Doctors can only see their own patients.

### 12. View Appointment Calendar
**Title:**
_As a doctor, I want to view my appointment calendar, so that I can stay organized._

**Acceptance Criteria:**
1. The dashboard shows the doctor's appointments for the selected date.
2. Each appointment shows the patient's name, the time and the status.
3. The doctor can switch between dates.

**Priority:** High
**Story Points:** 3
**Notes:**
- Default to today's date.

### 13. Mark Unavailability
**Title:**
_As a doctor, I want to mark my unavailable times, so that patients can only book the slots I'm free._

**Acceptance Criteria:**
1. The doctor can choose dates or time slots to mark as unavailable.
2. Unavailable slots are hidden from patients when they book.
3. Changes take effect immediately.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Warn the doctor if a slot already has a booking.

### 14. Update Profile
**Title:**
_As a doctor, I want to update my profile with my specialization and contact information, so that patients have up-to-date details._

**Acceptance Criteria:**
1. The doctor can edit their specialty, phone and available times.
2. Changes are validated before saving.
3. The updated profile appears on the patient-facing list.

**Priority:** Low
**Story Points:** 2
**Notes:**
- Email changes may need re-verification.

### 15. View Patient Details and Write Prescriptions
**Title:**
_As a doctor, I want to view patient details for upcoming appointments and add prescriptions, so that I can be prepared and keep records._

**Acceptance Criteria:**
1. The doctor can open a patient's details from an appointment.
2. The doctor can add a prescription (medication, dosage, notes) for that appointment.
3. Prescriptions are saved in MongoDB and linked to the appointment ID.

**Priority:** Medium
**Story Points:** 5
**Notes:**
- A doctor can only view details for their own patients.
