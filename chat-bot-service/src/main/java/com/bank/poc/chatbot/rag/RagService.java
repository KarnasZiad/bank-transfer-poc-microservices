package com.bank.poc.chatbot.rag;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Service
public class RagService {

    private final Path docsPath;

    private volatile List<DocumentChunk> index = List.of();

    public RagService(@Value("${chatbot.docs-path:../bank-docs}") String docsPath) {
        this.docsPath = Path.of(docsPath);
    }

    public int ingest() {
        if (!Files.exists(docsPath)) {
            this.index = List.of();
            return 0;
        }

        List<DocumentChunk> chunks = new ArrayList<>();
        try {
            Files.list(docsPath)
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf"))
                    .forEach(pdf -> chunks.addAll(extractChunks(pdf)));
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le dossier docs: " + docsPath, e);
        }

        this.index = List.copyOf(chunks);
        return this.index.size();
    }

    public List<DocumentChunk> search(String question, int topK) {
        String q = normalize(question);
        if (q.isBlank()) return List.of();

        List<Scored> scored = new ArrayList<>();
        for (DocumentChunk c : index) {
            int score = score(q, c.text());
            if (score > 0) {
                scored.add(new Scored(c, score));
            }
        }
        scored.sort(Comparator.comparingInt(Scored::score).reversed());
        return scored.stream().limit(topK).map(Scored::chunk).toList();
    }

    private List<DocumentChunk> extractChunks(Path pdfPath) {
        String text;
        try (PDDocument document = Loader.loadPDF(pdfPath.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            text = stripper.getText(document);
        } catch (IOException e) {
            return List.of();
        }

        String normalized = text.replace("\r", "");
        int chunkSize = 1200;
        int overlap = 150;

        List<DocumentChunk> chunks = new ArrayList<>();
        int idx = 0;
        for (int start = 0; start < normalized.length(); ) {
            int end = Math.min(normalized.length(), start + chunkSize);
            String chunkText = normalized.substring(start, end).trim();
            if (!chunkText.isBlank()) {
                chunks.add(new DocumentChunk(pdfPath.getFileName().toString(), idx++, chunkText));
            }
            if (end == normalized.length()) break;
            start = Math.max(0, end - overlap);
        }
        return chunks;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).trim();
    }

    private static int score(String normalizedQuestion, String text) {
        String[] terms = normalizedQuestion.split("\\s+");
        String hay = normalize(text);
        int score = 0;
        for (String t : terms) {
            if (t.length() >= 3 && hay.contains(t)) score++;
        }
        return score;
    }

    private record Scored(DocumentChunk chunk, int score) {
    }
}
