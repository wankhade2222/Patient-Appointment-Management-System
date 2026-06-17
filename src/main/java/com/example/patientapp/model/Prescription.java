package com.example.patientapp.model;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
@Entity
@Table(name = "prescription")
@Data
public class Prescription {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "six_digit_gen")
	@SequenceGenerator(
	    name = "six_digit_gen",
	    sequenceName = "six_digit_seq",
	    initialValue = 100000,
	    allocationSize = 1
	)
    private Long prescriptionId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", nullable = false)
    @JsonIgnoreProperties({"password"})
    private Patient patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    @JsonIgnoreProperties({"availability"})
    private Doctor doctor;
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "appointment_id", nullable = false)
    @JsonIgnoreProperties({"patient", "doctor"})
    private Appointment appointment;
    private Integer age;
    private String diagnosis;
    @Column(columnDefinition = "TEXT") // Tells SQL to give this column large space for notes
    private String remarks;
    private LocalDate prescribedDate;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL,orphanRemoval=true)
    @JsonManagedReference
    private List<PrescriptionItem> items;
}
 