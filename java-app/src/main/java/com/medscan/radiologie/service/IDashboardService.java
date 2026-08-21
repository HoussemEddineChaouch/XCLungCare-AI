package com.medscan.radiologie.service;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.XRayScan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IDashboardService {
    long countPatients(Doctor doctor);
    long countScans(Doctor doctor);
    long countPneumonia(Doctor doctor);
    long countToday(Doctor doctor);
    Page<XRayScan> getRecentScans(Doctor doctor, Pageable pageable);
}
