package com.example.doctorappointment.Controller;

import com.example.doctorappointment.dto.doctor.DoctorRequest;
import com.example.doctorappointment.dto.doctor.DoctorResponse;
import com.example.doctorappointment.model.Doctor;
import com.example.doctorappointment.services.DoctorService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping
    public DoctorResponse createDoctor(@RequestBody DoctorRequest request) {
        return toResponse(doctorService.createDoctor(request));
    }

    @GetMapping
    public List<DoctorResponse> getDoctors(@RequestParam(required = false) String specialty) {
        List<Doctor> doctors;

        if (specialty == null) {
            doctors = doctorService.getDoctors();
        } else {
            doctors = doctorService.getDoctorsBySpecialty(specialty);
        }
        return doctors.stream().map(this::toResponse).toList();
    }

    @GetMapping("/{doctorId}")
    public DoctorResponse getDoctorById(@PathVariable Long doctorId) {
        return toResponse(doctorService.getDoctorById(doctorId));
    }

    @PutMapping("/{doctorId}")
    public DoctorResponse updateDoctor(
            @PathVariable Long doctorId,
            @RequestBody DoctorRequest request) {
        return toResponse(doctorService.updateDoctor(doctorId, request));
    }

    @DeleteMapping("/{doctorId}")
    public DoctorResponse deleteDoctor(@PathVariable Long doctorId) {
        return toResponse(doctorService.deleteDoctor(doctorId));
    }

    private DoctorResponse toResponse(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getName(),
                doctor.getEmail(),
                doctor.getPhoneNumber(),
                doctor.getSpecialty()
        );
    }
}
