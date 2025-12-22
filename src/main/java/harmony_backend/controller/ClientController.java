package harmony_backend.controller;

import harmony_backend.entity.Client;
import harmony_backend.entity.DailyReport;
import harmony_backend.entity.Psychologist;
import harmony_backend.entity.ChatDialog;
import harmony_backend.repository.ClientRepository;
import harmony_backend.repository.DailyReportRepository;
import harmony_backend.repository.PsychologistRepository;
import harmony_backend.repository.ChatDialogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "http://localhost:3000")
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private DailyReportRepository dailyReportRepository;

    @Autowired
    private PsychologistRepository psychologistRepository;

    @Autowired
    private ChatDialogRepository chatDialogRepository;

    @GetMapping
    public ResponseEntity<?> getAllClients() {
        try {
            List<Client> clients = clientRepository.findAll();
            return ResponseEntity.ok(clients);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error fetching clients: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClientById(@PathVariable Long id) {
        try {
            Client client = clientRepository.findById(id).orElse(null);
            if (client == null) {
                return ResponseEntity.status(404).body("Client not found");
            }
            return ResponseEntity.ok(client);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error fetching client: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<?> getClientProfile(@PathVariable Long id) {
        try {
            Client client = clientRepository.findById(id).orElse(null);
            if (client == null) {
                return ResponseEntity.status(404).body("Client not found");
            }

            Map<String, Object> response = new HashMap<>();

            Map<String, Object> clientData = new HashMap<>();
            clientData.put("id", client.getId());
            clientData.put("email", client.getEmail());
            clientData.put("firstName", client.getFirstName());
            clientData.put("lastName", client.getLastName());
            clientData.put("middleName", client.getMiddleName());
            clientData.put("phone", client.getPhone());
            clientData.put("status", client.getStatus() != null ? client.getStatus().toString() : "STABLE");
            clientData.put("createdAt", client.getCreatedAt());

            response.put("client", clientData);

            List<DailyReport> reports = dailyReportRepository.findByClientIdOrderByCreatedAtDesc(id);
            response.put("reports", reports.stream().map(report -> {
                Map<String, Object> reportData = new HashMap<>();
                reportData.put("id", report.getId());
                reportData.put("content", report.getContent());
                reportData.put("moodRating", report.getMoodRating());
                reportData.put("createdAt", report.getCreatedAt());
                return reportData;
            }).collect(Collectors.toList()));

            try {
                Psychologist psychologist = client.getPsychologist();
                if (psychologist != null) {
                    Map<String, Object> psychologistData = new HashMap<>();
                    psychologistData.put("id", psychologist.getId());
                    psychologistData.put("firstName", psychologist.getFirstName());
                    psychologistData.put("lastName", psychologist.getLastName());
                    psychologistData.put("middleName", psychologist.getMiddleName());
                    psychologistData.put("specialty", psychologist.getSpecialty());
                    psychologistData.put("experience", psychologist.getExperience());
                    psychologistData.put("photo", psychologist.getPhoto());
                    psychologistData.put("rating", psychologist.getRating());
                    psychologistData.put("education", psychologist.getEducation());
                    psychologistData.put("description", psychologist.getDescription());
                    response.put("psychologist", psychologistData);
                } else {
                    response.put("psychologist", null);
                }
            } catch (Exception e) {
                System.err.println("Error loading psychologist: " + e.getMessage());
                response.put("psychologist", null);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error loading profile: " + e.getMessage());
        }
    }

    @PostMapping("/{clientId}/reports")
    public ResponseEntity<?> addDailyReport(@PathVariable Long clientId, @RequestBody ReportRequest request) {
        try {
            Client client = clientRepository.findById(clientId).orElse(null);
            if (client == null) {
                return ResponseEntity.status(404).body("Client not found");
            }

            DailyReport report = new DailyReport();
            report.setClient(client);
            report.setContent(request.getContent());
            report.setMoodRating(request.getMoodRating());
            dailyReportRepository.save(report);

            Map<String, Object> reportData = new HashMap<>();
            reportData.put("id", report.getId());
            reportData.put("content", report.getContent());
            reportData.put("moodRating", report.getMoodRating());
            reportData.put("createdAt", report.getCreatedAt());

            return ResponseEntity.ok(reportData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error adding report: " + e.getMessage());
        }
    }

    @DeleteMapping("/reports/{reportId}")
    public ResponseEntity<?> deleteReport(@PathVariable Long reportId) {
        try {
            if (!dailyReportRepository.existsById(reportId)) {
                return ResponseEntity.status(404).body("Report not found");
            }
            dailyReportRepository.deleteById(reportId);
            return ResponseEntity.ok("Report deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error deleting report: " + e.getMessage());
        }
    }

    @PostMapping("/{clientId}/assign-psychologist/{psychologistId}")
    public ResponseEntity<?> assignPsychologist(@PathVariable Long clientId, @PathVariable Long psychologistId) {
        try {
            Client client = clientRepository.findById(clientId).orElse(null);
            if (client == null) {
                return ResponseEntity.status(404).body("Client not found");
            }

            Psychologist psychologist = psychologistRepository.findById(psychologistId).orElse(null);
            if (psychologist == null) {
                return ResponseEntity.status(404).body("Psychologist not found");
            }

            Psychologist previousPsychologist = client.getPsychologist();
            client.setPsychologist(psychologist);
            clientRepository.save(client);

            ChatDialog dialog = chatDialogRepository
                    .findByClientIdAndPsychologistIdAndActiveTrue(clientId, psychologistId)
                    .orElseGet(() -> {
                        ChatDialog d = new ChatDialog();
                        d.setClient(client);
                        d.setPsychologist(psychologist);
                        d.setActive(true);
                        return d;
                    });
            chatDialogRepository.save(dialog);

            Map<String, Object> response = new HashMap<>();

            if (previousPsychologist != null && !previousPsychologist.getId().equals(psychologistId)) {
                response.put("message", "Психолог успешно заменен. Диалог в чате создан/обновлен.");
                response.put("replaced", true);
            } else if (previousPsychologist != null) {
                response.put("message", "Этот психолог уже назначен. Диалог в чате активен.");
                response.put("replaced", false);
            } else {
                response.put("message", "Вы успешно записались к психологу. Диалог в чате создан.");
                response.put("replaced", false);
            }

            Map<String, Object> psychologistData = new HashMap<>();
            psychologistData.put("id", psychologist.getId());
            psychologistData.put("firstName", psychologist.getFirstName());
            psychologistData.put("lastName", psychologist.getLastName());
            psychologistData.put("middleName", psychologist.getMiddleName());
            psychologistData.put("specialty", psychologist.getSpecialty());
            psychologistData.put("experience", psychologist.getExperience());
            psychologistData.put("education", psychologist.getEducation());
            psychologistData.put("photo", psychologist.getPhoto());
            psychologistData.put("rating", psychologist.getRating());
            psychologistData.put("description", psychologist.getDescription());

            response.put("psychologist", psychologistData);
            response.put("dialogId", dialog.getId());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error assigning psychologist: " + e.getMessage());
        }
    }

    @DeleteMapping("/{clientId}/remove-psychologist")
    public ResponseEntity<?> removePsychologist(@PathVariable Long clientId) {
        try {
            Client client = clientRepository.findById(clientId).orElse(null);
            if (client == null) {
                return ResponseEntity.status(404).body("Client not found");
            }

            if (client.getPsychologist() == null) {
                return ResponseEntity.status(400).body("У клиента нет назначенного психолога");
            }

            client.setPsychologist(null);
            clientRepository.save(client);

            List<ChatDialog> dialogs = chatDialogRepository.findByClientIdAndActiveTrue(clientId);
            for (ChatDialog d : dialogs) {
                d.setActive(false);
            }
            chatDialogRepository.saveAll(dialogs);

            return ResponseEntity.ok("Психолог успешно удален. Диалоги в чате деактивированы.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error removing psychologist: " + e.getMessage());
        }
    }

    static class ReportRequest {
        private String content;
        private Integer moodRating;

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public Integer getMoodRating() { return moodRating; }
        public void setMoodRating(Integer moodRating) { this.moodRating = moodRating; }
    }
}
