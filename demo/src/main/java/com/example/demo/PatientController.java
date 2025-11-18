package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

// Record for the Patient data model basically a Immutable, simple data class
record Patient(Long id, String name, int age) {
}

@RestController // data returned as json
@RequestMapping("/api/patients") // base url path set
public class PatientController {

    // Unique ID generator for patients
    private final AtomicLong counter = new AtomicLong();

    // In-memory list to simulate a database
    private final List<Patient> patients = new ArrayList<>();

    // Initialize with some dummy data
    public PatientController() {
        patients.add(new Patient(counter.incrementAndGet(), "Alice Johnson", 45));
        patients.add(new Patient(counter.incrementAndGet(), "Bob Williams", 32));
    }

    /**
     * CREATE: Add a new Patient
     * POST /api/patients
     * 
     * @param patientData The patient data (name and age) sent in the request body.
     * @return The newly created Patient object.
     */
    @PostMapping
    public Patient createPatient(@RequestBody Patient patientData) {
        // Create a new patient with a unique ID
        Patient newPatient = new Patient(
                counter.incrementAndGet(),
                patientData.name(),
                patientData.age());
        patients.add(newPatient);
        System.out.println("Created Patient: " + newPatient);
        return newPatient;
    }

    /**
     * READ ALL: Get all Patients
     * GET /api/patients
     * 
     * @return A list of all patients.
     */
    @GetMapping
    public List<Patient> getAllPatients() {
        return patients;
    }

    /**
     * READ ONE: Get a Patient by ID
     * GET /api/patients/{id}
     * 
     * @param id The ID of the patient to retrieve.
     * @return The Patient object or a 404 Not Found response.
     */
    @GetMapping("/{id}")
    public Optional<Patient> getPatientById(@PathVariable Long id) {
        return patients.stream()
                .filter(p -> p.id().equals(id))
                .findFirst();
    }

    /**
     * UPDATE: Update an existing Patient
     * PUT /api/patients/{id}
     * 
     * @param id                 The ID of the patient to update.
     * @param updatedPatientData The new patient data (name and age).
     * @return The updated Patient object or throws exception if not found.
     */
    @PutMapping("/{id}")
    public Patient updatePatient(@PathVariable Long id, @RequestBody Patient updatedPatientData) {
        // Find the index of the patient to update
        int index = -1;
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).id().equals(id)) {
                index = i;
                break;
            }
        }

        if (index != -1) {
            // Create a new Patient record with the same ID but updated fields
            Patient updatedPatient = new Patient(
                    id,
                    updatedPatientData.name(),
                    updatedPatientData.age());
            patients.set(index, updatedPatient); // Replace the old patient with the new one
            System.out.println("Updated Patient: " + updatedPatient);
            return updatedPatient;
        } else {
            // In a real app, this would be a custom exception handler returning 404
            throw new RuntimeException("Patient with ID " + id + " not found.");
        }
    }

    /**
     * DELETE: Delete a Patient by ID
     * DELETE /api/patients/{id}
     * 
     * @param id The ID of the patient to delete.
     * @return A confirmation string.
     */
    @DeleteMapping("/{id}")
    public String deletePatient(@PathVariable Long id) {
        boolean removed = patients.removeIf(p -> p.id().equals(id));
        if (removed) {
            System.out.println("Deleted Patient ID: " + id);
            return "Patient with ID " + id + " deleted successfully.";
        } else {
            throw new RuntimeException("Patient with ID " + id + " not found.");
        }
    }
}