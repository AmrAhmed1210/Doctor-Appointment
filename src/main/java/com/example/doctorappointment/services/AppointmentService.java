package com.example.doctorappointment.services;

import com.example.doctorappointment.dto.appointment.AppointmentRequest;
import com.example.doctorappointment.exception.AppointmentConflictException;
import com.example.doctorappointment.exception.ResourceNotFoundException;
import com.example.doctorappointment.model.Appointment;
import com.example.doctorappointment.model.Doctor;
import com.example.doctorappointment.model.Enum.AppointmentStatus;
import com.example.doctorappointment.model.Enum.Role;
import com.example.doctorappointment.model.User;
import com.example.doctorappointment.repositories.AppointmentRepository;
import com.example.doctorappointment.repositories.DoctorRepository;
import com.example.doctorappointment.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    // Booking
    @Transactional
    public Appointment bookAppointment(AppointmentRequest request) {
        validateBookingRequest(request);

        Doctor doctor = getDoctor(request.getDoctorId());
        User patient = getPatient(request.getPatientId());
        validateSlot(doctor, request.getStartTime());

        Optional<Appointment> existingAppointment = appointmentRepository
                .findAppointmentWithLock(
                        request.getDoctorId(), request.getDate(), request.getStartTime());

        if (existingAppointment.isPresent()) {
            return reopenCancelledAppointment(existingAppointment.get(), patient);
        }

        return createPendingAppointment(request, doctor, patient);
    }

    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = getDoctor(doctorId);
        validateDoctorSchedule(doctor);

        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndDate(doctorId, date);
        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime slotStart = doctor.getWorkStart();

        while (slotStart.plusMinutes(doctor.getSlotMinutes()).compareTo(doctor.getWorkEnd()) <= 0) {
            if (isSlotAvailable(slotStart, appointments) && isSlotInFuture(date, slotStart)) {
                availableSlots.add(slotStart);
            }
            slotStart = slotStart.plusMinutes(doctor.getSlotMinutes());
        }

        return availableSlots;
    }

    // Appointment status changes
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
            throw new AppointmentConflictException("A completed appointment cannot be cancelled");
        }

        appointment.setAppointmentStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }

    public Appointment confirmPayment(Long appointmentId) {
        Appointment appointment = getAppointment(appointmentId);

        if (appointment.getAppointmentStatus() != AppointmentStatus.PENDING) {
            throw new AppointmentConflictException("Only pending appointments can be confirmed");
        }

        appointment.setAppointmentStatus(AppointmentStatus.BOOKED);
        return appointmentRepository.save(appointment);
    }

    // Appointment queries
    public List<Appointment> getAppointmentsByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    // Lookups
    private Doctor getDoctor(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + doctorId));
    }

    private User getPatient(Long patientId) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + patientId));

        if (patient.getRole() != Role.PATIENT) {
            throw new IllegalArgumentException("The selected user is not a patient");
        }

        return patient;
    }

    private Appointment getAppointment(Long appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + appointmentId));
    }

    private void validateBookingRequest(AppointmentRequest request) {
        if (request == null || request.getDoctorId() == null || request.getPatientId() == null
                || request.getDate() == null || request.getStartTime() == null) {
            throw new IllegalArgumentException("Doctor ID, patient ID, date, and start time are required");
        }

        LocalDateTime bookingDateTime = LocalDateTime.of(request.getDate(), request.getStartTime());

        if (bookingDateTime.isBefore(LocalDateTime.now( ZoneId.of("Africa/Cairo")))) {
            throw new IllegalArgumentException("Booking date and time cannot be in the past");
        }
    }

    private void validateSlot(Doctor doctor, LocalTime startTime) {
        validateDoctorSchedule(doctor);

        LocalTime endTime = startTime.plusMinutes(doctor.getSlotMinutes());
        boolean outsideWorkingHours = startTime.isBefore(doctor.getWorkStart())
                || endTime.isAfter(doctor.getWorkEnd());
        long minutesFromWorkStart = Duration.between(doctor.getWorkStart(), startTime).toMinutes();
        boolean offSlotBoundary = minutesFromWorkStart % doctor.getSlotMinutes() != 0;

        if (outsideWorkingHours || offSlotBoundary) {
            throw new IllegalArgumentException("The requested time is not a valid slot for this doctor");
        }
    }

    private void validateDoctorSchedule(Doctor doctor) {
        if (doctor.getWorkStart() == null || doctor.getWorkEnd() == null
                || !doctor.getWorkEnd().isAfter(doctor.getWorkStart())
                || doctor.getSlotMinutes() <= 0) {
            throw new IllegalStateException("The doctor's working hours are not configured correctly");
        }
    }

    private Appointment createPendingAppointment(AppointmentRequest request, Doctor doctor, User patient) {
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setDate(request.getDate());
        appointment.setStartTime(request.getStartTime());
        appointment.setAppointmentStatus(AppointmentStatus.PENDING);
        return appointmentRepository.save(appointment);
    }

    private Appointment reopenCancelledAppointment(Appointment appointment, User patient) {
        if (appointment.getAppointmentStatus() != AppointmentStatus.CANCELLED) {
            throw new AppointmentConflictException("This appointment is already booked");
        }

        appointment.setPatient(patient);
        appointment.setAppointmentStatus(AppointmentStatus.PENDING);
        return appointmentRepository.save(appointment);
    }

    private boolean isSlotAvailable(LocalTime slotStart, List<Appointment> appointments) {

        for (Appointment appointment : appointments) {

            boolean sameTime = slotStart.equals(appointment.getStartTime());
            boolean isNotCancelled = appointment.getAppointmentStatus() != AppointmentStatus.CANCELLED;


            if (sameTime && isNotCancelled)  {
                return false;
            }
        }

        return true;
    }

    private boolean isSlotInFuture(LocalDate date, LocalTime slotStart) {
        LocalDateTime SlotDataTime = LocalDateTime.of(date, slotStart);
        return SlotDataTime.isAfter(LocalDateTime.now(ZoneId.of("Africa/Cairo")));
    }
}
