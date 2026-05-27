package com.healthcare.controller;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Schedule;
import com.healthcare.model.User;
import com.healthcare.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {
    
    private final UserService userService;
    private final DoctorService doctorService;
    private final ScheduleService scheduleService;
    private final AppointmentService appointmentService;
    
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Doctor doctor = doctorService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        List<Appointment> todayAppointments = appointmentService.findDoctorAppointmentsByDate(
                doctor.getId(), LocalDate.now());
        List<Appointment> upcomingAppointments = appointmentService.findUpcomingDoctorAppointments(doctor.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("doctor", doctor);
        model.addAttribute("todayAppointments", todayAppointments);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        
        return "doctor/dashboard";
    }
    
    @GetMapping("/appointments")
    public String viewAppointments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Doctor doctor = doctorService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        List<Appointment> appointments = appointmentService.findUpcomingDoctorAppointments(doctor.getId());
        
        model.addAttribute("appointments", appointments);
        return "doctor/appointments";
    }
    
    @PostMapping("/appointments/{id}/confirm")
    public String confirmAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            appointmentService.updateAppointmentStatus(id, Appointment.Status.CONFIRMED);
            redirectAttributes.addFlashAttribute("message", "Appointment confirmed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/appointments";
    }
    
    @PostMapping("/appointments/{id}/complete")
    public String completeAppointment(@PathVariable Long id,
                                      @RequestParam(required = false) String notes,
                                      @RequestParam(required = false) String prescription,
                                      RedirectAttributes redirectAttributes) {
        try {
            Appointment appointment = appointmentService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));
            appointment.setStatus(Appointment.Status.COMPLETED);
            appointment.setNotes(notes);
            appointment.setPrescription(prescription);
            appointmentService.updateAppointment(appointment);
            
            redirectAttributes.addFlashAttribute("message", "Appointment marked as completed!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/appointments";
    }
    
    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelAppointment(id);
            redirectAttributes.addFlashAttribute("message", "Appointment cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/appointments";
    }
    
    @GetMapping("/schedule")
    public String viewSchedule(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Doctor doctor = doctorService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        List<Schedule> schedules = scheduleService.findAvailableSchedulesByDoctor(doctor.getId());
        
        model.addAttribute("doctor", doctor);
        model.addAttribute("schedules", schedules);
        model.addAttribute("newSchedule", new Schedule());
        
        return "doctor/schedule";
    }
    
    @PostMapping("/schedule/add")
    public String addSchedule(@AuthenticationPrincipal UserDetails userDetails,
                             @ModelAttribute Schedule schedule,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Doctor doctor = doctorService.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
            
            schedule.setDoctor(doctor);
            scheduleService.createSchedule(schedule);
            
            redirectAttributes.addFlashAttribute("message", "Schedule added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/schedule";
    }
    
    @PostMapping("/schedule/{id}/delete")
    public String deleteSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            scheduleService.deleteSchedule(id);
            redirectAttributes.addFlashAttribute("message", "Schedule deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/schedule";
    }
    
    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Doctor doctor = doctorService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
        
        model.addAttribute("user", user);
        model.addAttribute("doctor", doctor);
        return "doctor/profile";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute Doctor doctorUpdate,
                               RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Doctor doctor = doctorService.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Doctor profile not found"));
            
            doctor.setSpecialty(doctorUpdate.getSpecialty());
            doctor.setExperience(doctorUpdate.getExperience());
            doctor.setQualifications(doctorUpdate.getQualifications());
            doctor.setClinicAddress(doctorUpdate.getClinicAddress());
            doctor.setConsultationFee(doctorUpdate.getConsultationFee());
            doctor.setBio(doctorUpdate.getBio());
            
            doctorService.updateDoctor(doctor);
            
            redirectAttributes.addFlashAttribute("message", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/doctor/profile";
    }
}
