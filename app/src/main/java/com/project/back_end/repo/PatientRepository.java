package com.project.back_end.repo;

import com.project.back_end.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Find a patient by email (used for login and token validation)
    Patient findByEmail(String email);

    // Find a patient by email OR phone (used to block duplicate sign-ups)
    Patient findByEmailOrPhone(String email, String phone);
}
