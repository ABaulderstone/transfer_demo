package com.example.transfer_demo.clients;

public record ClientResponse(Long id, String name, String email) {
    public static ClientResponse from(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getEmail());
    }
}
