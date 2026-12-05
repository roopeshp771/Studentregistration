package com.campusconnect.controller;

import com.campusconnect.dto.LoginRequest;
import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.StudentResponse;
import com.campusconnect.model.Student;
import com.campusconnect.service.AuthService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final StudentController studentController;

    public AuthController(AuthService authService, StudentController studentController) {
        this.authService = authService;
        this.studentController = studentController;
    }

    @PostMapping("/login")
    public ResponseEntity<StudentResponse> login(@RequestBody LoginRequest request) {
        Student student = authService.login(request);
        return ResponseEntity.ok(new StudentResponse(student));
    }

    @PostMapping("/register")
    public ResponseEntity<StudentResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentController.register(request).getBody());
    }
}
