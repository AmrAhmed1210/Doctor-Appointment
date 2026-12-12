
package com.example.doctorappointment.repositories;

import com.example.doctorappointment.model.Appointment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDate(LocalDate date);

    List<Appointment> findByDoctorId(Long doctorId); // appointment.getDoctor().getId();

    List<Appointment> findByPatientId(Long patientId);//appointment.getPatient().getId();

    List<Appointment> findByDoctorIdAndDate(Long doctorId, LocalDate date);

    //=============findAppointmentWithLock==========//
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT * FROM appointments " +
            "WHERE doctor_id = :doctorId " +
            "AND [date] = :date " +
            "AND CONVERT(time, start_time) = CONVERT(time, :startTime)",
            nativeQuery = true)
    Optional<Appointment> findAppointmentWithLock(
            @Param("doctorId") Long doctorId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime
    );

    @Query(value = "SELECT CAST(CASE WHEN EXISTS (" +
            "SELECT 1 FROM appointments WHERE doctor_id = :doctorId " +
            "AND date = :date AND CONVERT(time, start_time) = CONVERT(time, :startTime)" +
            ") THEN 1 ELSE 0 END AS bit)", nativeQuery = true)
    boolean existsByDoctorIdAndDateAndStartTime(
            @Param("doctorId")
            Long doctorId,
            @Param("date")
            LocalDate date,
            @Param("startTime")
            LocalTime startTime
    );

    @Query(value = "SELECT CAST(CASE WHEN EXISTS (" +
            "SELECT 1 FROM appointments WHERE doctor_id = :doctorId " +
            "AND date = :date AND CONVERT(time, start_time) = CONVERT(time, :startTime) " +
            "AND appointment_status <> 'CANCELLED'" +
            ") THEN 1 ELSE 0 END AS bit)", nativeQuery = true)
    boolean existsNonCancelledAppointmentAtTime(
            @Param("doctorId")
            Long doctorId,
            @Param("date")
            LocalDate date,
            @Param("startTime")
            LocalTime startTime
    );


}
