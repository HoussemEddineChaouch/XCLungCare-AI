package com.medscan.radiologie.dao;

import com.medscan.radiologie.entities.Doctor;
import com.medscan.radiologie.entities.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Page<Patient> findByDoctor(Doctor doctor, Pageable pageable);

    Page<Patient> findByDoctorAndNomContainsOrDoctorAndPrenomContains(
            Doctor d1, String nom,
            Doctor d2, String prenom,
            Pageable pageable);

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.doctor = :doctor")
    long countByDoctor(@Param("doctor") Doctor doctor);
}
