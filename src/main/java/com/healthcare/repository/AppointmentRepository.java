package com.healthcare.repository;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByPatient(Patient patient);
    
    List<Appointment> findByPatientId(Long patientId);
    
    List<Appointment> findByDoctor(Doctor doctor);
    
    List<Appointment> findByDoctorId(Long doctorId);
    
    List<Appointment> findByDoctorAndAppointmentDate(Doctor doctor, LocalDate date);
    
    List<Appointment> findByDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);
    
    List<Appointment> findByStatus(Appointment.Status status);
    
    List<Appointment> findByPatientIdAndStatus(Long patientId, Appointment.Status status);
    
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, Appointment.Status status);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND " +
           "a.appointmentDate = :date AND a.appointmentTime = :time AND " +
           "a.status NOT IN ('CANCELLED')")
    Optional<Appointment> findConflictingAppointment(@Param("doctorId") Long doctorId,
                                                      @Param("date") LocalDate date,
                                                      @Param("time") LocalTime time);
    
    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId " +
           "ORDER BY a.appointmentDate DESC, a.appointmentTime DESC")
    List<Appointment> findPatientAppointmentHistory(@Param("patientId") Long patientId);
    
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND " +
           "a.appointmentDate >= :fromDate ORDER BY a.appointmentDate, a.appointmentTime")
    List<Appointment> findUpcomingDoctorAppointments(@Param("doctorId") Long doctorId,
                                                      @Param("fromDate") LocalDate fromDate);
    
    @Query("SELECT a FROM Appointment a WHERE a.patient.id = :patientId AND " +
           "a.appointmentDate >= :fromDate ORDER BY a.appointmentDate, a.appointmentTime")
    List<Appointment> findUpcomingPatientAppointments(@Param("patientId") Long patientId,
                                                       @Param("fromDate") LocalDate fromDate);
}
