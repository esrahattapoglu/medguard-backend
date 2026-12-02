package com.medguard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "patient", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @NotBlank
    @NotEmpty
    @Size(max = 100)
    @Column(name = "first_name")
    private String firstName;

    @NotNull
    @NotBlank
    @NotEmpty
    @Size(max = 100)
    @Column(name = "last_name")
    private String lastName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    private Double weight;

    @Size(max = 10)
    private String gender;

    @Size(max = 20)
    @Column(name = "phone_number")
    private String phoneNumber;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToMany
    @JoinTable(
            name = "patient_disease",
            schema = "medguard",
            joinColumns = @JoinColumn(name = "patient_id"),
            inverseJoinColumns = @JoinColumn(name = "disease_id")
    )
    @ToString.Exclude
    private Set<Disease> diseases = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "patient_herbal",
            schema = "medguard",
            joinColumns = @JoinColumn(name = "patient_id"),
            inverseJoinColumns = @JoinColumn(name = "herbal_supplement_id")
    )
    @ToString.Exclude
    private Set<HerbalSupplement> herbalSupplements = new HashSet<>();

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Appointment> appointments = new ArrayList<>();

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Prescription> prescriptions = new ArrayList<>();

    public void addDisease(Disease disease) {
        this.diseases.add(disease);
    }

    public void removeDisease(Disease disease) {
        this.diseases.remove(disease);
    }

    public void addHerbalSupplement(HerbalSupplement herbalSupplement) {
        this.herbalSupplements.add(herbalSupplement);
    }

    public void removeHerbalSupplement(HerbalSupplement herbalSupplement) {
        this.herbalSupplements.remove(herbalSupplement);
    }

    public void addAppointment(Appointment appointment) {
        this.appointments.add(appointment);
    }

    public void removeAppointment(Appointment appointment) {
        this.appointments.remove(appointment);
    }

    public void addPrescription(Prescription prescription) {
        this.prescriptions.add(prescription);
    }

    public void removePrescription(Prescription prescription) {
        this.prescriptions.remove(prescription);
    }
}
