package harmony_backend.controller;

import harmony_backend.entity.Psychologist;
import harmony_backend.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/psychologists")
@CrossOrigin(origins = "http://localhost:3000")
public class PsychologistController {

    @Autowired
    private PsychologistRepository psychologistRepository;

    @GetMapping
    public List<Psychologist> getAllPsychologists() {
        // Исключаем админа из списка
        return psychologistRepository.findAll().stream()
            .filter(p -> !p.getEmail().equals("admin@harmony.local"))
            .filter(p -> !"Администратор системы".equals(p.getSpecialty()))
            .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public Psychologist getPsychologistById(@PathVariable Long id) {
        return psychologistRepository.findById(id).orElse(null);
    }
}
