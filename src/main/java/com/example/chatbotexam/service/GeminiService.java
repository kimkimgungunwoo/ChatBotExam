package com.example.chatbotexam.service;

import com.example.chatbotexam.dto.ChatRequest;
import com.example.chatbotexam.dto.ChatResponse;
import com.example.chatbotexam.dto.GeminiDto;
import com.example.chatbotexam.entitiy.ChatMessage;
import com.example.chatbotexam.repository.ChatMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class GeminiService {
    private final RestTemplate restTemplate;
    private final String apiUrl;
    private final String apiKey;
    private final String systemPrompt;
    private final int windowSize;

    public GeminiService(@Value("${gemini.api.url}") String apiUrl,
                         @Value("${gemini.api.key}") String apiKey,
                         @Value("${gemini.system.prompt}") String systemPrompt,
                         @Value("${chat.history.window}") int windowSize) {
        this.apiUrl = Objects.requireNonNull(apiUrl);
        this.apiKey = Objects.requireNonNull(apiKey);
        this.systemPrompt = Objects.requireNonNull(systemPrompt);
        this.windowSize = Math.max(0, windowSize);
        this.restTemplate = new RestTemplate();
    }

    public ChatRequest chat(ChatRequest req, List<ChatMessage> allHistory) {
        List<GeminiDto.Content> contents = new ArrayList<>();
        contents.add(new GeminiDto.Content("user", List.of(new GeminiDto.Part(systemPrompt))));
        for (ChatMessage m : lastN(normalize(allHistory), windowSize)) {
            String role = mapRole(m.getRole() == null ? null : m.getRole().name());
            String text = nz(m.getContent());
            if (!text.isEmpty()) contents.add(new GeminiDto.Content(role, List.of(new GeminiDto.Part(text))));
        }
        contents.add(new GeminiDto.Content("user", List.of(new GeminiDto.Part(nz(req.getContent())))));

        GeminiDto.GeminiRequest body = new GeminiDto.GeminiRequest(contents);
        String url = apiUrl + "?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GeminiDto.GeminiRequest> http = new HttpEntity<>(body, headers);

        GeminiDto.GeminiResponse g;
        try {
            ResponseEntity<GeminiDto.GeminiResponse> res =
                    restTemplate.exchange(url, HttpMethod.POST, http, GeminiDto.GeminiResponse.class);
            g = res.getBody();
        } catch (HttpStatusCodeException e) {
            String detail = e.getResponseBodyAsString();
            return ChatRequest.builder()
                    .content("서버 오류: " + detail)
                    .role(ChatRequest.Role.BOT)
                    .build();
        }

        String answer = (g == null) ? null : g.extractText().orElse(null);
        if (answer == null || answer.isBlank()) answer = "(no response)";
        return ChatRequest.builder()
                .content(answer)
                .role(ChatRequest.Role.BOT)
                .build();
    }

    private static List<ChatMessage> normalize(List<ChatMessage> history) {
        if (history == null || history.isEmpty()) return List.of();
        List<ChatMessage> filtered = new ArrayList<>(history.size());
        for (ChatMessage m : history) {
            if (m == null) continue;
            String role = mapRole(m.getRole() == null ? null : m.getRole().name());
            if (!role.equals("user") && !role.equals("model")) continue;
            String text = nz(m.getContent());
            if (!text.isEmpty()) filtered.add(m);
        }
        filtered.sort(Comparator.comparing(ChatMessage::getCreateAt));
        return filtered;
    }

    private static List<ChatMessage> lastN(List<ChatMessage> list, int n) {
        if (list.isEmpty() || n <= 0) return List.of();
        int from = Math.max(0, list.size() - n);
        return list.subList(from, list.size());
    }

    private static String mapRole(String role) {
        if (role == null) return "user";
        String r = role.trim().toLowerCase(java.util.Locale.ROOT);
        return switch (r) {
            case "bot" -> "model";
            case "user" -> "user";
            default -> "user";
        };
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }
}