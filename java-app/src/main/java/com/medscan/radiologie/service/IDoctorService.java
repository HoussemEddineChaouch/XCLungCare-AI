package com.medscan.radiologie.service;

import com.medscan.radiologie.entities.Doctor;

public interface IDoctorService {
    Doctor registerDoctor(Doctor doctor);
    Doctor getDoctorByEmail(String email);
    Doctor updateDoctor(Doctor doctor);
    boolean emailExists(String email);
}
