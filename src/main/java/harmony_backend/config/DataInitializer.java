package harmony_backend.config;

import harmony_backend.entity.Psychologist;
import harmony_backend.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PsychologistRepository psychologistRepository;

    @Override
    public void run(String... args) throws Exception {
        if (psychologistRepository.count() > 0) {
            return;
        }

        Psychologist admin = new Psychologist();
        admin.setEmail("admin@harmony.local");
        admin.setPassword("admin123");
        admin.setFirstName("Админ");
        admin.setLastName("Системы");
        admin.setMiddleName("");
        admin.setPhone("+70000000000");
        admin.setCreatedAt(LocalDateTime.now());
        admin.setSpecialty("Администратор системы");
        admin.setExperience("Системный пользователь");
        admin.setDescription("Сервисный аккаунт администратора.");
        admin.setRating(5.0);
        admin.setReviewCount(0);

        psychologistRepository.save(admin);
        System.out.println("Base admin created");
    }
}
