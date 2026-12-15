package com.project.back_end.models;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// Stored in MongoDB, in the "prescriptions" collection
@Document(collection = "prescriptions")
public class Prescription {

    // MongoDB ObjectId, stored as a String
    @Id
    private String id;

    // Patient's name: required, 3–100 characters
    @NotNull(message = "patientName cannot be null")
    @Size(min = 3, max = 100)
    private String patientName;

    // Links this prescription to the appointment in MySQL
    @NotNull(message = "appointmentId cannot be null")
    private Long appointmentId;

    // Medication name: required, 3–100 characters
    @NotNull(message = "medication cannot be null")
    @Size(min = 3, max = 100)
    private String medication;

    // Dosage, e.g. "500mg twice daily"
    @NotNull(message = "dosage cannot be null")
    private String dosage;

    // Optional notes from the doctor, up to 200 characters
    @Size(max = 200)
    private String doctorNotes;

    public Prescription() {
    }

    public Prescription(String patientName, Long appointmentId, String medication,
                        String dosage, String doctorNotes) {
        this.patientName = patientName;
        this.appointmentId = appointmentId;
        this.medication = medication;
        this.dosage = dosage;
        this.doctorNotes = doctorNotes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getMedication() {
        return medication;
    }

    public void setMedication(String medication) {
        this.medication = medication;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }
}
