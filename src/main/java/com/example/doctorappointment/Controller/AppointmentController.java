package com.example.doctorappointment.Controller;

import com.example.doctorappointment.dto.appointment.AppointmentRequest;
import com.example.doctorappointment.dto.appointment.AppointmentResponse;
import com.example.doctorappointment.model.Appointment;
import com.example.doctorappointment.services.AppointmentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/book")
    public AppointmentResponse bookAppointment(@RequestBody AppointmentRequest request
            , Authentication authentication) {
        String email = authentication.getName();

        return toResponse(appointmentService.bookAppointment(request, email));
    }

    @PatchMapping("/{appointmentId}/cancel")
    public AppointmentResponse cancelAppointment(@PathVariable Long appointmentId) {
        return toResponse(appointmentService.cancelAppointment(appointmentId));
    }

    @PatchMapping("/{appointmentId}/confirm-payment")
    public AppointmentResponse confirmPayment(@PathVariable Long appointmentId) {
        return toResponse(appointmentService.confirmPayment(appointmentId));
    }

    @GetMapping("/available-slots")
    public List<LocalTime> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam LocalDate date) {
        return appointmentService.getAvailableSlots(doctorId, date);
    }

    @GetMapping("/doctor")
    public List<AppointmentResponse> getAppointments(@RequestParam Long doctorId) {
        return appointmentService.getAppointmentsByDoctorId(doctorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        Long patientId = null;

        if (appointment.getPatient() != null) {
            patientId = appointment.getPatient().getId();
        }

        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDoctor().getId(),
                patientId,
                appointment.getDate(),
                appointment.getStartTime(),
                appointment.getAppointmentStatus()
        );
    }
}
