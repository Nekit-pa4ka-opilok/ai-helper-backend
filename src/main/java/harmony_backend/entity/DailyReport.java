package harmony_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "daily_reports")
public class DailyReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;
    
    @Column(nullable = false)
    private LocalDate reportDate;
    
    @Column(length = 2000)
    private String notes;
    
    private String imagePath;
    
    @Column(name = "mood_rating")
    private Integer moodRating;
    
    @Column(name = "created_at")
    private LocalDate createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (reportDate == null) {
            reportDate = LocalDate.now();
        }
        createdAt = LocalDate.now();
    }
}