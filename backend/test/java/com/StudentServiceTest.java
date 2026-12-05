
package com.campusconnect;

import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.model.Student;
import com.campusconnect.repository.StudentRepository;
import com.campusconnect.service.StudentService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentService studentService;

    @Test
    void testStudentRegistration() {

        RegisterRequest request = new RegisterRequest();

        request.setStudentId("STU101");
        request.setName("Rahul");
        request.setEmail("rahul@gmail.com");
        request.setPassword("123456");
        request.setPhone("9876543210");
        request.setDepartment("CSE");
        request.setCourse("B.Tech");
        request.setYear(1);

        when(repository.existsByStudentId("STU101"))
                .thenReturn(false);

        when(repository.existsByEmail("rahul@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("123456"))
                .thenReturn("encoded-password");

        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = studentService.register(request);

        assertEquals("STU101", result.getStudentId());
        assertEquals("Rahul", result.getName());
        assertEquals("encoded-password", result.getPassword());

        verify(repository).save(any(Student.class));
    }
}

