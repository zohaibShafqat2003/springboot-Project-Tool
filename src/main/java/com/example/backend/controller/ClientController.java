package com.example.backend.controller;

import com.example.backend.dto.request.CreateClientRequest;
import com.example.backend.dto.request.UpdateClientRequest;
import com.example.backend.dto.response.ClientDto;
import com.example.backend.service.ClientService;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5174", maxAge = 3600)
@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService clientService;
    private final Bucket bucket;

    public ClientController(ClientService clientService, Bucket rateLimitBucket) {
        this.clientService = clientService;
        this.bucket = rateLimitBucket;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientDto> create(@Valid @RequestBody CreateClientRequest req) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        ClientDto dto = clientService.createClient(req);
        return ResponseEntity.status(201).body(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientDto> update(@PathVariable Long id, @Valid @RequestBody UpdateClientRequest req) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        ClientDto dto = clientService.updateClient(id, req);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ClientDto> getById(@PathVariable Long id) {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        ClientDto dto = clientService.getClientById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<ClientDto>> list() {
        if (!bucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
        List<ClientDto> clients = clientService.listClients();
        return ResponseEntity.ok(clients);
    }
}