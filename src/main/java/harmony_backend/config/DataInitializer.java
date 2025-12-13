package com.harmony.config;

import com.harmony.entity.Client;
import com.harmony.entity.Psychologist;
import com.harmony.repository.ClientRepository;
import com.harmony.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PsychologistRepository psychologistRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Override
    public void run(String... args) throws Exception {
        // Проверяем, есть ли уже данные в базе
        if (psychologistRepository.count() == 0 && clientRepository.count() == 0) {
            // примеры психологов
            Psychologist psychologist1 = new Psychologist();
            psychologist1.setEmail("anna.ivanova@example.com");
            psychologist1.setPassword("password123");
            psychologist1.setFirstName("Анна");
            psychologist1.setLastName("Иванова");
            psychologist1.setMiddleName("Сергеевна");
            psychologist1.setPhone("+79991234567");
            psychologist1.setCreatedAt(LocalDateTime.now());
            psychologist1.setSpecialty("Клинический психолог");
            psychologist1.setExperience("8 лет опыта");
            psychologist1.setDescription("Специализируюсь на работе с тревожными расстройствами и паническими атаками.");
            psychologist1.setRating(4.8);
            psychologist1.setReviewCount(127);

            Psychologist psychologist2 = new Psychologist();
            psychologist2.setEmail("dmitry.petrov@example.com");
            psychologist2.setPassword("password123");
            psychologist2.setFirstName("Дмитрий");
            psychologist2.setLastName("Петров");
            psychologist2.setMiddleName("Владимирович");
            psychologist2.setPhone("+79991234568");
            psychologist2.setCreatedAt(LocalDateTime.now());
            psychologist2.setSpecialty("Психотерапевт");
            psychologist2.setExperience("12 лет опыта");
            psychologist2.setDescription("Работаю с депрессивными состояниями и нарушениями сна.");
            psychologist2.setRating(4.9);
            psychologist2.setReviewCount(89);

            psychologistRepository.save(psychologist1);
            psychologistRepository.save(psychologist2);

            // Create sample clients
            Client client1 = new Client();
            client1.setEmail("ivan.ivanov@example.com");
            client1.setPassword("password123");
            client1.setFirstName("Иван");
            client1.setLastName("Иванов");
            client1.setMiddleName("Иванович");
            client1.setPhone("+79991234569");
            client1.setCreatedAt(LocalDateTime.now());
            client1.setStatus(Client.ClientStatus.STABLE);
            client1.setPsychologist(psychologist1);

            Client client2 = new Client();
            client2.setEmail("anna.smirnova@example.com");
            client2.setPassword("password123");
            client2.setFirstName("Анна");
            client2.setLastName("Смирнова");
            client2.setMiddleName("Петровна");
            client2.setPhone("+79991234570");
            client2.setCreatedAt(LocalDateTime.now());
            client2.setStatus(Client.ClientStatus.WARNING);
            client2.setPsychologist(psychologist1);

            clientRepository.save(client1);
            clientRepository.save(client2);

            System.out.println("Sample data initialized successfully!");
        } else {
            System.out.println("Data already exists. Skipping initialization.");
        }
    }
}