package com.example.collection;

import com.example.collection.entity.Collection;
import com.example.collection.repository.CollectionRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Puts 6 example pickup jobs in the table the first time the service starts
// (like the 6 movies in the lab), so page 0 and page 1 both have data.
// Device 1 is left out on purpose: its pickup is created live in the demo.
@Component
public class DataLoader implements CommandLineRunner {

    private final CollectionRepo collectionRepo;

    public DataLoader(CollectionRepo collectionRepo) {
        this.collectionRepo = collectionRepo;
    }

    @Override
    public void run(String... args) {
        if (collectionRepo.count() > 0) {
            return;
        }
        collectionRepo.save(job(2, "45 Galle Road, Colombo 03", "user2", null, "REQUESTED"));
        collectionRepo.save(job(3, "12 Temple Road, Kandy", "user3", "collector1", "ASSIGNED"));
        collectionRepo.save(job(4, "8 Beach Road, Galle", "user4", "collector2", "PICKED_UP"));
        collectionRepo.save(job(5, "101 Main Street, Negombo", "user5", "collector1", "DELIVERED"));
        collectionRepo.save(job(6, "27 Lake Drive, Kurunegala", "user6", null, "CANCELLED"));
        collectionRepo.save(job(7, "3 Station Road, Colombo 06", "user7", null, "REQUESTED"));
        System.out.println("Collection seed data loaded: 6 example pickup jobs");
    }

    private Collection job(Integer deviceId, String address, String requestedBy,
                           String collector, String status) {
        Collection c = new Collection();
        c.setDeviceId(deviceId);
        c.setAddress(address);
        c.setRequestedByUsername(requestedBy);
        c.setCollectorUsername(collector);
        c.setStatus(status);
        return c;
    }
}
