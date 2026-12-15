package com.example.simpleattendance;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Attendance {
    @DocumentId
    private String id;
    private String name;
    private String status;
    @ServerTimestamp
    private Date createdAt;

    // Required empty constructor for Firestore
    public Attendance() {}

    public Attendance(String name, String status) {
        this.name = name;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
