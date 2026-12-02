package com.medguard.entity;

import com.medguard.enums.SeverityLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "herbal_drug_interaction", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class HerbalDrugInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "herbal_supplement_id", nullable = false)
    private HerbalSupplement herbalSupplement;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "drug_id", nullable = false)
    private Drug drug;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "severity_level", nullable = false)
    private SeverityLevel severityLevel;

    @Size(max = 500)
    private String description;

    @Size(max = 500)
    private String mechanism;
}
