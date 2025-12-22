package harmony_backend.repository;

import harmony_backend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByClientIdAndPsychologistIdOrderBySentAtAsc(Long clientId, Long psychologistId);
    List<ChatMessage> findByPsychologistId(Long psychologistId);
}
