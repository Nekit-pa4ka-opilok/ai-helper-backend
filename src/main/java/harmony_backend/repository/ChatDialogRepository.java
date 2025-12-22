package harmony_backend.repository;

import harmony_backend.entity.ChatDialog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatDialogRepository extends JpaRepository<ChatDialog, Long> {

    List<ChatDialog> findByClientIdAndActiveTrue(Long clientId);

    List<ChatDialog> findByPsychologistIdAndActiveTrue(Long psychologistId);

    Optional<ChatDialog> findByClientIdAndPsychologistIdAndActiveTrue(Long clientId, Long psychologistId);
}
