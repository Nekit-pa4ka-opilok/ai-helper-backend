package harmony_backend.repository;

import harmony_backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByPsychologistIdOrderByCreatedAtDesc(Long psychologistId);
}
