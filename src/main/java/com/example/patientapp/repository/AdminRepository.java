package com.example.patientapp.repository;
 
import com.example.patientapp.model.Admin;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;
 
import java.util.Optional;
 
@Repository

public interface AdminRepository extends JpaRepository<Admin, Long> {
 
    Optional<Admin> findByEmail(String email);

    boolean existsByEmail(String email);

}
 