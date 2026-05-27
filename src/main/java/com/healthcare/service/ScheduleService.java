package com.healthcare.service;

import com.healthcare.model.Doctor;
import com.healthcare.model.Schedule;
import com.healthcare.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    
    private final ScheduleRepository scheduleRepository;
    
    @Transactional
    public Schedule createSchedule(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }
    
    @Transactional(readOnly = true)
    public Optional<Schedule> findById(Long id) {
        return scheduleRepository.findById(id);
    }
    
    @Transactional(readOnly = true)
    public List<Schedule> findByDoctor(Doctor doctor) {
        return scheduleRepository.findByDoctor(doctor);
    }
    
    @Transactional(readOnly = true)
    public List<Schedule> findAvailableSchedulesByDoctor(Long doctorId) {
        return scheduleRepository.findByDoctorIdAndAvailableTrue(doctorId);
    }
    
    @Transactional(readOnly = true)
    public List<Schedule> findSchedulesByDoctorAndDate(Long doctorId, LocalDate date) {
        return scheduleRepository.findAvailableSchedulesByDoctorAndDate(doctorId, date);
    }
    
    @Transactional(readOnly = true)
    public List<Schedule> findUpcomingSchedulesByDoctor(Long doctorId) {
        return scheduleRepository.findUpcomingSchedulesByDoctor(doctorId, LocalDate.now());
    }
    
    @Transactional
    public Schedule updateSchedule(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }
    
    @Transactional
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }
}
