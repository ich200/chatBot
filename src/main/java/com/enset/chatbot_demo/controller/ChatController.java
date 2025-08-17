package com.enset.chatbot_demo.controller;

import com.enset.chatbot_demo.entity.Conversation;
import com.enset.chatbot_demo.entity.Message;
import com.enset.chatbot_demo.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ChatController {
    private final OpenAiChatModel openAiChatModel;
    private final OllamaChatModel ollamaChatModel;
    private final ConversationRepository conversationRepository;

    private String chatWithModel(ChatModel model, String message, Long conversationId) {
        Conversation conversation = getOrCreateConversation(conversationId);

        List<org.springframework.ai.chat.messages.Message> history = conversation.getMessages().stream()
                .map(msg -> msg.getType() == MessageType.USER ? new UserMessage(msg.getContent()) : new AssistantMessage(msg.getContent()))
                .collect(Collectors.toList());

        Message userMsg = new Message();
        userMsg.setContent(message);
        userMsg.setType(MessageType.USER);
        userMsg.setConversation(conversation);
        conversation.getMessages().add(userMsg);

        history.add(new UserMessage(message));
        Prompt prompt = new Prompt(history);

        String response = model.call(prompt).getResult().getOutput().toString();

        Message assistantMsg = new Message();
        assistantMsg.setContent(response);
        assistantMsg.setType(MessageType.ASSISTANT);
        assistantMsg.setConversation(conversation);
        conversation.getMessages().add(assistantMsg);
        conversationRepository.save(conversation);

        return response;
    }

    private Conversation getOrCreateConversation(Long conversationId) {
        if (conversationId != null) {
            return conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
        } else {
            Conversation newConv = new Conversation();
            return conversationRepository.save(newConv);
        }
    }

    @GetMapping("/chat/gpt")
    public Map<String, Object> chatWithGpt(@RequestParam String message,
                                           @RequestParam(required = false) Long conversationId) {
        String response = chatWithModel(openAiChatModel, message, conversationId);
        Conversation conv = getOrCreateConversation(conversationId);
        return Map.of("response", response, "conversationId", conv.getId());
    }

    @GetMapping("/chat/llama")
    public Map<String, Object> chatWithLlama(@RequestParam String message,
                                             @RequestParam(required = false) Long conversationId) {
        String response = chatWithModel(ollamaChatModel, message, conversationId);
        Conversation conv = getOrCreateConversation(conversationId);
        return Map.of("response", response, "conversationId", conv.getId());
    }

    @GetMapping("/chat/gpt/stream")
    public Flux<ChatResponse> streamWithGpt(@RequestParam(defaultValue = "Raconte-moi une histoire.") String message) {
        return openAiChatModel.stream(new Prompt(message));
    }

    @GetMapping("/chat/llama/stream")
    public Flux<ChatResponse> streamWithLlama(@RequestParam(defaultValue = "Raconte-moi une histoire.") String message) {
        return ollamaChatModel.stream(new Prompt(message));
    }
}
