package com.medscan.radiologie.dao;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import com.medscan.radiologie.entities.XRayScan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface XRayScanRepository extends JpaRepository<XRayScan, Long> {

    Page<XRayScan> findByDoctor(Doctor doctor, Pageable pageable);

    // All scans for a patient ordered newest first — used in patient detail page - JPQL
    List<XRayScan> findByPatientOrderByScanDateDesc(Patient patient);

    // DQL
    // Dashboard KPI 1 — total scans for doctor
    @Query("SELECT COUNT(s) FROM XRayScan s WHERE s.doctor = :doctor")
    long countByDoctor(@Param("doctor") Doctor doctor);

    // Dashboard KPI 2 — pneumonia count
    @Query("SELECT COUNT(s) FROM XRayScan s WHERE s.doctor = :doctor AND s.aiResult = 'PNEUMONIA'")
    long countPneumoniaByDoctor(@Param("doctor") Doctor doctor);

    // Dashboard KPI 3 — analyses today
    @Query("SELECT COUNT(s) FROM XRayScan s WHERE s.doctor = :doctor AND s.scanDate >= :startOfDay")
    long countTodayByDoctor(@Param("doctor") Doctor doctor,
                            @Param("startOfDay") LocalDateTime startOfDay);

    // Recent scans for dashboard table
    @Query("SELECT s FROM XRayScan s WHERE s.doctor = :doctor ORDER BY s.scanDate DESC")
    Page<XRayScan> findRecentByDoctor(@Param("doctor") Doctor doctor, Pageable pageable);
}
