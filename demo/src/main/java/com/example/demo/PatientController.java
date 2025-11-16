package com.example.demo;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PatientController {

    // In-memory patient list (like a temporary DB)
    private List<String> patients = new ArrayList<>();

    // GET endpoint: fetch all patients
    @GetMapping("/patients")
    public List<String> getPatients() {
        return patients;
    }

    // POST endpoint: add a new patient
    @PostMapping("/patients")
    public String addPatient(@RequestBody String patientName) {
        patients.add(patientName);
        return "Patient added: " + patientName;
    }
}
