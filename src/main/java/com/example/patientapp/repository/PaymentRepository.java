package com.example.patientapp.repository;

import com.example.patientapp.model.Payment;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;
 
import java.util.List;

import java.util.Optional;

@Repository

public interface PaymentRepository extends JpaRepository<Payment, Long> {

	//Payments search using RazorpayOrderId

	Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
 
    // Find all payments using Appointment_Id 

    Optional<Payment> findByAppointment_AppointmentId(Long appointmentId);
 
    // All payments for a patient (via appointment -> patient), newest first

    List<Payment> findByAppointment_Patient_PatientIdOrderByCreatedAtDesc(Long patientId);

// All payments for a doctor (via appointment -> doctor), newest first

    List<Payment> findByAppointment_Doctor_DoctorIdOrderByCreatedAtDesc(Long doctorId);
 
    Optional<Payment> findByRazorpayPaymentId(String paymentId);
 
}

 