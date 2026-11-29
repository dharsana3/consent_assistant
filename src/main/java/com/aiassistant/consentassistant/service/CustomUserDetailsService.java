
package com.aiassistant.consentassistant.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.aiassistant.consentassistant.entity.Patient;
import com.aiassistant.consentassistant.repository.PatientRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepository;

    public CustomUserDetailsService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Patient patient = patientRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Patient not found"));

        return User.builder()
                .username(patient.getEmail())
                .password(patient.getPasswordHash())
                .authorities("PATIENT")
                .build();
    }
}
