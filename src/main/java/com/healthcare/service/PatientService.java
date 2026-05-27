package com.healthcare.service;

import com.healthcare.model.Patient;
import com.healthcare.model.User;
import com.healthcare.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientService {
    
    private final PatientRepository patientRepository;
    
    @Transactional
    public Patient createPatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    @Transactional(readOnly = true)
    public Optional<Patient> findById(Long id) {
        return patientRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public Optional<Patient> findByUser(User user) {
        return patientRepository.findByUser(user);
    }
    
    @Transactional(readOnly = true)
    public Optional<Patient> findByUserId(Long userId) {
        return patientRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<Patient> findAllPatients() {
        return patientRepository.findAll();
    }
    
    @Transactional
    public Patient updatePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    
    @Transactional
    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }
}
