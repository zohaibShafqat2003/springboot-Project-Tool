package com.example.backend.service.impl;

import com.example.backend.dto.request.CreateClientRequest;
import com.example.backend.dto.request.UpdateClientRequest;
import com.example.backend.dto.response.ClientDto;
import com.example.backend.exception.NotFoundException;
import com.example.backend.model.Client;
import com.example.backend.repository.ClientRepository;
import com.example.backend.repository.ProjectRepository;
import com.example.backend.service.ClientService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepo;
    private final ProjectRepository projectRepo;

    public ClientServiceImpl(ClientRepository clientRepo, ProjectRepository projectRepo) {
        this.clientRepo = clientRepo;
        this.projectRepo = projectRepo;
    }

    @Override
    @Transactional
    @CacheEvict(value = "clients", allEntries = true)
    public ClientDto createClient(CreateClientRequest req) {
        if (clientRepo.existsByName(req.name())) {
            throw new IllegalArgumentException("Client name already exists");
        }
        Client c = new Client(req.name());
        clientRepo.save(c);
        return new ClientDto(c.getId(), c.getName());
    }

    @Override
    @Transactional
    @CacheEvict(value = "clients", allEntries = true)
    public ClientDto updateClient(Long id, UpdateClientRequest req) {
        Client c = clientRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Client not found: " + id));
        if (!c.getName().equals(req.name()) && clientRepo.existsByName(req.name())) {
            throw new IllegalArgumentException("Client name already exists");
        }
        c.setName(req.name());
        clientRepo.save(c);
        return new ClientDto(c.getId(), c.getName());
    }

    @Override
    @Transactional
    @CacheEvict(value = "clients", allEntries = true)
    public void deleteClient(Long id) {
        if (!clientRepo.existsById(id)) {
            throw new NotFoundException("Client not found: " + id);
        }
        if (projectRepo.existsByClientId(id)) {
            throw new IllegalStateException("Cannot delete client with associated projects");
        }
        clientRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDto getClientById(Long id) {
        Client c = clientRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Client not found: " + id));
        return new ClientDto(c.getId(), c.getName());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("clients")
    public List<ClientDto> listClients() {
        return clientRepo.findAll().stream()
                .map(c -> new ClientDto(c.getId(), c.getName()))
                .toList();
    }
}