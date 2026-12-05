
package com.campusconnect.service;

import com.campusconnect.model.AcademicMark;
import com.campusconnect.model.Student;

import com.campusconnect.repository.AcademicMarkRepository;
import com.campusconnect.repository.StudentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AcademicService {

    private final AcademicMarkRepository marksRepository;
    private final StudentRepository studentRepository;

    public AcademicService(
            AcademicMarkRepository marksRepository,
            StudentRepository studentRepository) {

        this.marksRepository = marksRepository;
        this.studentRepository = studentRepository;
    }

    // Get academic marks
    public List<AcademicMark> getMarks(Long studentId) {

        return marksRepository.findByStudentId(studentId);
    }

    // Add academic marks
    public AcademicMark addMark(
            Long studentId,
            AcademicMark mark) {

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() ->
                new RuntimeException("Student not found"));

        mark.setStudent(student);

        return marksRepository.save(mark);
    }
}
