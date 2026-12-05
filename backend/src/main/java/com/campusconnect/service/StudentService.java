package com.campusconnect.service;

import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.dto.UpdateStudentRequest;
import com.campusconnect.model.Student;
import com.campusconnect.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register student
    public Student register(RegisterRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String studentId = request.getStudentId();
        if (studentId == null || studentId.isBlank()) {
            studentId = generateStudentId();
        } else {
            studentId = studentId.trim();
        }

        if (repository.existsByStudentId(studentId)) {
            throw new IllegalArgumentException("Student ID already exists");
        }

        String email = request.getEmail().trim();
        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        Student student = new Student();
        student.setStudentId(studentId);
        student.setName(request.getName());
        student.setEmail(email);

        // Encrypt password before saving
        student.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        student.setPhone(request.getPhone());
        student.setDob(request.getDob());
        student.setGender(request.getGender());
        student.setCollege(request.getCollege());
        student.setDepartment(request.getDepartment());
        student.setCourse(request.getCourse());
        student.setYear(request.getYear());
        student.setCity(request.getCity());

        return repository.save(student);
    }

    private String generateStudentId() {
        long nextNumber = repository.count() + 1;
        String candidate;
        do {
            candidate = String.format("CC%06d", nextNumber);
            nextNumber++;
        } while (repository.existsByStudentId(candidate));
        return candidate;
    }

    // Get all students
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // Get student by student ID
    public Student getStudent(String studentId) {
        return repository.findByStudentId(studentId)
            .orElseThrow(() ->
                new RuntimeException("Student not found"));
    }

    // Resolve by either CC/string studentId or numeric primary key
    public Student getStudentByIdentifier(String identifier) {
        return repository.findByStudentId(identifier)
            .or(() -> repository.findByStudentId(identifier.toUpperCase()))
            .or(() -> {
                try {
                    return repository.findById(Long.parseLong(identifier));
                } catch (NumberFormatException ex) {
                    return java.util.Optional.empty();
                }
            })
            .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    // Update student profile
    public Student updateStudent(String studentId, UpdateStudentRequest request) {
        Student student = getStudentByIdentifier(studentId);

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String newEmail = request.getEmail().trim();
            if (!newEmail.equalsIgnoreCase(student.getEmail()) && repository.existsByEmail(newEmail)) {
                throw new IllegalArgumentException("Email already exists");
            }
            student.setEmail(newEmail);
        }

        if (request.getName() != null) student.setName(request.getName().trim());
        if (request.getPhone() != null) student.setPhone(request.getPhone().trim());
        if (request.getCity() != null) student.setCity(request.getCity().trim());
        if (request.getCollege() != null) student.setCollege(request.getCollege().trim());
        if (request.getDepartment() != null) student.setDepartment(request.getDepartment());
        if (request.getCourse() != null) student.setCourse(request.getCourse());
        if (request.getYear() != null) student.setYear(request.getYear());
        if (request.getDob() != null) student.setDob(request.getDob());
        if (request.getGender() != null) student.setGender(request.getGender());

        return repository.save(student);
    }

    // Delete student
    public void deleteStudent(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Student not found");
        }

        repository.deleteById(id);
    }
}
