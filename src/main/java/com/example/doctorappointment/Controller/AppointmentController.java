package com.example.doctorappointment.Controller;

import com.example.doctorappointment.model.Appointment;
import com.example.doctorappointment.dto.AppointmentRequest;
import com.example.doctorappointment.services.AppointmentService;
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
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/book")
    public Map<String, Object> bookAppointment(@RequestBody AppointmentRequest request) {
        Appointment appointment = appointmentService.bookAppointment(request);
        return Map.of(
                "appointmentId", appointment.getId(),
                "doctorId", appointment.getDoctor().getId(),
                "date", appointment.getDate(),
                "startTime", appointment.getStartTime(),
                "status", appointment.getAppointmentStatus()
        );
    }

    @PatchMapping("/{appointmentId}/cancel")
    public Map<String, Object> cancelAppointment(@PathVariable Long appointmentId) {
        Appointment appointment = appointmentService.cancelAppointment(appointmentId);
        return Map.of(
                "appointmentId", appointment.getId(),
                "status", appointment.getAppointmentStatus()
        );
    }

    @GetMapping("/available-slots")
    public List<LocalTime> getAvailableSlots(@RequestParam Long id ,@RequestParam LocalDate date){
        return appointmentService.getAvailableSlots(id , date);
    }

    @GetMapping("/doctor")
    public List<Appointment> getAppointments(@RequestParam Long doctorId) {
        return appointmentService.getAppointmentsByDoctorId(doctorId);
    }

}
