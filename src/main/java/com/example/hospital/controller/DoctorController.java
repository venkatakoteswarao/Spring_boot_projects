package com.example.hospital.controller;

import com.example.hospital.model.Doctor;
import com.example.hospital.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorRepository doctorRepo;

    // Show all doctors
    @GetMapping
    public String listDoctors(Model model) {
        model.addAttribute("doctors", doctorRepo.findAll());
        return "doctor_list";
    }

    // Show form to create new doctor
    @GetMapping("/new")
    public String createDoctorForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "doctor_form";
    }

    // ✅ Save doctor with image support
    @PostMapping("/save")
public String saveDoctor(
        @RequestParam(required = false) Long id,
        @RequestParam String name,
        @RequestParam String specialization,
        @RequestParam String availableFrom,
        @RequestParam String availableTo,
        @RequestParam("image") MultipartFile imageFile) {

    Doctor doctor = (id != null)
            ? doctorRepo.findById(id).orElse(new Doctor())
            : new Doctor();

    doctor.setName(name);
    doctor.setSpecialization(specialization);
    doctor.setAvailableFrom(availableFrom);
    doctor.setAvailableTo(availableTo);

    // ✅ Save image outside classpath
    if (!imageFile.isEmpty()) {
        try {
            String imageName = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path uploadDir = Paths.get(System.getProperty("user.home"), "uploads", "images", "doctors");
            Files.createDirectories(uploadDir);
            Path filePath = uploadDir.resolve(imageName);
            imageFile.transferTo(filePath.toFile());

            doctor.setImageName(imageName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    doctorRepo.save(doctor);
    return "redirect:/doctors";
}


    // Edit doctor
    @GetMapping("/edit/{id}")
    public String editDoctorForm(@PathVariable Long id, Model model) {
        Doctor doctor = doctorRepo.findById(id).orElseThrow();
        model.addAttribute("doctor", doctor);
        return "doctor_form";
    }

    // Delete doctor
    @GetMapping("/delete/{id}")
    public String deleteDoctor(@PathVariable Long id) {
        doctorRepo.deleteById(id);
        return "redirect:/doctors";
    }
}
