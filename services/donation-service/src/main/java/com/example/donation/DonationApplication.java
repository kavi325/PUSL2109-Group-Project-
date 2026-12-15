package com.example.donation;

import com.example.donation.entity.Donation;
import com.example.donation.repository.DonationRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DonationApplication {

    public static void main(String[] args) {
        SpringApplication.run(DonationApplication.class, args);
    }

    @Bean
    CommandLineRunner seedDonations(DonationRepo donationRepo) {
        return args -> {
            if (donationRepo.count() > 0) {
                return;
            }

            donationRepo.save(createDonation(1, "Dell Latitude 5420 Laptop",
                    "Refurbished laptop ready for a university student", "OPEN",
                    "nimal.perera", "nimal.perera@example.com", "Colombo", "Malabe",
                    "https://example.com/images/dell-latitude.jpg"));
            donationRepo.save(createDonation(2, "Samsung Galaxy A12 Phone",
                    "Working smartphone with charger", "OPEN",
                    "amaya.silva", "amaya.silva@example.com", "Kandy", "Peradeniya",
                    "https://example.com/images/samsung-galaxy.jpg"));
            donationRepo.save(createDonation(3, "HP EliteBook 840 Laptop",
                    "Reliable laptop suitable for study and office work", "REQUESTED",
                    "kasun.jayawardena", "kasun.j@example.com", "Galle", "Habaraduwa",
                    "https://example.com/images/hp-elitebook.jpg"));
            donationRepo.save(createDonation(4, "Lenovo Tab M10 Tablet",
                    "Tablet in good condition with protective case", "APPROVED",
                    "tharushi.fonseka", "tharushi.f@example.com", "Colombo", "Nugegoda",
                    "https://example.com/images/lenovo-tablet.jpg"));
            donationRepo.save(createDonation(5, "Acer Aspire 5 Laptop",
                    "Working laptop with charger for a university student", "OPEN",
                    "isuru.fernando", "isuru.f@example.com", "Kandy", "Katugastota",
                    "https://example.com/images/acer-aspire.jpg"));
            donationRepo.save(createDonation(6, "Asus VivoBook 15",
                    "Donor withdrew listing before pickup", "CANCELLED",
                    "dinuka.bandara", "dinuka.b@example.com", "Galle", "Hikkaduwa",
                    "https://example.com/images/asus-vivobook.jpg"));
        };
    }

    private Donation createDonation(int deviceId, String title, String description, String status,
                                    String posterUsername, String contactEmail, String city,
                                    String area, String imageUrl) {
        Donation donation = new Donation();
        donation.setDeviceId(deviceId);
        donation.setTitle(title);
        donation.setDescription(description);
        donation.setStatus(status);
        donation.setPosterUsername(posterUsername);
        donation.setContactEmail(contactEmail);
        donation.setCity(city);
        donation.setArea(area);
        donation.setImageUrl(imageUrl);
        return donation;
    }
}
