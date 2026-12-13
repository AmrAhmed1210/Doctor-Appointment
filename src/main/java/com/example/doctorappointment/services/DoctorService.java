package com.example.doctorappointment.services;

import com.example.doctorappointment.dto.doctor.DoctorRequest;
import com.example.doctorappointment.exception.ResourceNotFoundException;
import com.example.doctorappointment.model.Doctor;
import com.example.doctorappointment.model.Enum.Role;
import com.example.doctorappointment.repositories.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public Doctor createDoctor(DoctorRequest request) {
        validateDoctorInfo(request);
        validateDoctorSchedule(request);

        String email = request.getEmail().trim();
        if (doctorRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        Doctor doctor = new Doctor();
        doctor.setName(request.getName().trim());
        doctor.setEmail(email);
        doctor.setPhoneNumber(request.getPhoneNumber().trim());
        doctor.setSpecialty(request.getSpecialty().trim());
        doctor.setWorkStart(request.getWorkStart());
        doctor.setWorkEnd(request.getWorkEnd());
        doctor.setSlotMinutes(request.getSlotMinutes());
        doctor.setRole(Role.DOCTOR);

        return doctorRepository.save(doctor);
    }

    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
    }

    public List<Doctor> getDoctorsBySpecialty(String specialty) {
        if (isBlank(specialty)) {
            throw new IllegalArgumentException("Specialty is required");
        }
        return doctorRepository.findBySpecialty(specialty.trim());
    }

    public Doctor updateDoctor(Long doctorId, DoctorRequest request) {
        validateDoctorInfo(request);
        validateDoctorSchedule(request);

        Doctor doctor = getDoctorById(doctorId);
        String email = request.getEmail().trim();
        if (doctorRepository.existsByEmailAndIdNot(email, doctorId)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        doctor.setName(request.getName().trim());
        doctor.setEmail(email);
        doctor.setPhoneNumber(request.getPhoneNumber().trim());
        doctor.setSpecialty(request.getSpecialty().trim());
        doctor.setWorkStart(request.getWorkStart());
        doctor.setWorkEnd(request.getWorkEnd());
        doctor.setSlotMinutes(request.getSlotMinutes());

        return doctorRepository.save(doctor);
    }

    public Doctor deleteDoctor(Long doctorId) {
        Doctor doctor = getDoctorById(doctorId);
        if (doctor.getAppointments() != null && !doctor.getAppointments().isEmpty()) {
            throw new IllegalArgumentException("Cannot delete doctor with existing appointments.");
        }
        doctorRepository.delete(doctor);
        return doctor;
    }

    private void validateDoctorInfo(DoctorRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Doctor information is required");
        }
        if (isBlank(request.getName())) {
            throw new IllegalArgumentException("Doctor name is required");
        }
        if (isBlank(request.getEmail())) {
            throw new IllegalArgumentException("Doctor email is required");
        }
        if (isBlank(request.getPhoneNumber())) {
            throw new IllegalArgumentException("Doctor phone number is required");
        }
        if (isBlank(request.getSpecialty())) {
            throw new IllegalArgumentException("Doctor specialty is required");
        }
    }

    private void validateDoctorSchedule(DoctorRequest request) {
        if (request.getWorkStart() == null || request.getWorkEnd() == null) {
            throw new IllegalArgumentException("Doctor's work schedule is not set");
        }
        if (!request.getWorkEnd().isAfter(request.getWorkStart())) {
            throw new IllegalArgumentException("Work end time must be after work start time");
        }
        if (request.getSlotMinutes() <= 0) {
            throw new IllegalArgumentException("Doctor's slot duration must be greater than zero");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
