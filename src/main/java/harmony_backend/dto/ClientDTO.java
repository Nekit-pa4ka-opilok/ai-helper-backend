package harmony_backend.dto;

import harmony_backend.entity.Client;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClientDTO {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String middleName;
    private String phone;
    private LocalDateTime createdAt;
    private Client.ClientStatus status;
    private Long psychologistId;
    private String password;
    
    public ClientDTO(Client client) {
        this.id = client.getId();
        this.email = client.getEmail();
        this.firstName = client.getFirstName();
        this.lastName = client.getLastName();
        this.middleName = client.getMiddleName();
        this.phone = client.getPhone();
        this.createdAt = client.getCreatedAt();
        this.status = client.getStatus();
        this.password = client.getPassword();
        
        this.psychologistId = client.getPsychologist() != null ? client.getPsychologist().getId() : null;
    }
}