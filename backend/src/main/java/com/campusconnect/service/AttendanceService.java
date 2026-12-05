
package com.campusconnect.service;

import com.campusconnect.model.Attendance;
import com.campusconnect.model.Student;

import com.campusconnect.repository.AttendanceRepository;
import com.campusconnect.repository.StudentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository) {

        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
    }

    // Get student attendance
    public List<Attendance> getAttendance(Long studentId) {

        return attendanceRepository.findByStudentId(studentId);
    }

    // Add attendance
    public Attendance addAttendance(
            Long studentId,
            Attendance attendance) {

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() ->
                new RuntimeException("Student not found"));

        attendance.setStudent(student);

        return attendanceRepository.save(attendance);
    }
}
