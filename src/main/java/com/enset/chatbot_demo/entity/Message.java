package com.enset.chatbot_demo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.ai.chat.messages.MessageType;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;

    @Enumerated(EnumType.STRING)
    private MessageType type;

    @ManyToOne
    @JoinColumn(name = "conversation_id")
    private Conversation conversation;
}
