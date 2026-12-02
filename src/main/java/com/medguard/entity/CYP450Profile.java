package com.medguard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "cyp450_profile", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class CYP450Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "metabolized_by")
    @Size(max = 100)
    private String metabolizedBy;

    @Column(name = "inhibits")
    @Size(max = 100)
    private String inhibits;

    @Column(name = "induces")
    @Size(max = 100)
    private String induces;

    @OneToOne
    @JoinColumn(name = "drug_id")
    private Drug drug;
}
