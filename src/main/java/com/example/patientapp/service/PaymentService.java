package com.example.patientapp.service;

import com.example.patientapp.dto.CreateOrderRequest;

import com.example.patientapp.dto.PaymentCallbackRequest;

import com.example.patientapp.dto.PaymentResponse;

import com.example.patientapp.model.Appointment;

import com.example.patientapp.model.Payment;

import com.example.patientapp.model.PaymentStatus;

import com.example.patientapp.repository.AppointmentRepository;

import com.example.patientapp.repository.PaymentRepository;

import com.razorpay.Order;

import com.razorpay.RazorpayClient;

import com.razorpay.RazorpayException;

import com.razorpay.Utils;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import java.util.List;

import java.util.stream.Collectors;

@Service

public class PaymentService {

    private final PaymentRepository paymentRepository;

    private final AppointmentRepository appointmentRepository;

    private final RazorpayClient razorpayClient;

    @Value("${razorpay.key.id}")

    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")

    private String razorpayKeySecret;

    public PaymentService(PaymentRepository paymentRepository,

                          AppointmentRepository appointmentRepository,

                          RazorpayClient razorpayClient) {

        this.paymentRepository = paymentRepository;

        this.appointmentRepository = appointmentRepository;

        this.razorpayClient = razorpayClient;

    }

    // ----- Create Razorpay Order ------

    // Creates a Razorpay order for the given appointment and persists it.

      //Steps:

       //1. Find the appointment by ID

       //2. Build a Razorpay order request with amount, currency, receipt

       //3. Call Razorpay API to create the order

       //4. Save the Payment entity with status CREATED

    public PaymentResponse createOrder(CreateOrderRequest req) {

        Appointment appointment = appointmentRepository.findById(req.getAppointmentId())

                .orElseThrow(() -> new RuntimeException("Appointment not found: " + req.getAppointmentId()));

        // Check if a payment already exists for this appointment

        paymentRepository.findByAppointment_AppointmentId(req.getAppointmentId())

                .ifPresent(existing -> {

                    throw new RuntimeException("Payment already exists for appointment: " + req.getAppointmentId()

                            + " with order ID: " + existing.getRazorpayOrderId());

                });

        String currency = (req.getCurrency() != null && !req.getCurrency().isBlank())

                ? req.getCurrency() : "INR";

        try {

            // Build the Razorpay order request

            JSONObject orderRequest = new JSONObject();

            orderRequest.put("amount", req.getAmount());       // amount in paise

            orderRequest.put("currency", currency);

            orderRequest.put("receipt", "appt_" + req.getAppointmentId());

            // Call Razorpay API

            Order razorpayOrder = razorpayClient.orders.create(orderRequest);

            // Persist in our database

            Payment payment = new Payment();

            payment.setAppointment(appointment);

            payment.setRazorpayOrderId(razorpayOrder.get("id"));

            payment.setAmount(req.getAmount());

            payment.setCurrency(currency);

            payment.setStatus(PaymentStatus.CREATED);

            payment.setCreatedAt(LocalDateTime.now());

            payment.setUpdatedAt(LocalDateTime.now());

            return PaymentResponse.from(paymentRepository.save(payment));

        } catch (RazorpayException e) {

            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage());

        }

    }

    // ----- Get Order Details -----

     // Fetches payment details by Razorpay order ID.

    public PaymentResponse getOrderByOrderId(String orderId) {

        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)

                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));

        return PaymentResponse.from(payment);

    }

     // ----- Checkout HTML Page -----


     // Returns an HTML page embedding Razorpay checkout.js for the given appointment.

     // This page opens the Razorpay payment dialog when loaded in a browser.

    public String getCheckoutPage(Long appointmentId) {

        Payment payment = paymentRepository.findByAppointment_AppointmentId(appointmentId)

                .orElseThrow(() -> new RuntimeException(

                        "No payment order found for appointment: " + appointmentId

                                + ". Create an order first via POST /payments/order/create"));

        Appointment appointment = payment.getAppointment();

        return "<!DOCTYPE html>\n"

                + "<html lang=\"en\">\n"

                + "<head>\n"

                + "    <meta charset=\"UTF-8\">\n"

                + "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"

                + "    <title>Payment Checkout</title>\n"

                + "    <script src=\"https://checkout.razorpay.com/v1/checkout.js\"></script>\n"

                + "</head>\n"

                + "<body>\n"

                + "    <h2>Processing Payment...</h2>\n"

                + "    <p>Appointment ID: " + appointmentId + "</p>\n"

                + "    <p>Patient: " + appointment.getPatient().getName() + "</p>\n"

                + "    <p>Doctor: " + appointment.getDoctor().getName() + "</p>\n"

                + "    <p>Amount: &#8377;" + (payment.getAmount() / 100.0) + "</p>\n"

                + "    <script>\n"

                + "        var options = {\n"

                + "            'key': '" + razorpayKeyId + "',\n"

                + "            'amount': '" + payment.getAmount() + "',\n"

                + "            'currency': '" + payment.getCurrency() + "',\n"

                + "            'name': 'Patient Appointment Management',\n"

                + "            'description': 'Appointment #" + appointmentId + "',\n"

                + "            'order_id': '" + payment.getRazorpayOrderId() + "',\n"

                + "            'handler': function (response) {\n"

                + "                fetch('/payments/store', {\n"

                + "                    method: 'POST',\n"

                + "                    headers: {'Content-Type': 'application/json'},\n"

                + "                    body: JSON.stringify({\n"

                + "                        razorpay_order_id: response.razorpay_order_id,\n"

                + "                        razorpay_payment_id: response.razorpay_payment_id,\n"

                + "                        razorpay_signature: response.razorpay_signature\n"

                + "                    })\n"

                + "                })\n"

                + "                .then(res => res.json())\n"

                + "                .then(data => {\n"

                + "                    document.body.innerHTML = '<h2>Payment Successful!</h2>'\n"

                + "                        + '<p>Payment ID: ' + data.razorpayPaymentId + '</p>'\n"

                + "                        + '<p>Order ID: ' + data.razorpayOrderId + '</p>'\n"

                + "                        + '<p>Status: ' + data.status + '</p>';\n"

                + "                })\n"

                + "                .catch(err => {\n"

                + "                    document.body.innerHTML = '<h2>Payment verification failed</h2>'\n"

                + "                        + '<p>' + err + '</p>';\n"

                + "                });\n"

                + "            },\n"

                + "            'prefill': {\n"

                + "                'name': '" + appointment.getPatient().getName() + "',\n"

                + "                'email': '" + appointment.getPatient().getEmail() + "'\n"

                + "            },\n"

                + "            'theme': {\n"

                + "                'color': '#3399cc'\n"

                + "            }\n"

                + "        };\n"

                + "        var rzp = new Razorpay(options);\n"

                + "        rzp.open();\n"

                + "    </script>\n"

                + "</body>\n"

                + "</html>";

    }

     // — Store & Verify Payment —

     //Verifies the Razorpay payment signature and updates payment status.

     //Steps:

     //1. Find the payment by Razorpay order ID

     //2. Verify the HMAC SHA256 signature using Razorpay SDK utility

     //3. Update payment status to PAID (or FAILED if verification fails)

    public PaymentResponse storePayment(PaymentCallbackRequest req) {

        Payment payment = paymentRepository.findByRazorpayOrderId(req.getRazorpay_order_id())

                .orElseThrow(() -> new RuntimeException(

                        "Payment not found for order: " + req.getRazorpay_order_id()));
 
        try {

            // Case 1: Razorpay did not send paymentId or signature → FAILED

            if (req.getRazorpay_payment_id() == null || req.getRazorpay_signature() == null) {

                payment.setStatus(PaymentStatus.FAILED);

            } else {

                // Case 2: Verify signature

                JSONObject attributes = new JSONObject();

                attributes.put("razorpay_order_id", req.getRazorpay_order_id());

                attributes.put("razorpay_payment_id", req.getRazorpay_payment_id());

                attributes.put("razorpay_signature", req.getRazorpay_signature());
 
                boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);
 
                if (isValid) {

                    payment.setRazorpayPaymentId(req.getRazorpay_payment_id());

                    payment.setRazorpaySignature(req.getRazorpay_signature());

                    payment.setStatus(PaymentStatus.PAID);

                } else {

                    payment.setStatus(PaymentStatus.FAILED);

                }

            }

        } catch (RazorpayException e) {

            payment.setStatus(PaymentStatus.FAILED);

        }
 
        payment.setUpdatedAt(LocalDateTime.now());

        return PaymentResponse.from(paymentRepository.save(payment));

    }
 


    // ------ Payment History -----

     // Returns all payments for a patient, ordered newest first.

     // Traverses: Payment -> Appointment -> Patient via the JPA relationship.

    public List<PaymentResponse> getPaymentHistory(Long patientId) {

        return paymentRepository.findByAppointment_Patient_PatientIdOrderByCreatedAtDesc(patientId)

                .stream()

                .map(PaymentResponse::from)

                .collect(Collectors.toList());

    }


