package com.campusconnect.service;

import com.campusconnect.dto.LoginRequest;
import com.campusconnect.model.Student;
import com.campusconnect.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final StudentRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            StudentRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Student login
    public Student login(LoginRequest request) {
        if (request.getStudentId() == null || request.getStudentId().isBlank()
                || request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Student ID and Password are required");
        }

        String rawId = request.getStudentId().trim();
        Student student = repository.findByStudentId(rawId)
            .or(() -> repository.findByStudentId(rawId.toUpperCase()))
            .orElseThrow(() ->
                new SecurityException("Invalid Student ID or Password")
            );

        if (!passwordEncoder.matches(
                request.getPassword(),
                student.getPassword())) {

            throw new SecurityException(
                "Invalid Student ID or Password"
            );
        }

        return student;
    }
}
