package com.example.chatbotexam.entitiy;


import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "chat_message")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    

    private String content;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createAt;

    public enum Role {USER,BOT}

    @PrePersist
    protected void onCreate() {
        this.createAt = LocalDateTime.now();
    }

    @Builder
    public ChatMessage(String content, Role role) {
        this.content = content;
        this.role = role;
    }
}
