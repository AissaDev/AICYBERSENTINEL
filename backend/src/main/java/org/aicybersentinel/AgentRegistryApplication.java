package org.aicybersentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AgentRegistryApplication {
    public static void main(String[] args) {
        SpringApplication.run(AgentRegistryApplication.class, args);
    }
}
