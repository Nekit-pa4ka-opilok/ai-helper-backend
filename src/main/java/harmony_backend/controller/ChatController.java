package com.harmony.controller;

import com.harmony.entity.ChatMessage;
import com.harmony.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @GetMapping("/{clientId}/{psychologistId}")
    public List<ChatMessage> getChatMessages(@PathVariable Long clientId, @PathVariable Long psychologistId) {
        return chatMessageRepository.findByClientIdAndPsychologistIdOrderBySentAtAsc(clientId, psychologistId);
    }
    
    @PostMapping("/send")
    public ChatMessage sendMessage(@RequestBody ChatMessage message) {
        return chatMessageRepository.save(message);
    }
    
    @GetMapping("/psychologist/{psychologistId}")
    public List<ChatMessage> getPsychologistMessages(@PathVariable Long psychologistId) {
        return chatMessageRepository.findByPsychologistId(psychologistId);
    }
}