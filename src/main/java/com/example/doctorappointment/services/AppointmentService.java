package com.example.doctorappointment.services;

import com.example.doctorappointment.dto.AppointmentRequest;
import com.example.doctorappointment.model.Appointment;
import com.example.doctorappointment.model.Doctor;
import com.example.doctorappointment.model.Enum.AppointmentStatus;
import com.example.doctorappointment.repositories.AppointmentRepository;
import com.example.doctorappointment.repositories.DoctorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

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
    public Doctor getDoctorById(Long Id) {
        return doctorRepository.findById(Id).orElseThrow(
                () -> new RuntimeException("doctor not found"));
    }

    //=============getAppointmentsByDoctorId==========//
    public List<Appointment> getAppointmentsByDoctorId(Long Id) {

        return appointmentRepository.findByDoctorId(Id);
    }

    //=============bookAppointment==========//
    public Appointment bookAppointment(AppointmentRequest request) {
        Doctor doctor = getDoctorById(request.getDoctorId());

        if (request.getDate() == null || request.getStartTime() == null) {
            throw new IllegalArgumentException("Date and start time are required");
        }

        LocalTime start = request.getStartTime();
        LocalTime end = start.plusMinutes(doctor.getSlotMinutes());
        if (doctor.getSlotMinutes() <= 0
                || start.isBefore(doctor.getWorkStart())
                || end.isAfter(doctor.getWorkEnd())
                || java.time.Duration.between(doctor.getWorkStart(), start).toMinutes()
                        % doctor.getSlotMinutes() != 0) {
            throw new IllegalArgumentException("The requested time is not a valid slot for this doctor");
        }

        Appointment existing = appointmentRepository.findByDoctorIdAndDateAndStartTime(
                request.getDoctorId(), request.getDate(), request.getStartTime()).orElse(null);
        if (existing != null) {
            if (existing.getAppointmentStatus() != AppointmentStatus.CANCELLED) {
                throw new IllegalStateException("This appointment is already booked");
            }
            existing.setAppointmentStatus(AppointmentStatus.BOOKED);
            return appointmentRepository.save(existing);
        }

        Appointment appointment = new Appointment();

        appointment.setDoctor(doctor);
        appointment.setDate(request.getDate());
        appointment.setStartTime(request.getStartTime());

        appointment.setAppointmentStatus(AppointmentStatus.BOOKED);

        return appointmentRepository.save(appointment);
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
        Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(() -> new RuntimeException("doctor not found"));
        List<LocalTime> availableSlots = new ArrayList<>();

        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndDate(doctorId, date);

        LocalTime time = doctor.getWorkStart();

        while (time.isBefore(doctor.getWorkEnd()) && !time.plusMinutes(doctor.getSlotMinutes())
                .isAfter(doctor.getWorkEnd())) {
            boolean isBooked = false;
            for (Appointment appointment : appointments) {
                if (time.equals(appointment.getStartTime())
                        && appointment.getAppointmentStatus() != AppointmentStatus.CANCELLED) {
                    isBooked = true;
                    break;
                }
            }
            if (!isBooked) {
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
}
