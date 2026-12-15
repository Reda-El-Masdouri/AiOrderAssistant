package com.myapp.firstiaappwithollama.config;

import com.myapp.firstiaappwithollama.service.RAGService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RagInitializer implements ApplicationRunner {

    private final RAGService ragService;

    @Override
    public void run(ApplicationArguments args) {

        ragService.ingestDocuments();

        System.out.println(
                "RAG : documents indexés avec succès"
        );
    }
}
