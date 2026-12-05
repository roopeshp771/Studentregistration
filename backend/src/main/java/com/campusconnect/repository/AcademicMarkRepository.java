package com.campusconnect.repository;

import com.campusconnect.model.AcademicMark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AcademicMarkRepository
        extends JpaRepository<AcademicMark, Long> {

    List<AcademicMark> findByStudentId(Long studentId);
}