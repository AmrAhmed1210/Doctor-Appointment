package com.example.doctorappointment.dto.doctor;

public record DoctorResponse(
        long doctorId,
        String name,
        String email,
        String phoneNumber,
        String specialty) {
}
