package com.aiassistant.consentassistant.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aiassistant.consentassistant.dto.QuestionRequest;
import com.aiassistant.consentassistant.dto.QuestionResponse;
import com.aiassistant.consentassistant.service.QuestionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/assistant")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }
    
    @PostMapping("/questions")
    public ResponseEntity<QuestionResponse> askQuestion(
            @Valid @RequestBody QuestionRequest request) {

        QuestionResponse response = questionService.askQuestion(request);

        return ResponseEntity.ok(response);
    }
}