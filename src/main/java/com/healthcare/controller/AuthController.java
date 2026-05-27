package com.healthcare.controller;

import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.model.User;
import com.healthcare.service.DoctorService;
import com.healthcare.service.PatientService;
import com.healthcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    
    @GetMapping({"/", "/home"})
    public String home() {
        return "home";
    }
    
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password!");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        return "login";
    }
    
    @GetMapping("/register")
    public String registerChoice() {
        return "register-choice";
    }
    
    @GetMapping("/register/patient")
    public String showPatientRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("patient", new Patient());
        return "register-patient";
    }
    
    @PostMapping("/register/patient")
    public String registerPatient(@ModelAttribute("user") User user,
                                 @ModelAttribute("patient") Patient patient,
                                 RedirectAttributes redirectAttributes) {
        try {
            user.setRole(User.Role.PATIENT);
            User savedUser = userService.registerUser(user);
            
            patient.setUser(savedUser);
            patientService.createPatient(patient);
            
            redirectAttributes.addFlashAttribute("message", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register/patient";
        }
    }
    
    @GetMapping("/register/doctor")
    public String showDoctorRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("doctor", new Doctor());
        return "register-doctor";
    }
    
    @PostMapping("/register/doctor")
    public String registerDoctor(@ModelAttribute("user") User user,
                                @ModelAttribute("doctor") Doctor doctor,
                                RedirectAttributes redirectAttributes) {
        try {
            user.setRole(User.Role.DOCTOR);
            User savedUser = userService.registerUser(user);
            
            doctor.setUser(savedUser);
            doctorService.createDoctor(doctor);
            
            redirectAttributes.addFlashAttribute("message", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register/doctor";
        }
    }
}
