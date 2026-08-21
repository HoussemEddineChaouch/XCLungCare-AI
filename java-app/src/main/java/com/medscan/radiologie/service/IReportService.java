package com.medscan.radiologie.service;

import com.medscan.radiologie.entities.DiagnosisReport;
import com.medscan.radiologie.entities.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IReportService {
    DiagnosisReport saveReport(DiagnosisReport report);
    DiagnosisReport getReportById(Long id);
    Page<DiagnosisReport> getReportsByDoctor(Doctor doctor, Pageable pageable);
}
