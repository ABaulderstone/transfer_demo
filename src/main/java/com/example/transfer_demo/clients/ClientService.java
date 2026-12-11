package com.example.transfer_demo.clients;

import org.springframework.stereotype.Service;

import com.example.transfer_demo.common.exceptions.NotFoundException;

@Service
public class ClientService {
    private final ClientRepository repo;

    public ClientService(ClientRepository repo) {
        this.repo = repo;
    }

    public Client create(String name, String email) {
        return repo.save(new Client(name, email));
    }

    // Typically return the Optional here and let the controller deal with HTTP
    // concerns but for the sake of this demo we'll throw here
    public Client get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Client", id));
    }
}
