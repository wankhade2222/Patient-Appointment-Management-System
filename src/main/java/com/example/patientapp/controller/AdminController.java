package com.example.patientapp.controller;
 
import com.example.patientapp.dto.RegisterRequest;

import com.example.patientapp.dto.UpdateAdminRequest;

import com.example.patientapp.model.Admin;

import com.example.patientapp.model.Doctor;

import com.example.patientapp.model.Logs;

import com.example.patientapp.model.Patient;

import com.example.patientapp.service.AdminService;
 
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
 
import java.util.List;
 
 

@RestController

@RequestMapping("/api/admins")

public class AdminController {
 
    private final AdminService adminService;
 
    public AdminController(AdminService adminService) {

        this.adminService = adminService;

    }
 
    

    //view logs

    @GetMapping("/logs")

    public ResponseEntity<List<Logs>> getAllLogs() {

        return ResponseEntity.ok(adminService.getAllLogs());

    }


    @GetMapping

    public ResponseEntity<List<Admin>> getAllAdmins() {

        return ResponseEntity.ok(adminService.getAllAdmins());

    }
 
  //Patient

    @GetMapping("/patients")

    public ResponseEntity<List<Patient>> getAllPatients() {

        return ResponseEntity.ok(adminService.getAllPatients());

    }
 
    

    @DeleteMapping("/patients/{id}")

    public ResponseEntity<String> deletePatient(@PathVariable Long id, @RequestParam String adminEmail) {

        adminService.deletePatient(id,adminEmail);

        return ResponseEntity.ok("Patient " + id + " and all their appointments have been deleted.");

    }
 
    // ---- Doctor management ----
 
    

    @GetMapping("/doctors")

    public ResponseEntity<List<Doctor>> getAllDoctors() {

        return ResponseEntity.ok(adminService.getAllDoctors());

    }

    @GetMapping("/pendingdoctors")

    public ResponseEntity<List<Doctor>> getpendingDoctors() {

        return ResponseEntity.ok(adminService.getPendingDoctors());

    }

    @DeleteMapping("/doctors/{id}")

    public ResponseEntity<String> deleteDoctor(@PathVariable Long id,@RequestParam String adminEmail) {

        adminService.deleteDoctor(id,adminEmail);

        return ResponseEntity.ok(

                "Doctor " + id + ", their appointments, and blocked slots have been deleted."

        );

    }

    @PutMapping("/doctors/approve/{id}")

    public ResponseEntity<String> approveDoctor(@PathVariable Long id) {

    	adminService.approveDoctor(id);

    	return ResponseEntity.ok("Doctor "+id+" is approved");

    }

    @PutMapping("/doctors/reject/{id}")

    public ResponseEntity<String> rejectDoctor(@PathVariable Long id) {

    	adminService.rejectDoctor(id);

        return ResponseEntity.ok("Doctor "+id+" is rejected");

    }


//    Admin

    @PutMapping("/{id}")

    public ResponseEntity<Admin> updateAdmin(

            @PathVariable Long id,

            @RequestBody UpdateAdminRequest request,

            @RequestParam String adminEmail) {

        return ResponseEntity.ok(adminService.updateAdmin(id, request,adminEmail));

    }
 
    @DeleteMapping("/{id}")

    public ResponseEntity<String> deleteAdmin(@PathVariable Long id, @RequestParam String adminEmail) {

        adminService.deleteAdmin(id,adminEmail);

        return ResponseEntity.ok("Admin account " + id + " has been deleted.");

    }

}
 