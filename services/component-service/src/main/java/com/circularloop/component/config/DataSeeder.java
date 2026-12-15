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
                        new Component(
                                1,
                                "16GB DDR4 RAM",
                                "RAM",
                                "TESTED_WORKING",
                                "AVAILABLE",
                                "amara_tech",
                                "amara@circularloop.lk",
                                "Colombo",
                                "Nugegoda",
                                "https://images.unsplash.com/photo-1562976540-1502c2145186?auto=format&fit=crop&w=600&q=80",
                                "Harvested 16GB DDR4 2666MHz SO-DIMM laptop memory module, tested with zero errors.",
                                12500.0
                        ),
                        new Component(
                                1,
                                "512GB NVMe SSD",
                                "STORAGE",
                                "TESTED_WORKING",
                                "AVAILABLE",
                                "kasun_repairs",
                                "kasun@circularloop.lk",
                                "Colombo",
                                "Dehiwala",
                                "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?auto=format&fit=crop&w=600&q=80",
                                "M.2 2280 NVMe PCIe Gen3 SSD with 94% health remaining, wiped and ready for reuse.",
                                14500.0
                        ),
                        new Component(
                                1,
                                "15.6-inch FHD Screen",
                                "SCREEN",
                                "UNTESTED",
                                "AVAILABLE",
                                "nimali_parts",
                                "nimali@circularloop.lk",
                                "Kandy",
                                "Peradeniya",
                                "https://images.unsplash.com/photo-1588872657578-7efd1f1555ed?auto=format&fit=crop&w=600&q=80",
                                "Matte 1920x1080 IPS 30-pin eDP display panel pulled from a laptop with motherboard fault.",
                                18000.0
                        ),
                        new Component(
                                2,
                                "4-Cell Li-Ion Battery",
                                "BATTERY",
                                "TESTED_WORKING",
                                "RESERVED",
                                "dineth_lab",
                                "dineth@circularloop.lk",
                                "Galle",
                                "Fort",
                                "https://images.unsplash.com/photo-1619642751034-765dfdf7c58e?auto=format&fit=crop&w=600&q=80",
                                "Original 56Wh 4-cell battery holding 85% design capacity, tested for 3 hours runtime.",
                                9500.0
                        ),
                        new Component(
                                2,
                                "Backlit Chiclet Keyboard",
                                "KEYBOARD",
                                "TESTED_WORKING",
                                "AVAILABLE",
                                "tharindu_fix",
                                "tharindu@circularloop.lk",
                                "Colombo",
                                "Bambalapitiya",
                                "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=600&q=80",
                                "US-layout backlit replacement keyboard, all keys and white LEDs verified working.",
                                6500.0
                        ),
                        new Component(
                                2,
                                "Aluminum Top Housing",
                                "HOUSING",
                                "UNTESTED",
                                "AVAILABLE",
                                "sajith_recycle",
                                "sajith@circularloop.lk",
                                "Gampaha",
                                "Negombo",
                                "",
                                "Brushed aluminum lid assembly with hinges intact and minor surface scratches.",
                                4500.0
                        )
                ));
            }
        };
    }
}
