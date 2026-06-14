package com.example.patientapp.repository;

import com.example.patientapp.model.Doctor;
import com.example.patientapp.model.DoctorStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByEmail(String email);
    
    boolean existsByEmail(String email);
    List<Doctor> findByStatus(DoctorStatus status);
}