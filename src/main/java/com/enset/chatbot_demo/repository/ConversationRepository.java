package com.enset.chatbot_demo.repository;

import com.enset.chatbot_demo.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
}
