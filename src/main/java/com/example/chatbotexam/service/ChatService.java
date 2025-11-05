package com.example.chatbotexam.service;

import com.example.chatbotexam.dto.ChatRequest;
import com.example.chatbotexam.dto.ChatResponse;
import com.example.chatbotexam.entitiy.ChatMessage;
import com.example.chatbotexam.repository.ChatMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatMessageRepository chatMessageRepository;
    private final ObjectMapper objectMapper;
    private final GeminiService geminiService;

    private final java.util.Set<WebSocketSession> sessions = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public void handleMessage(WebSocketSession session, ChatRequest chatRequest) throws Exception {
        sessions.add(session);
        switch (chatRequest.getRole()) {
            case USER -> {
                ChatMessage userMsg = ChatMessage.builder()
                        .content(nz(chatRequest.getContent()))
                        .role(ChatMessage.Role.USER)
                        .build();
                saveAndBroadcast(userMsg);

                try {
                    List<ChatMessage> history = chatMessageRepository.findAll(Sort.by(Sort.Direction.ASC, "createAt"));
                    ChatRequest botReply = geminiService.chat(chatRequest, history);

                    ChatMessage botMsg = ChatMessage.builder()
                            .content(nz(botReply.getContent()))
                            .role(ChatMessage.Role.BOT)
                            .build();
                    saveAndBroadcast(botMsg);
                } catch (Exception e) {
                    ChatMessage botErr = ChatMessage.builder()
                            .content("(error) " + e.getMessage())
                            .role(ChatMessage.Role.BOT)
                            .build();
                    saveAndBroadcast(botErr);
                }
            }
            case BOT -> { }
        }
    }

    private void saveAndBroadcast(ChatMessage msg) throws Exception {
        ChatMessage saved = chatMessageRepository.save(msg);
        ChatResponse outbound = ChatResponse.builder()
                .content(saved.getContent())
                .createAt(saved.getCreateAt())
                .role(saved.getRole() == ChatMessage.Role.USER ? ChatResponse.Role.USER : ChatResponse.Role.BOT)
                .build();
        String payload = objectMapper.writeValueAsString(outbound);
        for (WebSocketSession s : sessions) {
            if (s.isOpen()) s.sendMessage(new TextMessage(payload));
        }
    }

    public void disconnect(WebSocketSession session) {
        sessions.remove(session);
    }

    private static String nz(String s) { return s == null ? "" : s.trim(); }
}