package com.healthcare.service;

import com.healthcare.model.Doctor;
import com.healthcare.model.User;
import com.healthcare.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DoctorService {
    
    private final DoctorRepository doctorRepository;
    
    @Transactional
    public Doctor createDoctor(Doctor doctor) {
        if (doctorRepository.findByLicenseNumber(doctor.getLicenseNumber()).isPresent()) {
            throw new RuntimeException("License number already exists");
        }
        return doctorRepository.save(doctor);
    }
    
    @Transactional(readOnly = true)
    public Optional<Doctor> findById(Long id) {
        return doctorRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<Doctor> findByUser(User user) {
        return doctorRepository.findByUser(user);
    }
    
    @Transactional(readOnly = true)
    public Optional<Doctor> findByUserId(Long userId) {
        return doctorRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Doctor> findAllAvailableDoctors() {
        return doctorRepository.findByAvailableTrue();
    }
    
    @Transactional(readOnly = true)
    public List<Doctor> findDoctorsBySpecialty(String specialty) {
        return doctorRepository.findBySpecialtyAndAvailableTrue(specialty);
    }
    
    @Transactional(readOnly = true)
    public List<String> getAllSpecialties() {
        return doctorRepository.findAllDistinctSpecialties();
    }
    
    @Transactional(readOnly = true)
    public List<Doctor> searchDoctors(String keyword) {
        return doctorRepository.searchDoctors(keyword);
    }
    
    @Transactional
    public Doctor updateDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }
    
    @Transactional
    public void toggleAvailability(Long doctorId) {
        doctorRepository.findById(doctorId).ifPresent(doctor -> {
            doctor.setAvailable(!doctor.getAvailable());
            doctorRepository.save(doctor);
        });
    }
    
    @Transactional
    public void deleteDoctor(Long id) {
        doctorRepository.deleteById(id);
    }
}
