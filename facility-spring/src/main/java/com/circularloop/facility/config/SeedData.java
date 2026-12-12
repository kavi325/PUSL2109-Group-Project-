package com.circularloop.facility.config;

import com.circularloop.facility.model.Facility;
import com.circularloop.facility.repository.FacilityRepository;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Adds sample facilities the first time the app runs, so your demo is not empty. */
@Component
public class SeedData implements CommandLineRunner {

    private final FacilityRepository repo;

    public SeedData(FacilityRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        repo.saveAll(List.of(
            make("Negombo E-Waste Collection Point", "collection_point", "12 Main Street, Negombo", "Negombo", "0312223344",
                "Mon-Sat 8am-5pm", "Drop old devices here for CircularLoop.", Set.of("phone", "laptop", "tablet"),
                Set.of("drop-off", "pickup scheduling"), true),
            make("FixIt Repair Shop", "repair_shop", "45 Colombo Road, Negombo", "Negombo", "0312225566",
                "Mon-Fri 9am-6pm", "Repairs and refurbishes phones and laptops.", Set.of("phone", "laptop"),
                Set.of("battery replacement", "screen replacement", "keyboard replacement"), true),
            make("GreenParts Recovery Centre", "recovery_centre", "8 Industrial Zone, Ja-Ela", "Gampaha", "0112233445",
                "Mon-Fri 8am-4pm", "Removes and tests reusable parts (RAM, SSD, screens).", Set.of("phone", "laptop", "tablet"),
                Set.of("parts harvesting", "component testing"), true),
            make("EcoCycle Recycling Facility", "recycling_facility", "3 Recycling Park, Colombo 15", "Colombo", "0114455667",
                "Mon-Sat 8am-5pm", "Breaks down what is left and records recovered materials.",
                Set.of("phone", "laptop", "tablet", "battery"), Set.of("material recovery", "authorised battery handling"), true),
            make("Unchecked Shop (waiting for admin)", "repair_shop", "99 Test Lane, Kandy", "Kandy", "0812223344",
                "Mon-Fri 9am-5pm", "Not verified yet - used to demo the verification step.", Set.of("phone"),
                Set.of("screen replacement"), false)
        ));
    }

    private Facility make(String name, String type, String address, String area, String phone, String hours,
                          String description, Set<String> accepts, Set<String> offers, boolean verified) {
        Facility f = new Facility();
        f.setName(name);
        f.setType(type);
        f.setAddress(address);
        f.setArea(area);
        f.setPhone(phone);
        f.setOpeningHours(hours);
        f.setDescription(description);
        f.setAccepts(new LinkedHashSet<>(accepts));
        f.setOffers(new LinkedHashSet<>(offers));
        f.setCreatedBy("seed");
        f.setVerified(verified);
        if (verified) {
            f.setVerifiedBy("seed");
            f.setVerifiedAt(Instant.now());
        }
        return f;
    }
}
