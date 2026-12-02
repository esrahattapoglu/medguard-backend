package com.medguard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "drug", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class Drug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @NotBlank
    @NotEmpty
    @Size(max = 150)
    private String name;

    @Size(max = 100)
    @Column(name = "brand_name")
    private String brandName;

    @Size(max = 100)
    private String category;

    @Size(max = 500)
    private String description;

    @Size(max = 200)
    @Column(name = "storage_condition")
    private String storageCondition;

    @OneToOne(mappedBy = "drug")
    private CYP450Profile cyp450Profile;

    @ManyToOne
    @JoinColumn(name = "active_ingredient_id")
    private ActiveIngredient activeIngredient;
}
