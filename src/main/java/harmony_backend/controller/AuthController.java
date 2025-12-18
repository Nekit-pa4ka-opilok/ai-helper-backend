package harmony_backend.controller;

import harmony_backend.entity.Client;
import harmony_backend.entity.Psychologist;
import harmony_backend.repository.ClientRepository;
import harmony_backend.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    private static final String ADMIN_KEY = "key777";

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PsychologistRepository psychologistRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String email = request.getEmail();
        String password = request.getPassword();

        Psychologist psychologist = psychologistRepository.findAll().stream()
                .filter(p -> p.getEmail().equalsIgnoreCase(email)
                        && p.getPassword().equals(password))
                .findFirst()
                .orElse(null);

        if (psychologist != null) {
            String role = psychologist.getEmail().equalsIgnoreCase("admin@harmony.local")
                    ? "ADMIN"
                    : "PSYCHOLOGIST";

            return ResponseEntity.ok(new AuthResponse(
                    psychologist.getId(),
                    psychologist.getEmail(),
                    role
            ));
        }

        Client client = clientRepository.findAll().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email)
                        && c.getPassword().equals(password))
                .findFirst()
                .orElse(null);

        if (client != null) {
            return ResponseEntity.ok(new AuthResponse(
                    client.getId(),
                    client.getEmail(),
                    "CLIENT"
            ));
        }

        return ResponseEntity.status(401).body("Invalid credentials");
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        String userType = request.getUserType();

        if ("admin".equalsIgnoreCase(userType)) {
            if (!ADMIN_KEY.equals(request.getAdminKey())) {
                return ResponseEntity.status(403).body("Invalid admin key");
            }
            Psychologist admin = new Psychologist();
            admin.setEmail(request.getEmail());
            admin.setPassword(request.getPassword());
            admin.setFirstName(request.getFirstName());
            admin.setLastName(request.getLastName());
            admin.setMiddleName(request.getMiddleName());
            admin.setPhone(request.getPhone());
            admin.setCreatedAt(LocalDateTime.now());
            admin.setSpecialty("Администратор системы");
            admin.setExperience("Системный пользователь");
            admin.setDescription("Сервисный аккаунт администратора.");
            admin.setRating(5.0);
            admin.setReviewCount(0);

            Psychologist saved = psychologistRepository.save(admin);
            return ResponseEntity.ok(new AuthResponse(
                    saved.getId(),
                    saved.getEmail(),
                    "ADMIN"
            ));
        }

        if ("psychologist".equalsIgnoreCase(userType)) {
            Psychologist p = new Psychologist();
            p.setEmail(request.getEmail());
            p.setPassword(request.getPassword());
            p.setFirstName(request.getFirstName());
            p.setLastName(request.getLastName());
            p.setMiddleName(request.getMiddleName());
            p.setPhone(request.getPhone());
            p.setCreatedAt(LocalDateTime.now());
            p.setSpecialty("Психолог");
            p.setExperience("Без опыта");
            p.setDescription("Профиль психолога.");
            p.setRating(0.0);
            p.setReviewCount(0);

            Psychologist saved = psychologistRepository.save(p);
            return ResponseEntity.ok(new AuthResponse(
                    saved.getId(),
                    saved.getEmail(),
                    "PSYCHOLOGIST"
            ));
        }

        Client c = new Client();
        c.setEmail(request.getEmail());
        c.setPassword(request.getPassword());
        c.setFirstName(request.getFirstName());
        c.setLastName(request.getLastName());
        c.setMiddleName(request.getMiddleName());
        c.setPhone(request.getPhone());
        c.setCreatedAt(LocalDateTime.now());
        c.setStatus(Client.ClientStatus.STABLE);

        Client saved = clientRepository.save(c);
        return ResponseEntity.ok(new AuthResponse(
                saved.getId(),
                saved.getEmail(),
                "CLIENT"
        ));
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class RegisterRequest {
        private String email;
        private String password;
        private String firstName;
        private String lastName;
        private String middleName;
        private String phone;
        private String userType;
        private String adminKey;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getMiddleName() { return middleName; }
        public void setMiddleName(String middleName) { this.middleName = middleName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getUserType() { return userType; }
        public void setUserType(String userType) { this.userType = userType; }
        public String getAdminKey() { return adminKey; }
        public void setAdminKey(String adminKey) { this.adminKey = adminKey; }
    }

    public static class AuthResponse {
        private Long id;
        private String email;
        private String role;

        public AuthResponse(Long id, String email, String role) {
            this.id = id;
            this.email = email;
            this.role = role;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
