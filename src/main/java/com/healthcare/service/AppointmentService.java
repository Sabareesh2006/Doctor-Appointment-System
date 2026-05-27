package com.healthcare.service;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    
    @Transactional
    public Appointment bookAppointment(Appointment appointment) {
        // Check for conflicting appointments
        Optional<Appointment> conflict = appointmentRepository.findConflictingAppointment(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
        );
        
        if (conflict.isPresent()) {
            throw new RuntimeException("This time slot is already booked");
        }
        
        appointment.setStatus(Appointment.Status.PENDING);
        return appointmentRepository.save(appointment);
    }
    
    @Transactional(readOnly = true)
    public Optional<Appointment> findById(Long id) {
        return appointmentRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> findByPatient(Patient patient) {
        return appointmentRepository.findByPatient(patient);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> findByDoctor(Doctor doctor) {
        return appointmentRepository.findByDoctor(doctor);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> findUpcomingPatientAppointments(Long patientId) {
        return appointmentRepository.findUpcomingPatientAppointments(patientId, LocalDate.now());
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> findUpcomingDoctorAppointments(Long doctorId) {
        return appointmentRepository.findUpcomingDoctorAppointments(doctorId, LocalDate.now());
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> findPatientHistory(Long patientId) {
        return appointmentRepository.findPatientAppointmentHistory(patientId);
    }
    
    @Transactional(readOnly = true)
    public List<Appointment> findDoctorAppointmentsByDate(Long doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date);
    }
    
    @Transactional
    public Appointment updateAppointmentStatus(Long appointmentId, Appointment.Status status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }
    
    @Transactional
    public Appointment updateAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }
    
    @Transactional
    public void cancelAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));
        appointment.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(appointment);
    }
    
    @Transactional(readOnly = true)
    public boolean isSlotAvailable(Long doctorId, LocalDate date, LocalTime time) {
        return appointmentRepository.findConflictingAppointment(doctorId, date, time).isEmpty();
    }
}
