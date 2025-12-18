package harmony_backend.controller;

import harmony_backend.entity.Client;
import harmony_backend.entity.Psychologist;
import harmony_backend.repository.ClientRepository;
import harmony_backend.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PsychologistRepository psychologistRepository;

    //   LOGIN  
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // Проверка клиента
        Optional<Client> client = clientRepository.findByEmail(request.getEmail());
        if (client.isPresent() && client.get().getPassword().equals(request.getPassword())) {
            return ResponseEntity.ok(new LoginResponse(
                client.get().getId(),
                client.get().getEmail(),
                "CLIENT"
            ));
        }

        // Проверка психолога
        Optional<Psychologist> psychologist = psychologistRepository.findByEmail(request.getEmail());
        if (psychologist.isPresent() && psychologist.get().getPassword().equals(request.getPassword())) {
            String role = psychologist.get().getEmail().equals("admin@harmony.local") ? "ADMIN" : "PSYCHOLOGIST";
            return ResponseEntity.ok(new LoginResponse(
                psychologist.get().getId(),
                psychologist.get().getEmail(),
                role
            ));
        }

        return ResponseEntity.status(401).body("Invalid credentials");
    }

    //   REGISTER  
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        // Проверка на существующий email
        if (clientRepository.findByEmail(request.getEmail()).isPresent() ||
            psychologistRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.status(400).body("Email already exists");
        }

        // Регистрация АДМИНА (требует ключ)
        if ("ADMIN".equals(request.getUserType())) {
            if (!"SECRET_ADMIN_KEY_2024".equals(request.getAdminKey())) {
                return ResponseEntity.status(403).body("Invalid admin key");
            }

            Psychologist psychologist = new Psychologist();
            psychologist.setFirstName(request.getFirstName());
            psychologist.setLastName(request.getLastName());
            psychologist.setMiddleName(request.getMiddleName());
            psychologist.setEmail(request.getEmail());
            psychologist.setPassword(request.getPassword());
            psychologist.setPhone(request.getPhone());
            psychologist.setSpecialty("Администратор системы");
            psychologist.setExperience("0 лет");
            psychologist.setRating(0.0);
            psychologist.setReviewCount(0);
            psychologist.setDescription("Описание не заполнено");

            psychologistRepository.save(psychologist);

            return ResponseEntity.ok(new LoginResponse(
                psychologist.getId(),
                psychologist.getEmail(),
                "ADMIN"
            ));
        }
        
        // Регистрация ПСИХОЛОГА 
        else if ("PSYCHOLOGIST".equals(request.getUserType())) {
            Psychologist psychologist = new Psychologist();
            psychologist.setFirstName(request.getFirstName());
            psychologist.setLastName(request.getLastName());
            psychologist.setMiddleName(request.getMiddleName());
            psychologist.setEmail(request.getEmail());
            psychologist.setPassword(request.getPassword());
            psychologist.setPhone(request.getPhone());
            psychologist.setSpecialty("Не указана");
            psychologist.setExperience("0 лет");
            psychologist.setRating(0.0);
            psychologist.setReviewCount(0);
            psychologist.setDescription("Описание не заполнено");

            psychologistRepository.save(psychologist);

            return ResponseEntity.ok(new LoginResponse(
                psychologist.getId(),
                psychologist.getEmail(),
                "PSYCHOLOGIST"
            ));
        }
        
        // Регистрация КЛИЕНТА
        else {
            Client client = new Client();
            client.setFirstName(request.getFirstName());
            client.setLastName(request.getLastName());
            client.setMiddleName(request.getMiddleName());
            client.setEmail(request.getEmail());
            client.setPassword(request.getPassword());
            client.setPhone(request.getPhone());

            clientRepository.save(client);

            return ResponseEntity.ok(new LoginResponse(
                client.getId(),
                client.getEmail(),
                "CLIENT"
            ));
        }
    }

    //   ADMIN: DELETE CLIENT  
    @DeleteMapping("/clients/{id}")
    public ResponseEntity<?> deleteClient(@PathVariable Long id) {
        if (!clientRepository.existsById(id)) {
            return ResponseEntity.status(404).body("Client not found");
        }
        clientRepository.deleteById(id);
        return ResponseEntity.ok("Client deleted successfully");
    }

    //   ADMIN: DELETE PSYCHOLOGIST  
    @DeleteMapping("/psychologists/{id}")
    public ResponseEntity<?> deletePsychologist(@PathVariable Long id) {
        Optional<Psychologist> psychologist = psychologistRepository.findById(id);
        if (psychologist.isEmpty()) {
            return ResponseEntity.status(404).body("Psychologist not found");
        }
        if (psychologist.get().getEmail().equals("admin@harmony.local")) {
            return ResponseEntity.status(403).body("Cannot delete admin account");
        }
        psychologistRepository.deleteById(id);
        return ResponseEntity.ok("Psychologist deleted successfully");
    }

    //   DTO CLASSES  
    static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    static class LoginResponse {
        private Long id;
        private String email;
        private String role;

        public LoginResponse(Long id, String email, String role) {
            this.id = id;
            this.email = email;
            this.role = role;
        }

        public Long getId() { return id; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
    }

    static class RegisterRequest {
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
}
