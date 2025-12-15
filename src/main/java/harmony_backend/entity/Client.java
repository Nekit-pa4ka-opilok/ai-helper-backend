package harmony_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "clients")
public class Client extends User {
    
    @Enumerated(EnumType.STRING)
    private ClientStatus status = ClientStatus.STABLE;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "psychologist_id")
    private Psychologist psychologist;
    
    public enum ClientStatus {
        CRITICAL, WARNING, STABLE
    }
}