package com.harmony.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import com.harmony.entity.Client;
import com.harmony.repository.ClientRepository;
import com.harmony.dto.ClientDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "http://localhost:3000")
public class ClientController {
    
    @Autowired
    private ClientRepository clientRepository;
    
    @GetMapping
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream()
                .map(ClientDTO::new)
                .collect(Collectors.toList());
    }
    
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
    @PostMapping
    public ClientDTO createClient(@RequestBody Client client) {
    Client savedClient = clientRepository.save(client);
        return new ClientDTO(savedClient);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDTO> updateClient(@PathVariable Long id, @RequestBody Client client) {
    if (!clientRepository.existsById(id)) {
        return ResponseEntity.notFound().build();
    }
    client.setId(id);
    Client updatedClient = clientRepository.save(client);
        return ResponseEntity.ok(new ClientDTO(updatedClient));
    }
    @PostMapping
    public Client createClient(@RequestBody Client client) {
        return clientRepository.save(client);
    }

    @PutMapping("/{id}")
        public ResponseEntity<Client> updateClient(@PathVariable Long id, @RequestBody Client client) {
    if (!clientRepository.existsById(id)) {
        return ResponseEntity.notFound().build();
    }
    client.setId(id);
        return ResponseEntity.ok(clientRepository.save(client));
    }

}