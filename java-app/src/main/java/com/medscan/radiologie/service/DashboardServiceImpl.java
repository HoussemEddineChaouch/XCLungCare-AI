package com.medscan.radiologie.service;

import com.medscan.radiologie.dao.PatientRepository;
import com.medscan.radiologie.dao.XRayScanRepository;
import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.XRayScan;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final PatientRepository  patientRepository;
    private final XRayScanRepository scanRepository;


    @Override
    public long countPatients(Doctor doctor) {
        return patientRepository.countByDoctor(doctor);
    }

    @Override
    public long countScans(Doctor doctor) {
        return scanRepository.countByDoctor(doctor);
    }

    @Override
    public long countPneumonia(Doctor doctor) {
        return scanRepository.countPneumoniaByDoctor(doctor);
    }

    @Override
    public long countToday(Doctor doctor) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return scanRepository.countTodayByDoctor(doctor, startOfDay);
    }

    @Override
    public Page<XRayScan> getRecentScans(Doctor doctor, Pageable pageable) {
        return scanRepository.findRecentByDoctor(doctor, pageable);
    }
}
