package com.example.patientapp.controller;
 
import com.example.patientapp.model.Prescription;
import com.example.patientapp.repository.PrescriptionRepository;
import com.example.patientapp.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
import java.util.Map;
 
@RestController
@RequestMapping("/api/prescriptions")
//@CrossOrigin(origins = "*")
public class PrescriptionController {
	
	@Autowired
    private PrescriptionRepository prescriptionRepository;
 
    @Autowired
    private PrescriptionService prescriptionService;
 
    // add prescription
    @PostMapping()
    public Prescription addPrescription(
            @RequestBody Prescription prescription,
            @RequestParam Long doctorId,
            @RequestParam Long appointmentId) {
 
        return prescriptionService.addPrescription(
                prescription,
                doctorId,
                appointmentId
        );
    }
 
    // get all prescription of a patient
    @GetMapping("/patient/{patientId}")
    public List<Prescription> getAllPrescriptions(
            @PathVariable Long patientId) {
 
        return prescriptionService.getAllPrescriptions(patientId);
    }
 
    // get single prescription
    @GetMapping("/{id}")
    public Prescription getPrescription(
            @PathVariable("id") Long prescriptionId) {
 
        return prescriptionService.getPrescription(prescriptionId);
    }
 
    // delete prescription
    @DeleteMapping("/{id}")
    public String deletePrescription(
            @PathVariable("id") Long prescriptionId,
            @RequestParam Long doctorId) {
 
        prescriptionService.deletePrescription(prescriptionId, doctorId);
        return "Prescription deleted successfully";
    }
 
    // update prescription
    @PutMapping("/{id}")
    public Prescription updatePrescription(
            @PathVariable("id") Long prescriptionId,
            @RequestParam Long doctorId,
            @RequestBody Prescription prescription) {
 
        return prescriptionService.updatePrescription(
                prescriptionId,
                doctorId,
                prescription
        );
    }
// Fetch prescription data for update form verification
    @GetMapping("/edit/{prescriptionId}/{doctorId}")
    public ResponseEntity<Prescription> getPrescriptionForUpdate(
            @PathVariable Long prescriptionId,
            @PathVariable Long doctorId) {
        
        return prescriptionRepository.findByPrescriptionIdAndDoctorDoctorId(prescriptionId, doctorId)
                .map(prescription -> ResponseEntity.ok().body(prescription))
                .orElse(ResponseEntity.notFound().build());
    }
}