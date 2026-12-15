package com.project.back_end.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.FetchType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

@Entity
public class Doctor {

    // Primary key, auto-generated
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Doctor's full name: required, 3–100 characters
    @NotNull(message = "name cannot be null")
    @Size(min = 3, max = 100)
    private String name;

    // Medical specialty (e.g. Cardiologist): required, 3–50 characters
    @NotNull(message = "specialty cannot be null")
    @Size(min = 3, max = 50)
    private String specialty;

    // Login email: required and must be a valid email format
    @NotNull(message = "email cannot be null")
    @Email
    private String email;

    // Password: at least 6 characters, write-only (hidden from JSON responses)
    @NotNull(message = "password cannot be null")
    @Size(min = 6)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    // Phone number: exactly 10 digits
    @NotNull(message = "phone cannot be null")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phone;

    // Available time slots, e.g. "09:00-10:00".
    // @ElementCollection stores these in a separate table linked to the doctor.
    // EAGER so the times are always loaded when doctors are returned as JSON.
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> availableTimes;

    public Doctor() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<String> getAvailableTimes() {
        return availableTimes;
    }

    public void setAvailableTimes(List<String> availableTimes) {
        this.availableTimes = availableTimes;
    }
}
