package harmony_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "psychologists")
public class Psychologist extends User {

    @Column(nullable = false)
    private String specialty;

    private String experience;

    @Column(length = 1000)
    private String description;

    private Double rating = 0.0;

    @Column(name = "review_count")
    private Integer reviewCount = 0;

    private String education;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String photo;

    @OneToMany(mappedBy = "psychologist")
    @JsonIgnore
    private Set<Review> reviews;
}
