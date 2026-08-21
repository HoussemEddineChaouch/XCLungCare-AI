package com.medscan.radiologie.service;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IPatientService {
    Patient savePatient(Patient patient);
    Patient updatePatient(Patient patient);
    void deletePatient(Long id);
    Patient getPatientById(Long id);
    Page<Patient> getPatientsByDoctor(Doctor doctor, Pageable pageable);
    Page<Patient> searchPatients(Doctor doctor, String mc, Pageable pageable);
}
