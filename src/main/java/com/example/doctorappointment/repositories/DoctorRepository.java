package com.example.doctorappointment.repositories;

import com.example.doctorappointment.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {
    List<Doctor> findBySpecialty(String specialty);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

}
