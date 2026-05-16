package com.example.backend.service;

import com.example.backend.dto.request.CreateClientRequest;
import com.example.backend.dto.request.UpdateClientRequest;
import com.example.backend.dto.response.ClientDto;

import java.util.List;

public interface ClientService {
    ClientDto       createClient(CreateClientRequest req);
    ClientDto       updateClient(Long id, UpdateClientRequest req);
    void            deleteClient(Long id);
    ClientDto       getClientById(Long id);
    List<ClientDto> listClients();
}
