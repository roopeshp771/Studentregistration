package com.campusconnect.controller;

import com.campusconnect.dto.AcademicMarkRequest;
import com.campusconnect.dto.AcademicMarkResponse;
import com.campusconnect.model.AcademicMark;
import com.campusconnect.model.Student;
import com.campusconnect.service.AcademicService;
import com.campusconnect.service.StudentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academics")
public class AcademicController {

    private final AcademicService academicService;
    private final StudentService studentService;

    public AcademicController(
            AcademicService academicService,
            StudentService studentService) {
        this.academicService = academicService;
        this.studentService = studentService;
    }

    @GetMapping("/{studentId}")
    public List<AcademicMarkResponse> getMarks(@PathVariable String studentId) {
        Student student = studentService.getStudentByIdentifier(studentId);
        return academicService.getMarks(student.getId())
                .stream()
                .map(AcademicMarkResponse::new)
                .toList();
    }

    @PostMapping("/{studentId}")
    public ResponseEntity<AcademicMarkResponse> addMark(
            @PathVariable String studentId,
            @RequestBody AcademicMarkRequest request) {
        if (request.getSubject() == null || request.getSubject().isBlank() || request.getMarks() == null) {
            throw new IllegalArgumentException("Subject and marks are required");
        }
        Student student = studentService.getStudentByIdentifier(studentId);
        AcademicMark mark = new AcademicMark();
        mark.setSubject(request.getSubject().trim());
        mark.setMarks(request.getMarks());
        mark.setSemester(request.getSemester() != null ? request.getSemester() : 1);

        AcademicMark saved = academicService.addMark(student.getId(), mark);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AcademicMarkResponse(saved));
    }
}
