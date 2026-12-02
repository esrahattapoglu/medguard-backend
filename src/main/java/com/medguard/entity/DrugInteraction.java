package com.medguard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "drug_interaction", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class DrugInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "drug1_id", nullable = false)
    private Drug drug1;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "drug2_id", nullable = false)
    private Drug drug2;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "severity_level", nullable = false)
    private com.medguard.enums.SeverityLevel severityLevel;

    @Size(max = 500)
    private String description;

    @Size(max = 500)
    private String mechanism;
}
