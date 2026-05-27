package com.healthcare.controller;

import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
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
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {
    
    private final UserService userService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Patient patient = patientService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        List<Appointment> upcomingAppointments = appointmentService.findUpcomingPatientAppointments(patient.getId());
        
        model.addAttribute("user", user);
        model.addAttribute("patient", patient);
        model.addAttribute("upcomingAppointments", upcomingAppointments);
        
        return "patient/dashboard";
    }
    
    @GetMapping("/book-appointment")
    public String bookAppointmentPage(Model model) {
        List<String> specialties = doctorService.getAllSpecialties();
        model.addAttribute("specialties", specialties);
        return "patient/book-appointment";
    }
    
    @PostMapping("/book-appointment")
    public String bookAppointment(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestParam Long doctorId,
                                  @RequestParam String appointmentDate,
                                  @RequestParam String appointmentTime,
                                  @RequestParam(required = false) String reason,
                                  RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Patient patient = patientService.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Patient profile not found"));
            Doctor doctor = doctorService.findById(doctorId)
                    .orElseThrow(() -> new RuntimeException("Doctor not found"));
            
            Appointment appointment = new Appointment();
            appointment.setPatient(patient);
            appointment.setDoctor(doctor);
            appointment.setAppointmentDate(LocalDate.parse(appointmentDate));
            appointment.setAppointmentTime(LocalTime.parse(appointmentTime));
            appointment.setReason(reason);
            appointment.setStatus(Appointment.Status.PENDING);
            
            appointmentService.bookAppointment(appointment);
            
            redirectAttributes.addFlashAttribute("message", "Appointment booked successfully!");
            return "redirect:/patient/appointments";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/patient/book-appointment";
        }
    }
    
    @GetMapping("/appointments")
    public String viewAppointments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Patient patient = patientService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        List<Appointment> appointments = appointmentService.findPatientHistory(patient.getId());
        
        model.addAttribute("appointments", appointments);
        return "patient/appointments";
    }
    
    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelAppointment(id);
            redirectAttributes.addFlashAttribute("message", "Appointment cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/appointments";
    }
    
    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Patient patient = patientService.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Patient profile not found"));
        
        model.addAttribute("user", user);
        model.addAttribute("patient", patient);
        return "patient/profile";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute Patient patient,
                               RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Patient existingPatient = patientService.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Patient profile not found"));
            
            existingPatient.setDateOfBirth(patient.getDateOfBirth());
            existingPatient.setGender(patient.getGender());
            existingPatient.setBloodGroup(patient.getBloodGroup());
            existingPatient.setMedicalHistory(patient.getMedicalHistory());
            existingPatient.setAddress(patient.getAddress());
            existingPatient.setEmergencyContact(patient.getEmergencyContact());
            
            patientService.updatePatient(existingPatient);
            
            redirectAttributes.addFlashAttribute("message", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/patient/profile";
    }
}
