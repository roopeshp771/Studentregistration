package com.campusconnect.dto;

import com.campusconnect.model.AcademicMark;

public class AcademicMarkResponse {

    private Long id;
    private String subject;
    private Integer marks;
    private Integer semester;

    public AcademicMarkResponse(AcademicMark mark) {
        this.id = mark.getId();
        this.subject = mark.getSubject();
        this.marks = mark.getMarks();
        this.semester = mark.getSemester();
    }

    public Long getId() { return id; }
    public String getSubject() { return subject; }
    public Integer getMarks() { return marks; }
    public Integer getSemester() { return semester; }
}
