package com.example.patientapp.repository;
 
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
 
import com.example.patientapp.model.Prescription;
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    //  get all prescriptions of a patient
    List<Prescription> findByPatientPatientId(Long patientId);
    // used to delete and update a prescription
    Optional<Prescription> findByPrescriptionIdAndDoctorDoctorId(Long id, Long doctorId);
    // check if prescription already exists for a appointment
    boolean existsByAppointmentAppointmentId(Long appointmentId);
    
    void deleteByPatient_PatientId(long patientId);
    
    void deleteByDoctor_DoctorId(long doctorId);
}