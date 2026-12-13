package com.example.transfer_demo;

import org.springframework.boot.SpringApplication;
import com.example.transfer_demo.support.TestcontainersConfiguration;

public class TestTransferDemoApplication {
    public static void main(String[] args) {
        SpringApplication.from(TransferDemoApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
