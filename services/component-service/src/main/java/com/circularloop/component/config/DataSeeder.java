package com.circularloop.component.config;

import com.circularloop.component.entity.Component;
import com.circularloop.component.repository.ComponentRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedComponents(ComponentRepo componentRepo) {
        return args -> {
            if (componentRepo.count() == 0) {
                componentRepo.saveAll(List.of(
                        new Component(1, "16GB DDR4 RAM", "RAM", "TESTED_WORKING", "AVAILABLE"),
                        new Component(1, "512GB NVMe SSD", "STORAGE", "TESTED_WORKING", "AVAILABLE"),
                        new Component(1, "15.6-inch FHD Screen", "SCREEN", "UNTESTED", "AVAILABLE"),
                        new Component(2, "4-Cell Li-Ion Battery", "BATTERY", "TESTED_WORKING", "RESERVED"),
                        new Component(2, "Backlit Chiclet Keyboard", "KEYBOARD", "TESTED_WORKING", "AVAILABLE"),
                        new Component(2, "Aluminum Top Housing", "HOUSING", "UNTESTED", "AVAILABLE")
                ));
            }
        };
    }
}
