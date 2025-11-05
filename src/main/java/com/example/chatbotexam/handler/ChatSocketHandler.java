package com.example.chatbotexam.handler;


import com.example.chatbotexam.dto.ChatRequest;
import com.example.chatbotexam.dto.ChatResponse;
import com.example.chatbotexam.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ChatSocketHandler extends TextWebSocketHandler {


    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            ChatRequest chatRequest = objectMapper.readValue(message.getPayload(), ChatRequest.class);
            chatService.handleMessage(session, chatRequest);
        } catch (Exception e) {
            ChatResponse err = ChatResponse.builder()
                    .content("서버 오류: " + e.getMessage())
                    .createAt(LocalDateTime.now())
                    .role(ChatResponse.Role.BOT)
                    .build();
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(err)));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
    }
}