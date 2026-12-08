package com.example.doctorappointment.dto.appointment;

import com.example.doctorappointment.model.Enum.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
        long appointmentId,
        long doctorId,
        Long patientId,
        LocalDate date,
        LocalTime startTime,
        AppointmentStatus status
) {
}
