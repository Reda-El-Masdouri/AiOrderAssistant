package com.myapp.firstiaappwithollama.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class RAGService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    public RAGService(
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> embeddingStore
    ) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    // create ingest method to load docs
    public void ingestDocuments() {

        List<String> files = List.of(
                "documents/politique_annulation.pdf",
                "documents/politique_livraison.pdf",
                "documents/politique_retours_remboursements.pdf"
        );

        EmbeddingStoreIngestor ingestor =
                EmbeddingStoreIngestor.builder()
                        .embeddingModel(embeddingModel)
                        .embeddingStore(embeddingStore)
                        .documentSplitter(
                                DocumentSplitters.recursive(500, 50)
                        )
                        .build();

        for (String file : files) {

            try (InputStream inputStream =
                         new ClassPathResource(file).getInputStream()) {

                Document document = new ApachePdfBoxDocumentParser()
                        .parse(inputStream);

                ingestor.ingest(document);

            } catch (IOException e) {

                throw new IllegalStateException(
                        "Erreur lors du chargement : " + file,
                        e
                );
            }
        }
    }
}
