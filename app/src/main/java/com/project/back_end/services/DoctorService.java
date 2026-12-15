package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DoctorService {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // Free time slots for a doctor on a date (their slots minus already-booked ones)
    @Transactional(readOnly = true)
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null || doctor.getAvailableTimes() == null) {
            return new ArrayList<>();
        }

        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(
                doctorId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());

        // Start times already taken, e.g. "09:00"
        Set<String> booked = appointments.stream()
                .map(a -> a.getAppointmentTime().toLocalTime().format(HH_MM))
                .collect(Collectors.toSet());

        // Keep slots like "09:00-10:00" whose start time is not booked
        return doctor.getAvailableTimes().stream()
                .filter(slot -> !booked.contains(slotStart(slot)))
                .collect(Collectors.toList());
    }

    // Add a new doctor: -1 = email already exists, 1 = saved, 0 = error
    public int saveDoctor(Doctor doctor) {
        try {
            if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Update an existing doctor: -1 = not found, 1 = updated, 0 = error
    public int updateDoctor(Doctor doctor) {
        try {
            if (doctor.getId() == null || !doctorRepository.existsById(doctor.getId())) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // All doctors (available times are loaded eagerly)
    @Transactional(readOnly = true)
    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    // Delete a doctor and all their appointments: -1 = not found, 1 = deleted, 0 = error
    @Transactional
    public int deleteDoctor(long id) {
        try {
            if (!doctorRepository.existsById(id)) {
                return -1;
            }
            appointmentRepository.deleteAllByDoctorId(id);
            doctorRepository.deleteById(id);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Doctor login: returns a token on success, or 401 with an error message
    public ResponseEntity<Map<String, String>> validateDoctor(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            Doctor doctor = doctorRepository.findByEmail(login.getEmail());
            if (doctor == null) {
                response.put("error", "Doctor not found");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            if (!doctor.getPassword().equals(login.getPassword())) {
                response.put("error", "Incorrect password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            response.put("token", tokenService.generateToken(doctor.getEmail()));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("error", "Internal server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Doctors whose name contains the given text
    @Transactional(readOnly = true)
    public Map<String, Object> findDoctorByName(String name) {
        return doctorsResponse(doctorRepository.findByNameLike(name));
    }

    // Filter by name + specialty + time of day (AM/PM)
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorsByNameSpecilityandTime(String name, String specialty, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
        return doctorsResponse(filterDoctorByTime(doctors, amOrPm));
    }

    // Filter by name + time of day
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByNameAndTime(String name, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findByNameLike(name);
        return doctorsResponse(filterDoctorByTime(doctors, amOrPm));
    }

    // Filter by name + specialty
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByNameAndSpecility(String name, String specialty) {
        return doctorsResponse(doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty));
    }

    // Filter by specialty + time of day
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByTimeAndSpecility(String specialty, String amOrPm) {
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specialty);
        return doctorsResponse(filterDoctorByTime(doctors, amOrPm));
    }

    // Filter by specialty only
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorBySpecility(String specialty) {
        return doctorsResponse(doctorRepository.findBySpecialtyIgnoreCase(specialty));
    }

    // Filter all doctors by time of day
    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorsByTime(String amOrPm) {
        return doctorsResponse(filterDoctorByTime(doctorRepository.findAll(), amOrPm));
    }

    // ----- Helpers -----

    // Keep doctors available at the requested time. Accepts either "AM"/"PM"
    // (any morning / afternoon slot) or an exact slot such as "09:00-10:00".
    private List<Doctor> filterDoctorByTime(List<Doctor> doctors, String amOrPm) {
        if (amOrPm == null) {
            return doctors;
        }
        boolean wantAm = amOrPm.equalsIgnoreCase("AM");
        boolean wantPm = amOrPm.equalsIgnoreCase("PM");
        if (!wantAm && !wantPm) {
            // Exact slot: compare start times so "09:00-10:00" matches "09:00 - 10:00"
            String wantedStart = slotStart(amOrPm);
            return doctors.stream()
                    .filter(d -> d.getAvailableTimes() != null && d.getAvailableTimes().stream()
                            .anyMatch(slot -> slotStart(slot).equals(wantedStart)))
                    .collect(Collectors.toList());
        }

        return doctors.stream()
                .filter(d -> d.getAvailableTimes() != null && d.getAvailableTimes().stream().anyMatch(slot -> {
                    try {
                        int hour = LocalTime.parse(slotStart(slot), HH_MM).getHour();
                        return wantAm ? hour < 12 : hour >= 12;
                    } catch (Exception e) {
                        return false; // ignore badly formatted slots
                    }
                }))
                .collect(Collectors.toList());
    }

    // "09:00-10:00" -> "09:00"
    private String slotStart(String slot) {
        return slot.split("-")[0].trim();
    }

    private Map<String, Object> doctorsResponse(List<Doctor> doctors) {
        Map<String, Object> map = new HashMap<>();
        map.put("doctors", doctors);
        return map;
    }
}
