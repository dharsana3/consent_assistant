
package com.aiassistant.consentassistant.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aiassistant.consentassistant.dto.RegistrationRequest;
import com.aiassistant.consentassistant.dto.RegistrationResponse;
import com.aiassistant.consentassistant.entity.Patient;
import com.aiassistant.consentassistant.repository.PatientRepository;

@Service
public class RegistrationService {

    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            PatientRepository patientRepository,
            PasswordEncoder passwordEncoder) {
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegistrationResponse registerPatient(RegistrationRequest request) {

        if (patientRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        Patient patient = new Patient();

        patient.setName(request.name());
        patient.setEmail(request.email());
        patient.setPasswordHash(
                passwordEncoder.encode(request.password()));

        Patient savedPatient = patientRepository.save(patient);

        return new RegistrationResponse(
                savedPatient.getPatientId(),
                savedPatient.getName(),
                savedPatient.getEmail(),
                "Registration successful"
        );
    }
}
