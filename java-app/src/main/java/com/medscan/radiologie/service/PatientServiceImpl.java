package com.medscan.radiologie.service;

import com.medscan.radiologie.dao.PatientRepository;
import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class PatientServiceImpl implements IPatientService {

    private final PatientRepository patientRepository;

    @Override
    public Patient savePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    @Override
    public Patient updatePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    @Override
    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }

    @Override
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id).orElse(null);
    }

    @Override
    public Page<Patient> getPatientsByDoctor(Doctor doctor, Pageable pageable) {
        return patientRepository.findByDoctor(doctor, pageable);
    }

    @Override
    public Page<Patient> searchPatients(Doctor doctor, String mc, Pageable pageable) {
        return patientRepository
                .findByDoctorAndNomContainsOrDoctorAndPrenomContains(
                        doctor, mc, doctor, mc, pageable);
    }
}
