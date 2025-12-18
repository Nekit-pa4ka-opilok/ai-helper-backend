package harmony_backend.controller;

import harmony_backend.entity.Client;
import harmony_backend.entity.Psychologist;
import harmony_backend.entity.Review;
import harmony_backend.repository.ClientRepository;
import harmony_backend.repository.PsychologistRepository;
import harmony_backend.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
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

    @Autowired
    private ClientRepository clientRepository;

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

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePsychologist(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Psychologist psychologist = psychologistRepository.findById(id).orElse(null);
        if (psychologist == null) {
            return ResponseEntity.status(404).body("Психолог не найден");
        }

        if (updates.containsKey("firstName")) {
            psychologist.setFirstName((String) updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            psychologist.setLastName((String) updates.get("lastName"));
        }
        if (updates.containsKey("middleName")) {
            psychologist.setMiddleName((String) updates.get("middleName"));
        }
        if (updates.containsKey("specialty")) {
            psychologist.setSpecialty((String) updates.get("specialty"));
        }
        if (updates.containsKey("experience")) {
            psychologist.setExperience((String) updates.get("experience"));
        }
        if (updates.containsKey("education")) {
            psychologist.setEducation((String) updates.get("education"));
        }
        if (updates.containsKey("description")) {
            psychologist.setDescription((String) updates.get("description"));
        }
        if (updates.containsKey("photo")) {
            psychologist.setPhoto((String) updates.get("photo"));
        }

        psychologistRepository.save(psychologist);
        return ResponseEntity.ok(psychologist);
    }

    @PostMapping("/{psychologistId}/reviews")
    public ResponseEntity<?> addReview(
            @PathVariable Long psychologistId,
            @RequestBody ReviewRequest request) {

        Psychologist psychologist = psychologistRepository.findById(psychologistId).orElse(null);
        if (psychologist == null) {
            return ResponseEntity.status(404).body("Психолог не найден");
        }

        Client client = clientRepository.findById(request.getClientId()).orElse(null);
        if (client == null) {
            return ResponseEntity.status(404).body("Клиент не найден");
        }

        Review review = new Review();
        review.setPsychologist(psychologist);
        review.setClient(client);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());

        reviewRepository.save(review);

        // Обновляем рейтинг психолога
        List<Review> allReviews = reviewRepository.findByPsychologistIdOrderByCreatedAtDesc(psychologistId);
        double avgRating = allReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        
        psychologist.setRating(avgRating);
        psychologist.setReviewCount(allReviews.size());
        psychologistRepository.save(psychologist);

        return ResponseEntity.ok(review);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId) {
        Review review = reviewRepository.findById(reviewId).orElse(null);
        if (review == null) {
            return ResponseEntity.status(404).body("Отзыв не найден");
        }

        Psychologist psychologist = review.getPsychologist();
        reviewRepository.deleteById(reviewId);

        // Пересчитываем рейтинг
        List<Review> remainingReviews = reviewRepository.findByPsychologistIdOrderByCreatedAtDesc(psychologist.getId());
        double avgRating = remainingReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        
        psychologist.setRating(avgRating);
        psychologist.setReviewCount(remainingReviews.size());
        psychologistRepository.save(psychologist);

        return ResponseEntity.ok("Отзыв удален");
    }

    static class ReviewRequest {
        private Long clientId;
        private Integer rating;
        private String comment;

        public Long getClientId() { return clientId; }
        public void setClientId(Long clientId) { this.clientId = clientId; }
        public Integer getRating() { return rating; }
        public void setRating(Integer rating) { this.rating = rating; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
    }
}
