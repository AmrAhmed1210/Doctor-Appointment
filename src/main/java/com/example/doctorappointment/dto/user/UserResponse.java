package com.example.doctorappointment.dto.user;

import com.example.doctorappointment.model.Enum.Role;

public record UserResponse (
        long userId,
        String name,
        String email,
        String phoneNumber,
        Role role
){
}
