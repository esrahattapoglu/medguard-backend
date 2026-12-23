package com.medguard.entity;

import com.medguard.enums.PrescriptionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prescription", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Size(max = 500)
    private String notes;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Size(max = 500)
    @Column(name = "override_reason")
    private String overrideReason;

    // YENİ: reçetenin durumu. Eski kayıtlarda boş (null) olabilir, onlar ACTIVE sayılır.
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PrescriptionStatus status;

    // YENİ: tedavinin son günü. Boşsa süresiz (iptal edilene kadar aktif).
    @Column(name = "end_date")
    private LocalDate endDate;

    // YENİ: iptal bilgileri (kim, ne zaman, neden)
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Size(max = 150)
    @Column(name = "cancelled_by")
    private String cancelledBy;

    @Size(max = 500)
    @Column(name = "cancel_reason")
    private String cancelReason;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<PrescriptionItem> items = new ArrayList<>();

    public void addItem(PrescriptionItem item) {
        this.items.add(item);
    }

    public void removeItem(PrescriptionItem item) {
        this.items.remove(item);
    }

    // YENİ: bugünkü gerçek durum.
    // İptal edildiyse CANCELLED; süresi geçtiyse COMPLETED; değilse ACTIVE.
    public PrescriptionStatus getEffectiveStatus() {
        if (status == PrescriptionStatus.CANCELLED) return PrescriptionStatus.CANCELLED;
        if (status == PrescriptionStatus.COMPLETED) return PrescriptionStatus.COMPLETED;
        if (endDate != null && endDate.isBefore(LocalDate.now())) return PrescriptionStatus.COMPLETED;
        return PrescriptionStatus.ACTIVE;
    }
}