package com.myapp.firstiaappwithollama.controller;

import com.myapp.firstiaappwithollama.dto.ChatRequest;
import com.myapp.firstiaappwithollama.service.OrderAssistant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class OrderAssistantController {

    private final OrderAssistant orderAssistant;

    @PostMapping("/chat")
    public ResponseEntity<String> chat(
            @RequestBody ChatRequest request
    ) {
        String response = orderAssistant.chat(request.message());

        return ResponseEntity.ok(response);
    }
}
