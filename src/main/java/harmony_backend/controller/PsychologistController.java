package harmony_backend.controller;

import harmony_backend.entity.Psychologist;
import harmony_backend.repository.PsychologistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/psychologists")
@CrossOrigin(origins = "http://localhost:3000")
public class PsychologistController {
    
    @Autowired
    private PsychologistRepository psychologistRepository;
    
    @GetMapping
    public List<Psychologist> getAllPsychologists() {
        return psychologistRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public Psychologist getPsychologistById(@PathVariable Long id) {
        return psychologistRepository.findById(id).orElse(null);
    }
    
    @GetMapping("/search")
    public List<Psychologist> searchPsychologists(@RequestParam String query) {
        return psychologistRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(query, query);
    }
    
    @GetMapping("/specialty/{specialty}")
    public List<Psychologist> getPsychologistsBySpecialty(@PathVariable String specialty) {
        return psychologistRepository.findBySpecialtyContainingIgnoreCase(specialty);
    }
}