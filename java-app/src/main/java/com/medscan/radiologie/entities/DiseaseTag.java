package com.medscan.radiologie.entities;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiseaseTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;        // e.g. "Pneumonia", "Normal", "Viral Infection"
    private String description;

    // @ManyToMany inverse side
    @ManyToMany(mappedBy = "diseaseTags")
    private List<XRayScan> scans;
}