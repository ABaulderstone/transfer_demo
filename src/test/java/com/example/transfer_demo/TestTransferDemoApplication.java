package com.example.transfer_demo;

import org.springframework.boot.SpringApplication;
import org.testcontainers.utility.TestcontainersConfiguration;

public class TestTransferDemoApplication {
    public static void main(String[] args) {
        SpringApplication.from(TransferDemoApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
