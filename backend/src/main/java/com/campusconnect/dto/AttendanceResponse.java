package com.campusconnect.dto;

import com.campusconnect.model.Attendance;
import java.time.LocalDate;

public class AttendanceResponse {

    private Long id;
    private LocalDate date;
    private String status;

    public AttendanceResponse(Attendance attendance) {
        this.id = attendance.getId();
        this.date = attendance.getDate();
        this.status = attendance.getStatus();
    }

    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
}
