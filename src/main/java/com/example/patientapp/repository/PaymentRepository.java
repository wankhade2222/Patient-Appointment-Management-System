package com.example.patientapp.repository;
import com.example.patientapp.model.Payment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
 
import java.util.List;
import java.util.Optional;
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
	Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
 
    // SELECT * FROM payment WHERE appointmentId = ?
    Optional<Payment> findByAppointment_AppointmentId(Long appointmentId);
 
    // All payments for a patient (via appointment -> patient), newest first
    // SQL: SELECT p.* FROM payment p
    //      JOIN appointment a ON p.appointmentId = a.appointmentId
    //      WHERE a.patientId = ?
    //      ORDER BY p.createdAt DESC
    List<Payment> findByAppointment_Patient_PatientIdOrderByCreatedAtDesc(Long patientId);
    
    @Query(value = "SELECT p FROM Payment p " +
            "JOIN FETCH p.appointment a " +
            "JOIN FETCH a.patient pt " +
            "JOIN FETCH a.doctor d " +
            "ORDER BY p.createdAt DESC",
    countQuery = "SELECT count(p) FROM Payment p")
    Page<Payment> findAllPaymentsForAdmin(Pageable pageable);
}