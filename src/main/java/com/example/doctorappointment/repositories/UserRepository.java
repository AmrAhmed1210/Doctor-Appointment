package com.example.doctorappointment.repositories;

import com.example.doctorappointment.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/*
save(), findById(), findAll(), deleteById()
*/
public interface UserRepository extends JpaRepository<User,Long>{
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<User> findByEmail(String email);
}
