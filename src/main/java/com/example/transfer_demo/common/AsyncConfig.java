package com.example.transfer_demo.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// turns on  @Async - spring boot supplies thread pool
@Configuration
@EnableAsync
public class AsyncConfig {

}
