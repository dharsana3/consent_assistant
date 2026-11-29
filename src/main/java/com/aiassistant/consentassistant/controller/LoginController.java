
package com.aiassistant.consentassistant.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aiassistant.consentassistant.dto.LoginRequest;
import com.aiassistant.consentassistant.dto.LoginResponse;
import com.aiassistant.consentassistant.dto.RegistrationRequest;
import com.aiassistant.consentassistant.dto.RegistrationResponse;
import com.aiassistant.consentassistant.entity.Patient;
import com.aiassistant.consentassistant.repository.PatientRepository;
import com.aiassistant.consentassistant.service.JwtService;
import com.aiassistant.consentassistant.service.RegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PatientRepository patientRepository;
    private final RegistrationService registrationService;

    public LoginController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            PatientRepository patientRepository,
            RegistrationService registrationService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.patientRepository = patientRepository;
        this.registrationService = registrationService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response =
                registrationService.registerPatient(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email(),
                                request.password()
                        )
                );

        Patient patient = patientRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient not found"));

        String token = jwtService.generateToken(authentication);

        LoginResponse response = new LoginResponse(
                patient.getPatientId(),
                patient.getEmail(),
                token
        );

        return ResponseEntity.ok(response);
    }
}
