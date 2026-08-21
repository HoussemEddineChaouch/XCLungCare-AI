package com.medscan.radiologie.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String doctorNotes;
    @Column(columnDefinition = "TEXT")
    private String finalDiagnosis;
    private LocalDateTime validatedAt;

    // @OneToOne owning side — DiagnosisReport holds the FK
    @OneToOne
    @JoinColumn(name = "scan_id")
    private XRayScan xRayScan;
}