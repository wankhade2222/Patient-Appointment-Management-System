package com.example.patientapp.controller;
 
import com.example.patientapp.dto.BlockSlotRequest;

import com.example.patientapp.dto.DoctorScheduleResponse;

import com.example.patientapp.model.BlockedSlot;

import com.example.patientapp.model.Doctor;

import com.example.patientapp.service.DoctorService;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
 
import java.util.List;

import java.util.Map;
 
/*

  Doctor self-service operations.

  Register / login -> AuthController (/api/auth/...)

  Full endpoint map:

    GET    /api/doctors                        list all doctors

    POST   /api/doctors                        add a doctor (admin use) (uses Auth)

    PUT    /api/doctors/{id}/availability      update working hours

    GET    /api/doctors/{id}/schedule/today    today's appointments (ordered by time)

    GET    /api/doctors/{id}/blocked-slots/today today's blocked slots

    POST   /api/doctors/{id}/blocked-slots     block a specific slot (with reason)

    DELETE /api/doctors/{id}/blocked-slots     unblock a slot

*/
 

@RestController

@RequestMapping("/api/doctors")

public class DoctorController {
 
    private final DoctorService doctorService;
 
    public DoctorController(DoctorService doctorService) {

        this.doctorService = doctorService;

    }
 
    // — List / Add ————————————————————————————————————————————
 
    // GET /api/doctors

    @GetMapping

    public ResponseEntity<List<Doctor>> getAllDoctors() {

        return ResponseEntity.ok(doctorService.getAllDoctors());

    }
 
    @PostMapping

    public ResponseEntity<Doctor> addDoctor(@RequestBody Doctor doctor) {

        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.addDoctor(doctor));

    }
 
    // — Availability ——————————————————————————————————————————
 
    /*

      PUT /api/doctors/{id}/availability

      Body: { "startTime": "09:00", "endTime": "17:00" }

     */

    @PutMapping("/{id}/availability")

    public ResponseEntity<Doctor> updateDoctorAvailability(

            @PathVariable Long id,

            @RequestBody Map<String, String> body) {
 
        Doctor updated = doctorService.updateDoctorAvailability(

                id, body.get("startTime"), body.get("endTime"));

        return ResponseEntity.ok(updated);

    }
 
    // — Schedule ——————————————————————————————————————————————
 
    /**

     * GET /api/doctors/{id}/schedule/today

     */

    @GetMapping("/{id}/schedule/today")

    public ResponseEntity<List<DoctorScheduleResponse>> getTodaySchedule(@PathVariable Long id) {

        return ResponseEntity.ok(doctorService.getTodaySchedule(id));

    }
 
    /**

     * GET /api/doctors/{id}/schedule

     */

    @GetMapping("/{id}/schedule")

    public ResponseEntity<List<DoctorScheduleResponse>> getFullSchedule(@PathVariable Long id) {

        return ResponseEntity.ok(doctorService.getFullSchedule(id));

    }
 
    // — Blocked slots —————————————————————————————————————————
 
    /**

     * GET /api/doctors/{id}/blocked-slots/today

     * Returns all blocked slots for the active doctor profile for today's date only.

     */

    @GetMapping("/{id}/blocked-slots/today")

    public ResponseEntity<List<BlockedSlot>> getTodayBlockedSlots(@PathVariable Long id) {

        List<BlockedSlot> todaySlots = doctorService.getTodayBlockedSlots(id);

        return ResponseEntity.ok(todaySlots);

    }
 
    /*

      POST /api/doctors/{id}/blocked-slots

      Body: { "date": "2026-06-15", "timeSlot": "10:00", "reason": "Lunch Break" }  

     */

    @PostMapping("/{id}/blocked-slots")

    public ResponseEntity<BlockedSlot> blockSlot(

            @PathVariable Long id,

            @RequestBody BlockSlotRequest request) {
 
        // 🟢 FIXED: Added request.getReason() as the 4th parameter to pass it to the service layer

        BlockedSlot blocked = doctorService.blockSlot(

                id, 

                request.getDate(), 

                request.getTimeSlot(), 

                request.getReason()

        );

        return ResponseEntity.status(HttpStatus.CREATED).body(blocked);

    }
 
    /**

     * DELETE /api/doctors/{id}/blocked-slots

     * Body: { "date": "2026-06-15", "timeSlot": "10:00" }

     */

    @DeleteMapping("/{id}/blocked-slots")

    public ResponseEntity<String> unblockSlot(

            @PathVariable Long id,

            @RequestBody BlockSlotRequest request) {
 
        doctorService.unblockSlot(id, request.getDate(), request.getTimeSlot());

        return ResponseEntity.ok("Slot " + request.getTimeSlot() + " on "

                + request.getDate() + " has been unblocked.");

    }

}
 