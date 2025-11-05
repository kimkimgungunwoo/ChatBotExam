package com.example.chatbotexam.controller;

import com.example.chatbotexam.dto.ChatRequest;
import com.example.chatbotexam.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;


@RestController
@RequiredArgsConstructor
public class ChatController extends TextWebSocketHandler {
    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        ChatRequest chatRequest = objectMapper.readValue(message.getPayload(), ChatRequest.class);
        chatService.handleMessage(session, chatRequest);
    }

}