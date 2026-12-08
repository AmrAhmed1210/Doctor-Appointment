package com.example.doctorappointment.dto.appointment;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
public class AppointmentRequest {
    private Long doctorId;
    private LocalDate date;
    private LocalTime startTime;
    private Long patientId;

}