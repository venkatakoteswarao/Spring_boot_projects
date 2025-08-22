package com.example.hospital.controller;

import com.example.hospital.model.Appointment;
import com.example.hospital.model.Doctor;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AppointmentController {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    @GetMapping("/")
    public String homePage(Model model) {
        model.addAttribute("doctors", doctorRepo.findAll());
        return "index";
    }

    @GetMapping("/book/{id}")
    public String bookForm(@PathVariable("id") Long doctorId, Model model) {
        Doctor doctor = doctorRepo.findById(doctorId).orElseThrow();
        model.addAttribute("doctor", doctor);
        model.addAttribute("appointment", new Appointment());
        return "book";
    }

    @PostMapping("/submit")
    public String submitAppointment(@ModelAttribute Appointment appointment, @RequestParam Long doctorId) {
        Doctor doctor = doctorRepo.findById(doctorId).orElseThrow();
        List<Appointment> existing = appointmentRepo.findByDoctorAndSlot(doctor, appointment.getSlot());
        if (!existing.isEmpty()) {
            return "redirect:/error";
        }

        appointment.setDoctor(doctor);
        appointment.setQueueNumber(appointmentRepo.findByDoctor(doctor).size() + 1);
        appointmentRepo.save(appointment);
        return "redirect:/";
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        model.addAttribute("appointments", appointmentRepo.findAll());
        return "admin_dashboard";
    }

    @GetMapping("/error")
    public String errorPage() {
        return "error";
    }
}
