package com.example.chatbotexam.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
public class ChatRequest {
    public enum Role {USER,BOT}
    private String content;
    private Role role;

    @Builder
    public ChatRequest(String content, Role role) {
        this.content = content;
        this.role = role;
    }
}
