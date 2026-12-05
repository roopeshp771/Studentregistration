package com.campusconnect.controller;

import com.campusconnect.dto.AcademicMarkRequest;
import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.StudentResponse;
import com.campusconnect.dto.UpdateStudentRequest;
import com.campusconnect.model.AcademicMark;
import com.campusconnect.model.Student;
import com.campusconnect.service.AcademicService;
import com.campusconnect.service.StudentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final AcademicService academicService;

    public StudentController(
            StudentService studentService,
            AcademicService academicService) {
        this.studentService = studentService;
        this.academicService = academicService;
    }

    @GetMapping
    public List<StudentResponse> getAllStudents() {
        return studentService.getAllStudents()
                .stream()
                .map(StudentResponse::new)
                .toList();
    }

    @GetMapping("/{studentId}")
    public StudentResponse getStudent(@PathVariable String studentId) {
        return new StudentResponse(studentService.getStudentByIdentifier(studentId));
    }

    @PostMapping("/register")
    public ResponseEntity<StudentResponse> register(@RequestBody RegisterRequest request) {
        Student saved = studentService.register(request);

        if (request.getMarks() != null) {
            for (AcademicMarkRequest item : request.getMarks()) {
                if (item.getSubject() != null && !item.getSubject().isBlank() && item.getMarks() != null) {
                    AcademicMark mark = new AcademicMark();
                    mark.setSubject(item.getSubject().trim());
                    mark.setMarks(item.getMarks());
                    mark.setSemester(item.getSemester() != null ? item.getSemester() : 1);
                    academicService.addMark(saved.getId(), mark);
                }
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(new StudentResponse(saved));
    }

    @PutMapping("/{studentId}")
    public StudentResponse updateStudent(
            @PathVariable String studentId,
            @RequestBody UpdateStudentRequest request) {
        return new StudentResponse(studentService.updateStudent(studentId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
