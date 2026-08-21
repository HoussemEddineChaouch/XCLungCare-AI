package com.medscan.radiologie.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class XRayScan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String imagePath;
    private String aiResult;
    private Double aiConfidence;
    @Column(columnDefinition = "TEXT")
    private String geminiExplanation;
    private String status;         // "PENDING", "ANALYZED", "REVIEWED"
    private LocalDateTime scanDate;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    @OneToOne(mappedBy = "xRayScan", cascade = CascadeType.ALL)
    private DiagnosisReport report;

    // @ManyToMany — XRayScan owns the join table
    @ManyToMany
    @JoinTable(
            name = "scan_disease_tags",
            joinColumns = @JoinColumn(name = "scan_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<DiseaseTag> diseaseTags;
}