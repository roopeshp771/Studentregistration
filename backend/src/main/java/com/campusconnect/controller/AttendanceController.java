package com.campusconnect.controller;

import com.campusconnect.dto.AttendanceRequest;
import com.campusconnect.dto.AttendanceResponse;
import com.campusconnect.model.Attendance;
import com.campusconnect.model.Student;
import com.campusconnect.service.AttendanceService;
import com.campusconnect.service.StudentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;

    public AttendanceController(
            AttendanceService attendanceService,
            StudentService studentService) {
        this.attendanceService = attendanceService;
        this.studentService = studentService;
    }

    @GetMapping("/{studentId}")
    public List<AttendanceResponse> getAttendance(@PathVariable String studentId) {
        Student student = studentService.getStudentByIdentifier(studentId);
        return attendanceService.getAttendance(student.getId())
                .stream()
                .map(AttendanceResponse::new)
                .toList();
    }

    @PostMapping("/{studentId}")
    public ResponseEntity<AttendanceResponse> addAttendance(
            @PathVariable String studentId,
            @RequestBody AttendanceRequest request) {
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new IllegalArgumentException("Attendance status is required");
        }
        Student student = studentService.getStudentByIdentifier(studentId);
        Attendance attendance = new Attendance();
        attendance.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        attendance.setStatus(request.getStatus().trim());

        Attendance saved = attendanceService.addAttendance(student.getId(), attendance);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AttendanceResponse(saved));
    }
}
