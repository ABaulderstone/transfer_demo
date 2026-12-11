package com.example.transfer_demo.clients;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(@NotBlank String name, @NotBlank @Email String email) {

}
