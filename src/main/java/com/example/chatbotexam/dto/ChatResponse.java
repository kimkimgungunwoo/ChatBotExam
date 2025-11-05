package com.example.chatbotexam.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ChatResponse {
    private String content;
    private LocalDateTime createAt;
    private Role role;
    public enum Role {USER,BOT}

    @Builder
    public ChatResponse(String content, LocalDateTime createAt, Role role) {
        this.content = content;
        this.createAt = createAt;
        this.role=role;
    }


}
