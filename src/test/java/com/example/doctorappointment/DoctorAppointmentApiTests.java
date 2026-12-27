package com.example.doctorappointment;

import com.example.doctorappointment.Controller.AppointmentController;
import com.example.doctorappointment.Controller.DoctorController;
import com.example.doctorappointment.Controller.UserController;
import com.example.doctorappointment.dto.appointment.AppointmentRequest;
import com.example.doctorappointment.dto.user.UserRequest;
import com.example.doctorappointment.dto.user.UserResponse;
import com.example.doctorappointment.exception.ResourceNotFoundException;
import com.example.doctorappointment.model.Appointment;
import com.example.doctorappointment.model.Doctor;
import com.example.doctorappointment.model.Enum.AppointmentStatus;
import com.example.doctorappointment.model.Enum.Role;
import com.example.doctorappointment.model.User;
import com.example.doctorappointment.services.AppointmentService;
import com.example.doctorappointment.services.DoctorService;
import com.example.doctorappointment.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        DoctorController.class,
        UserController.class,
        AppointmentController.class
})
@AutoConfigureMockMvc(addFilters = false)
class DoctorAppointmentApiTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private AppointmentService appointmentService;

    @Test
    void getDoctorById_returnsDoctor() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setId(4L);
        doctor.setName("Amory");
        doctor.setEmail("amory@example.com");
        doctor.setPhoneNumber("01012345678");
        doctor.setSpecialty("Cardiology");

        when(doctorService.getDoctorById(4L)).thenReturn(doctor);

        mockMvc.perform(get("/api/doctors/{doctorId}", 4))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.doctorId").value(4))
                .andExpect(jsonPath("$.name").value("Amory"))
                .andExpect(jsonPath("$.specialty").value("Cardiology"));
    }

    @Test
    void getMissingDoctor_returnsNotFound() throws Exception {
        when(doctorService.getDoctorById(9999L))
                .thenThrow(new ResourceNotFoundException("Doctor not found with ID: 9999"));

        mockMvc.perform(get("/api/doctors/{doctorId}", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Doctor not found with ID: 9999"));
    }

    @Test
    void createDoctorWithDuplicateEmail_returnsBadRequest() throws Exception {
        when(doctorService.createDoctor(any()))
                .thenThrow(new IllegalArgumentException("Email is already registered"));

        mockMvc.perform(post("/api/doctors")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Amory",
                                  "email": "amory@example.com",
                                  "phoneNumber": "01012345678",
                                  "specialty": "Cardiology",
                                  "workStart": "09:00:00",
                                  "workEnd": "11:00:00",
                                  "slotMinutes": 30
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email is already registered"));
    }

    @Test
    void getAvailableSlots_returnsTimeList() throws Exception {
        LocalDate date = LocalDate.of(2026, 12, 14);
        when(appointmentService.getAvailableSlots(4L, date))
                .thenReturn(List.of(LocalTime.of(9, 0), LocalTime.of(9, 30)));

        mockMvc.perform(get("/api/appointments/available-slots")
                        .param("doctorId", "4")
                        .param("date", "2026-12-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("09:00:00"))
                .andExpect(jsonPath("$[1]").value("09:30:00"));
    }

    @Test
    void bookAppointment_returnsPendingAppointment() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setId(4L);
        User patient = new User();
        patient.setId(5L);

        Appointment appointment = new Appointment();
        appointment.setId(12L);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setDate(LocalDate.of(2026, 12, 14));
        appointment.setStartTime(LocalTime.of(9, 0));
        appointment.setAppointmentStatus(AppointmentStatus.PENDING);

        when(appointmentService.bookAppointment(
                any(AppointmentRequest.class),
                eq("amr@example.com")
        )).thenReturn(appointment);

        mockMvc.perform(post("/api/appointments/book")
                        .principal(new UsernamePasswordAuthenticationToken(
                                "amr@example.com",
                                null,
                                List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
                        ))
                        .contentType("application/json")
                        .content("""
                                {
                                  "doctorId": 4,
                                  "date": "2026-12-14",
                                  "startTime": "09:00:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentId").value(12))
                .andExpect(jsonPath("$.doctorId").value(4))
                .andExpect(jsonPath("$.patientId").value(5))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void registerPatient_returnsCreatedUserData() throws Exception {
        when(userService.registerPatient(any(UserRequest.class)))
                .thenReturn(new UserResponse(7L, "Amr", "amr@example.com", "01012345678", Role.PATIENT));

        mockMvc.perform(post("/api/users/register")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "Amr",
                                  "email": "amr@example.com",
                                  "password": "secret123",
                                  "phoneNumber": "01012345678"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(7))
                .andExpect(jsonPath("$.email").value("amr@example.com"))
                .andExpect(jsonPath("$.role").value("PATIENT"));
    }
}
