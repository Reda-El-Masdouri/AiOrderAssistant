package com.myapp.firstiaappwithollama.controller;

import com.myapp.firstiaappwithollama.service.RAGService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/rag")
@RequiredArgsConstructor
public class RagAdminController {

    private final RAGService ragService;

    @PostMapping("/ingest")
    public ResponseEntity<String> ingest() {

        ragService.ingestDocuments();

        return ResponseEntity.ok(
                "Documents indexés avec succès"
        );
    }
}