// ------ Doctor Payment View -----

    public List<PaymentResponse> getPaymentsByDoctorId(Long doctorId) {

        return paymentRepository.findByAppointment_Doctor_DoctorIdOrderByCreatedAtDesc(doctorId)

                .stream()

                .map(PaymentResponse::from)

                .collect(Collectors.toList());

    }


// ------ Refund Payment ------

    //

    // Steps:

    // 1. Fetch the Razorpay payment using paymentId

    // 2. Build refund request (amount + reason)

    // 3. Call Razorpay refund API

    // 4. Update DB with refund details and status REFUNDED

    // 5. Return PaymentResponse

    //

    public PaymentResponse refundPayment(String paymentId, String reason) {

        try {

            // Fetch payment from Razorpay

            com.razorpay.Payment razorpayPayment = razorpayClient.payments.fetch(paymentId);
 
            // Build refund request

            JSONObject refundRequest = new JSONObject();

            refundRequest.put("payment_id", paymentId);

            refundRequest.put("amount", ((Number) razorpayClient.payments.fetch(paymentId).get("amount")).intValue());

// cast properly

            refundRequest.put("notes", new JSONObject().put("reason", reason != null ? reason : "No reason provided"));
 
            // Call Razorpay refund API

            com.razorpay.Refund refund = razorpayClient.refunds.create(refundRequest);
 
            // Update DB

            Payment paymentEntity = paymentRepository.findByRazorpayPaymentId(paymentId)

                    .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));
 
            paymentEntity.setStatus(PaymentStatus.REFUNDED);

            paymentEntity.setUpdatedAt(LocalDateTime.now());

            paymentEntity.setRefundId(refund.get("id"));

            paymentEntity.setRefundReason(reason);

            paymentEntity.setRefundedAt(LocalDateTime.now());
 
            return PaymentResponse.from(paymentRepository.save(paymentEntity));
 
        } catch (Exception e) {

            throw new RuntimeException("Refund failed: " + e.getMessage(), e);

        }

    }
 
 
}
 