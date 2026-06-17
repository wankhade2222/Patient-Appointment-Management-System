package com.example.patientapp.dto;
 
import com.example.patientapp.model.Payment;
import com.example.patientapp.model.PaymentStatus;
import lombok.Data;
 
import java.time.LocalDateTime;
 
@Data
public class PaymentResponse {
    private Long paymentId;
    private Long appointmentId;
    private String patientName;
    private String doctorName;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private Integer amount;
    private String currency;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
 
    /**
     * Converts a Payment entity to this DTO safely.
     * Called in PaymentService — never in the controller.
     */
    public static PaymentResponse from(Payment payment) {
        PaymentResponse res = new PaymentResponse();
        res.setPaymentId(payment.getPaymentId());
        res.setRazorpayOrderId(payment.getRazorpayOrderId());
        res.setRazorpayPaymentId(payment.getRazorpayPaymentId());
        res.setAmount(payment.getAmount());
        res.setCurrency(payment.getCurrency());
        res.setStatus(payment.getStatus());
        res.setCreatedAt(payment.getCreatedAt());
        res.setUpdatedAt(payment.getUpdatedAt());
        // Safe null-checks to prevent NullPointerExceptions during mapping
        if (payment.getAppointment() != null) {
            res.setAppointmentId(payment.getAppointment().getAppointmentId());
            if (payment.getAppointment().getPatient() != null) {
                res.setPatientName(payment.getAppointment().getPatient().getName());
            } else {
                res.setPatientName("Unknown Patient");
            }
            if (payment.getAppointment().getDoctor() != null) {
                res.setDoctorName(payment.getAppointment().getDoctor().getName());
            } else {
                res.setDoctorName("Unknown Doctor");
            }
        }
        return res;
    }
}