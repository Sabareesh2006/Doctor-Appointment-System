package com.healthcare.controller;

import com.healthcare.model.Doctor;
import com.healthcare.model.Schedule;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.DoctorService;
import com.healthcare.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {
    
    private final DoctorService doctorService;
    private final ScheduleService scheduleService;
    private final AppointmentService appointmentService;
    
    @GetMapping("/doctors/specialty/{specialty}")
    public ResponseEntity<List<Doctor>> getDoctorsBySpecialty(@PathVariable String specialty) {
        List<Doctor> doctors = doctorService.findDoctorsBySpecialty(specialty);
        return ResponseEntity.ok(doctors);
    }
    
    @GetMapping("/doctors/search")
    public ResponseEntity<List<Doctor>> searchDoctors(@RequestParam String keyword) {
        List<Doctor> doctors = doctorService.searchDoctors(keyword);
        return ResponseEntity.ok(doctors);
    }
    
    @GetMapping("/doctors/{doctorId}/schedules")
    public ResponseEntity<List<Schedule>> getDoctorSchedules(@PathVariable Long doctorId) {
        List<Schedule> schedules = scheduleService.findAvailableSchedulesByDoctor(doctorId);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/doctors/{doctorId}/available-slots")
    public ResponseEntity<List<String>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam String date) {
        
        LocalDate appointmentDate = LocalDate.parse(date);
        List<Schedule> schedules = scheduleService.findSchedulesByDoctorAndDate(doctorId, appointmentDate);
        
        List<String> availableSlots = new ArrayList<>();
        
        for (Schedule schedule : schedules) {
            LocalTime currentTime = schedule.getStartTime();
            LocalTime endTime = schedule.getEndTime();
            
            while (currentTime.isBefore(endTime)) {
                if (appointmentService.isSlotAvailable(doctorId, appointmentDate, currentTime)) {
                    availableSlots.add(currentTime.toString());
                }
                currentTime = currentTime.plusMinutes(schedule.getSlotDuration());
            }
        }
        
        return ResponseEntity.ok(availableSlots);
    }
    
    @GetMapping("/specialties")
    public ResponseEntity<List<String>> getAllSpecialties() {
        List<String> specialties = doctorService.getAllSpecialties();
        return ResponseEntity.ok(specialties);
    }
    
    @GetMapping("/doctors/{doctorId}/info")
    public ResponseEntity<Map<String, Object>> getDoctorInfo(@PathVariable Long doctorId) {
        Doctor doctor = doctorService.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));
        
        Map<String, Object> doctorInfo = new HashMap<>();
        doctorInfo.put("id", doctor.getId());
        doctorInfo.put("name", doctor.getUser().getFullName());
        doctorInfo.put("specialty", doctor.getSpecialty());
        doctorInfo.put("experience", doctor.getExperience());
        doctorInfo.put("qualifications", doctor.getQualifications());
        doctorInfo.put("consultationFee", doctor.getConsultationFee());
        doctorInfo.put("bio", doctor.getBio());
        
        return ResponseEntity.ok(doctorInfo);
    }
}
