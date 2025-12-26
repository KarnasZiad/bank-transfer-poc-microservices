package com.bank.poc.chatbot.web;

import com.bank.poc.chatbot.rag.DocumentChunk;
import com.bank.poc.chatbot.rag.RagService;
import com.bank.poc.chatbot.web.dto.AskRequest;
import com.bank.poc.chatbot.web.dto.AskResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final RagService ragService;

    public ChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/ingest")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public int ingest() {
        return ragService.ingest();
    }

    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest request) {
        List<DocumentChunk> hits = ragService.search(request.question(), 3);

        // POC: réponse "générative" minimale (à remplacer par Spring AI + LLM)
        String answer;
        if (hits.isEmpty()) {
            answer = "Je n'ai pas trouvé d'information pertinente dans les PDF disponibles.";
        } else {
            answer = "Voici des extraits pertinents trouvés dans les documents. (POC RAG sans LLM)";
        }

        List<AskResponse.SourceChunk> sources = hits.stream()
                .map(h -> new AskResponse.SourceChunk(h.source(), h.chunkIndex(), excerpt(h.text())))
                .toList();

        return new AskResponse(answer, sources);
    }

    private static String excerpt(String text) {
        String t = text.replace("\n", " ").trim();
        return t.length() <= 240 ? t : t.substring(0, 240) + "...";
    }
}
