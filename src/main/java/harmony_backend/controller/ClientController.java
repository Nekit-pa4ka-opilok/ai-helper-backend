package harmony_backend.controller;

import harmony_backend.entity.Client;
import harmony_backend.repository.ClientRepository;
import harmony_backend.dto.ClientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/clients")
@CrossOrigin(origins = "http://localhost:3000")
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    // 🔹 Отдаём ПОЛНЫХ клиентов, а не DTO
    @GetMapping
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // 🔹 По id можно оставить DTO, если он где‑то используется
    @GetMapping("/{id}")
    public ResponseEntity<ClientDTO> getClientById(@PathVariable Long id) {
        return clientRepository.findById(id)
                .map(ClientDTO::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/psychologist/{psychologistId}")
    public List<ClientDTO> getClientsByPsychologist(@PathVariable Long psychologistId) {
        return clientRepository.findByPsychologistId(psychologistId).stream()
                .map(ClientDTO::new)
                .collect(Collectors.toList());
    }

    // 🔹 Регистрация клиента (используется при регистрации на фронте)
    @PostMapping
    public Client createClient(@RequestBody Client client) {
        return clientRepository.save(client);
    }
}