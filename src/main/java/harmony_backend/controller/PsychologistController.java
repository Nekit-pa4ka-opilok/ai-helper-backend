package harmony_backend.controller;

import harmony_backend.entity.Psychologist;
import harmony_backend.entity.Review;
import harmony_backend.repository.PsychologistRepository;
import harmony_backend.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/psychologists")
@CrossOrigin(origins = "http://localhost:3000")
public class PsychologistController {

    @Autowired
    private PsychologistRepository psychologistRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @GetMapping
    public List<Psychologist> getAllPsychologists() {
        return psychologistRepository.findAll().stream()
            .filter(p -> !p.getEmail().equals("admin@harmony.local"))
            .filter(p -> !"Администратор системы".equals(p.getSpecialty()))
            .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public Psychologist getPsychologistById(@PathVariable Long id) {
        return psychologistRepository.findById(id).orElse(null);
    }

    @GetMapping("/{id}/details")
    public Map<String, Object> getPsychologistDetails(@PathVariable Long id) {
        Psychologist psychologist = psychologistRepository.findById(id).orElse(null);
        if (psychologist == null) {
            return null;
        }

        List<Review> reviews = reviewRepository.findByPsychologistIdOrderByCreatedAtDesc(id);

        Map<String, Object> response = new HashMap<>();
        response.put("psychologist", psychologist);
        response.put("reviews", reviews.stream().map(review -> {
            Map<String, Object> reviewData = new HashMap<>();
            reviewData.put("id", review.getId());
            reviewData.put("rating", review.getRating());
            reviewData.put("comment", review.getComment());
            reviewData.put("clientName", review.getClient().getFirstName() + " " + review.getClient().getLastName().charAt(0) + ".");
            reviewData.put("createdAt", review.getCreatedAt());
            return reviewData;
        }).collect(Collectors.toList()));

        return response;
    }
}
