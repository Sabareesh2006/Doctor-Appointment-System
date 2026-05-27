package com.healthcare.repository;

import com.healthcare.model.Doctor;
import com.healthcare.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    
    List<Schedule> findByDoctor(Doctor doctor);
    
    List<Schedule> findByDoctorId(Long doctorId);
    
    List<Schedule> findByDoctorAndAvailableTrue(Doctor doctor);
    
    List<Schedule> findByDoctorIdAndAvailableTrue(Long doctorId);
    
    List<Schedule> findByDoctorAndScheduleDate(Doctor doctor, LocalDate scheduleDate);
    
    @Query("SELECT s FROM Schedule s WHERE s.doctor.id = :doctorId AND s.scheduleDate = :scheduleDate AND s.available = true")
    List<Schedule> findAvailableSchedulesByDoctorAndDate(@Param("doctorId") Long doctorId, 
                                                          @Param("scheduleDate") LocalDate scheduleDate);
    
    @Query("SELECT s FROM Schedule s WHERE s.doctor.id = :doctorId AND s.scheduleDate >= :startDate AND s.available = true ORDER BY s.scheduleDate, s.startTime")
    List<Schedule> findUpcomingSchedulesByDoctor(@Param("doctorId") Long doctorId, 
                                                  @Param("startDate") LocalDate startDate);
}
