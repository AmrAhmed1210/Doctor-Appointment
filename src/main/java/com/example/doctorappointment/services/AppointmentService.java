package com.example.doctorappointment.services;

import com.example.doctorappointment.dto.AppointmentRequest;
import com.example.doctorappointment.model.Appointment;
import com.example.doctorappointment.model.Doctor;
import com.example.doctorappointment.model.Enum.AppointmentStatus;
import com.example.doctorappointment.repositories.AppointmentRepository;
import com.example.doctorappointment.repositories.DoctorRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    //=============Constructor==========//
    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    //=============getDoctorById==========//
    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId).orElseThrow(
                () -> new IllegalArgumentException("Doctor not found: " + doctorId));
    }

    //=============getAppointmentsByDoctorId==========//
    public List<Appointment> getAppointmentsByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    //=============bookAppointment==========//
    public Appointment bookAppointment(AppointmentRequest request) {
        validateBookingRequest(request);
        Doctor doctor = getDoctorById(request.getDoctorId());
        validateSlot(doctor, request.getStartTime());

        Optional<Appointment> existingAppointment = appointmentRepository.findByDoctorIdAndDateAndStartTime(
                request.getDoctorId(), request.getDate(), request.getStartTime());
        if (existingAppointment.isPresent()) {
            return reopenCancelledAppointment(existingAppointment.get());
        }

        return createPendingAppointment(request, doctor);
    }


    //=============cancelAppointment==========//
    public Appointment cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (appointment.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("A completed appointment cannot be cancelled");
        }

        appointment.setAppointmentStatus(AppointmentStatus.CANCELLED);
        return appointmentRepository.save(appointment);
    }

    //=============getAllAppointments==========//
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    //=============isAppointmentBooked==========//
    public boolean isAppointmentBooked(AppointmentRequest request) {
        return appointmentRepository.existsNonCancelledAppointmentAtTime(
                request.getDoctorId(),
                request.getDate(),
                request.getStartTime()
        );
    }

    //=============getAvailableSlots==========//
    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = getDoctorById(doctorId);
        validateDoctorSchedule(doctor);
        List<LocalTime> availableSlots = new ArrayList<>();

        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndDate(doctorId, date);

        LocalTime time = doctor.getWorkStart();

        while (time.isBefore(doctor.getWorkEnd()) && !time.plusMinutes(doctor.getSlotMinutes())
                .isAfter(doctor.getWorkEnd())) {
            if (isSlotAvailable(time, appointments)) {
                availableSlots.add(time);
            }
            time = time.plusMinutes(doctor.getSlotMinutes());
        }


        return availableSlots;
    }

    //=============getAppointmentsByDoctorAndDate==========//
    public List<Appointment> getAppointmentsByDoctorAndDate(
            Long doctorId, LocalDate date) {

        return appointmentRepository.findByDoctorIdAndDate(doctorId, date);
    }

    //=============confirmPayment==========//
    public Appointment confirmPayment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + appointmentId));

        if (appointment.getAppointmentStatus() != AppointmentStatus.PENDING) {
            throw new IllegalStateException("Only pending appointments can be confirmed");
        }

        appointment.setAppointmentStatus(AppointmentStatus.BOOKED);
        return appointmentRepository.save(appointment);
    }

    private void validateBookingRequest(AppointmentRequest request) {
        if (request == null || request.getDoctorId() == null
                || request.getDate() == null || request.getStartTime() == null) {
            throw new IllegalArgumentException("Doctor ID, date, and start time are required");
        }
    }

    private void validateSlot(Doctor doctor, LocalTime startTime) {
        validateDoctorSchedule(doctor);

        LocalTime endTime = startTime.plusMinutes(doctor.getSlotMinutes());
        boolean outsideWorkingHours = startTime.isBefore(doctor.getWorkStart())
                || endTime.isAfter(doctor.getWorkEnd());
        long minutesFromWorkStart = Duration.between(doctor.getWorkStart(), startTime).toMinutes();
        boolean notOnSlotBoundary = minutesFromWorkStart % doctor.getSlotMinutes() != 0;

        if (outsideWorkingHours || notOnSlotBoundary) {
            throw new IllegalArgumentException("The requested time is not a valid slot for this doctor");
        }
    }

    private void validateDoctorSchedule(Doctor doctor) {
        if (doctor.getWorkStart() == null || doctor.getWorkEnd() == null || doctor.getSlotMinutes() <= 0) {
            throw new IllegalStateException("The doctor's working hours are not configured correctly");
        }
    }

    private Appointment reopenCancelledAppointment(Appointment appointment) {
        if (appointment.getAppointmentStatus() != AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("This appointment is already booked");
        }

        appointment.setAppointmentStatus(AppointmentStatus.PENDING);
        return appointmentRepository.save(appointment);
    }

    private Appointment createPendingAppointment(AppointmentRequest request, Doctor doctor) {
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setDate(request.getDate());
        appointment.setStartTime(request.getStartTime());
        appointment.setAppointmentStatus(AppointmentStatus.PENDING);
        return appointmentRepository.save(appointment);
    }

    private boolean isSlotAvailable(LocalTime time, List<Appointment> appointments) {
        return appointments.stream().noneMatch(appointment ->
                time.equals(appointment.getStartTime())
                        && appointment.getAppointmentStatus() != AppointmentStatus.CANCELLED);
    }
}
