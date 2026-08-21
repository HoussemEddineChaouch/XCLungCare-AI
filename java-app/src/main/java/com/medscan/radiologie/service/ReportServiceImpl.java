package com.medscan.radiologie.service;

import com.medscan.radiologie.dao.DiagnosisReportRepository;
import com.medscan.radiologie.entities.DiagnosisReport;
import com.medscan.radiologie.entities.Doctor;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ReportServiceImpl implements IReportService {

    private final DiagnosisReportRepository reportRepository;

    @Override
    public DiagnosisReport saveReport(DiagnosisReport report) {
        return reportRepository.save(report);
    }

    @Override
    public DiagnosisReport getReportById(Long id) {
        return reportRepository.findById(id).orElse(null);
    }

    @Override
    public Page<DiagnosisReport> getReportsByDoctor(Doctor doctor, Pageable pageable) {
        return reportRepository.findByDoctor(doctor, pageable);
    }
}
