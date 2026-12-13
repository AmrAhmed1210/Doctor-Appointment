package com.example.doctorappointment.model;

import com.example.doctorappointment.model.Enum.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "Doctors")
@Getter
@Setter
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = true)
    private String name;

    @Column(name = "email", nullable = true)
    private String email;

    @Column(name = "phone_number", nullable = true)
    private String phoneNumber;
    @Column(nullable = false)
    private String specialty;

    private LocalTime workStart;
    private LocalTime workEnd;

    private int slotMinutes;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "doctor") //doctor دي عند ال (appointment)
    private List<Appointment> appointments;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

}
