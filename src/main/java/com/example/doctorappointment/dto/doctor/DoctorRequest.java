package com.example.doctorappointment.dto.doctor;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
public class DoctorRequest {
    private String name;
    private String email;
    private String phoneNumber;
    private String specialty;
    private LocalTime workStart;
    private LocalTime workEnd;
    private int slotMinutes;
}
