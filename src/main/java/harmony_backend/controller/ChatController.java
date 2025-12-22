package harmony_backend.controller;

import harmony_backend.entity.ChatMessage;
import harmony_backend.entity.ChatDialog;
import harmony_backend.repository.ChatMessageRepository;
import harmony_backend.repository.ChatDialogRepository;
import harmony_backend.repository.ClientRepository;
import harmony_backend.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ChatDialogRepository chatDialogRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PsychologistRepository psychologistRepository;

    @GetMapping("/{clientId}/{psychologistId}")
    public List<ChatMessage> getChatMessages(@PathVariable Long clientId, @PathVariable Long psychologistId) {
        return chatMessageRepository.findByClientIdAndPsychologistIdOrderBySentAtAsc(clientId, psychologistId);
    }

    @PostMapping("/send")
    public ChatMessage sendMessage(@RequestBody ChatMessageRequest request) {
        ChatMessage message = new ChatMessage();
        message.setClientId(request.getClientId());
        message.setPsychologistId(request.getPsychologistId());
        message.setContent(request.getContent());
        message.setIsFromClient(request.getIsFromClient());
        message.setIsRead(false);
        return chatMessageRepository.save(message);
    }

    @GetMapping("/psychologist/{psychologistId}/dialogs")
    public List<Map<String, Object>> getPsychologistDialogs(@PathVariable Long psychologistId) {
        List<ChatDialog> dialogs = chatDialogRepository.findByPsychologistIdAndActiveTrue(psychologistId);

        return dialogs.stream().map(dialog -> {
            var client = dialog.getClient();
            Map<String, Object> map = Map.of(
                "dialogId", dialog.getId(),
                "clientId", client.getId(),
                "clientName", String.format("%s %s %s", 
                    client.getFirstName(), 
                    client.getLastName(), 
                    client.getMiddleName() != null ? client.getMiddleName() : ""
                ).trim(),
                "clientStatus", client.getStatus() != null ? client.getStatus().toString() : "STABLE"
            );
            return map;
        }).collect(Collectors.toList());
    }

    @GetMapping("/client/{clientId}/dialogs")
    public List<Map<String, Object>> getClientDialogs(@PathVariable Long clientId) {
        List<ChatDialog> dialogs = chatDialogRepository.findByClientIdAndActiveTrue(clientId);

        return dialogs.stream().map(dialog -> {
            var psychologist = dialog.getPsychologist();
            Map<String, Object> map = Map.of(
                "dialogId", dialog.getId(),
                "psychologistId", psychologist.getId(),
                "psychologistName", String.format("%s %s %s", 
                    psychologist.getFirstName(), 
                    psychologist.getLastName(), 
                    psychologist.getMiddleName() != null ? psychologist.getMiddleName() : ""
                ).trim(),
                "specialty", psychologist.getSpecialty()
            );
            return map;
        }).collect(Collectors.toList());
    }

    static class ChatMessageRequest {
        private Long clientId;
        private Long psychologistId;
        private String content;
        private Boolean isFromClient;

        public Long getClientId() { return clientId; }
        public void setClientId(Long clientId) { this.clientId = clientId; }
        public Long getPsychologistId() { return psychologistId; }
        public void setPsychologistId(Long psychologistId) { this.psychologistId = psychologistId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Boolean getIsFromClient() { return isFromClient; }
        public void setIsFromClient(Boolean isFromClient) { this.isFromClient = isFromClient; }
    }
}
