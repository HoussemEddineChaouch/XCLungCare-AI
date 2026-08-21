package com.medscan.radiologie.dao;

import com.medscan.radiologie.entities.DiagnosisReport;
import com.medscan.radiologie.entities.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DiagnosisReportRepository extends JpaRepository<DiagnosisReport, Long> {

    @Query("SELECT r FROM DiagnosisReport r WHERE r.xRayScan.doctor = :doctor ORDER BY r.validatedAt DESC")
    Page<DiagnosisReport> findByDoctor(@Param("doctor") Doctor doctor, Pageable pageable);
}