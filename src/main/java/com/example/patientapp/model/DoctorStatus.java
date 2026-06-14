package com.example.patientapp.model;
 
public enum DoctorStatus{
    PENDING,      // Just registered, waiting for admin approval
    APPROVED,     // Admin approved — can login
    REJECTED      // Admin rejected — cannot login
}