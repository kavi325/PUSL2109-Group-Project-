package com.example.facility;

import com.example.facility.entity.Facility;
import com.example.facility.repository.FacilityRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Puts 6 example facilities in the table the first time the service starts,
// so page 0 and page 1 both have data. Runs only when the table is empty.
@Component
public class DataLoader implements CommandLineRunner {

    private final FacilityRepo facilityRepo;

    public DataLoader(FacilityRepo facilityRepo) {
        this.facilityRepo = facilityRepo;
    }

    @Override
    public void run(String... args) {
        if (facilityRepo.count() > 0) {
            return;
        }
        facilityRepo.save(facility("Negombo E-Waste Collection Point", "Negombo", "Main Street",
                "COLLECTION_POINT", "negombo.collect@circularloop.lk", "ramindri", "VERIFIED"));
        facilityRepo.save(facility("FixIt Repair Shop", "Negombo", "Colombo Road",
                "REPAIR_SHOP", "fixit@circularloop.lk", "nimal", "VERIFIED"));
        facilityRepo.save(facility("GreenParts Recovery Centre", "Gampaha", "Ja-Ela Industrial Zone",
                "RECOVERY_CENTRE", "greenparts@circularloop.lk", "sanduni", "VERIFIED"));
        facilityRepo.save(facility("EcoCycle Recycling Facility", "Colombo", "Colombo 15",
                "RECYCLING_FACILITY", "ecocycle@circularloop.lk", "kasun", "VERIFIED"));
        facilityRepo.save(facility("Kandy Quick Repair", "Kandy", "Peradeniya Road",
                "REPAIR_SHOP", "kandy.repair@circularloop.lk", "tharindu", "PENDING"));
        facilityRepo.save(facility("Galle Scrap Traders", "Galle", "Fort",
                "RECYCLING_FACILITY", "galle.scrap@circularloop.lk", "ishara", "REJECTED"));
        System.out.println("Facility seed data loaded: 6 example facilities");
    }

    private Facility facility(String name, String city, String area, String type,
                              String contactEmail, String posterUsername, String verificationStatus) {
        Facility f = new Facility();
        f.setName(name);
        f.setCity(city);
        f.setArea(area);
        f.setType(type);
        f.setContactEmail(contactEmail);
        f.setPosterUsername(posterUsername);
        f.setVerificationStatus(verificationStatus);
        return f;
    }
}