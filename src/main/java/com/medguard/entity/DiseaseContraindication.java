package com.medguard.entity;

import com.medguard.enums.SeverityLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "disease_contraindication", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class DiseaseContraindication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "disease_id", nullable = false)
    private Disease disease;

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
}
