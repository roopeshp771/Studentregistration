package com.campusconnect.dto;

import com.campusconnect.model.Student;

public class StudentResponse {

    private Long id;
    private String studentId;
    private String name;
    private String email;
    private String phone;
    private String dob;
    private String gender;
    private String college;
    private String department;
    private String course;
    private Integer year;
    private String city;

    public StudentResponse(Student student) {
        this.id = student.getId();
        this.studentId = student.getStudentId();
        this.name = student.getName();
        this.email = student.getEmail();
        this.phone = student.getPhone();
        this.dob = student.getDob();
        this.gender = student.getGender();
        this.college = student.getCollege();
        this.department = student.getDepartment();
        this.course = student.getCourse();
        this.year = student.getYear();
        this.city = student.getCity();
    }

    public Long getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getDob() { return dob; }
    public String getGender() { return gender; }
    public String getCollege() { return college; }
    public String getDepartment() { return department; }
    public String getCourse() { return course; }
    public Integer getYear() { return year; }
    public String getCity() { return city; }
}
