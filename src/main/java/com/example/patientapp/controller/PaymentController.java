package com.example.patientapp.controller;

import com.example.patientapp.dto.CreateOrderRequest;

import com.example.patientapp.dto.PaymentCallbackRequest;

import com.example.patientapp.dto.PaymentResponse;

import com.example.patientapp.service.PaymentService;

import org.springframework.http.HttpStatus;

import org.springframework.http.MediaType;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
 
import java.util.List;

@CrossOrigin (origins = "*")

@RestController

@RequestMapping("/payments")

public class PaymentController {

	private final PaymentService paymentService;
 
    public PaymentController(PaymentService paymentService) {

        this.paymentService = paymentService;

    }
 
    // ------- Create Order --------

     // Creates a Razorpay order and put it in the database.

     // Amount is in paise (₹500 = 50000). Currency defaults to INR

    @PostMapping("/order/create")

    public ResponseEntity<PaymentResponse> createOrder(@RequestBody CreateOrderRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)

                .body(paymentService.createOrder(request));

    }
 
    // ---------- Get Order Details --------
 
     // Fetches payment details by Razorpay order ID (e.g. order_xxxxxxxxxxxxxxx).

    @GetMapping("/order/{orderId}")

    public ResponseEntity<PaymentResponse> getOrder(@PathVariable String orderId) {

        return ResponseEntity.ok(paymentService.getOrderByOrderId(orderId));

    }
 
    // -------- Checkout Page ---------
 
     // Returns structured payment details for the given appointment.

     // Must create an order first via POST /payments/order/create.

    @GetMapping(value = "/checkout/{appointmentId}", produces = MediaType.TEXT_HTML_VALUE)

    public ResponseEntity<String> checkout(@PathVariable Long appointmentId) {

        return ResponseEntity.ok(paymentService.getCheckoutPage(appointmentId));

    }
 
    // -------- Store & Verify Payment --------
 
     //POST /payments/store

     //Verifies the Razorpay signature and stores the payment result.

    @PostMapping("/store")

    public ResponseEntity<PaymentResponse> storePayment(@RequestBody PaymentCallbackRequest request) {

        return ResponseEntity.ok(paymentService.storePayment(request));

    }
 
    // -------- Payment History -----------
 
    //Retrieves all payment records of a patient, ordered newest first.

    @GetMapping("/history/{patientId}")

    public ResponseEntity<List<PaymentResponse>> getPaymentHistory(@PathVariable Long patientId) {

        return ResponseEntity.ok(paymentService.getPaymentHistory(patientId));

    }


    @GetMapping("/doctor/{doctorId}")

    public ResponseEntity<List<PaymentResponse>> getPaymentsByDoctor(@PathVariable Long doctorId) {

        return ResponseEntity.ok(paymentService.getPaymentsByDoctorId(doctorId));

    }

// --- Refund Endpoint ---

    @PostMapping("/refund/{paymentId}")

    public ResponseEntity<PaymentResponse> refundPayment(

            @PathVariable String paymentId,

            @RequestBody(required = false) RefundRequest refundRequest) {
 
        String reason = (refundRequest != null) ? refundRequest.getReason() : null;

        return ResponseEntity.ok(paymentService.refundPayment(paymentId, reason));

    }
 
    // Simple DTO for request body

    public static class RefundRequest {

        private String reason;

        public String getReason() { return reason; }

        public void setReason(String reason) { this.reason = reason; }

    }

}

 