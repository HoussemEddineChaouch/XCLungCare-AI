package com.medscan.radiologie.service;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import com.medscan.radiologie.entities.XRayScan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface IScanService {
    XRayScan saveScan(XRayScan scan);
    XRayScan getScanById(Long id);
    void deleteScan(Long id);
    Page<XRayScan> getScansByDoctor(Doctor doctor, Pageable pageable);

    /** All scans for a specific patient — used in patient detail page */
    List<XRayScan> getScansByPatient(Patient patient);

    /** Saves image to disk, returns relative URL /uploads/filename.jpg */
    String saveImage(MultipartFile file);

    /** Calls Flask POST /predict → returns prediction + confidence */
    Map<String, Object> callFlaskAI(MultipartFile file);
}
