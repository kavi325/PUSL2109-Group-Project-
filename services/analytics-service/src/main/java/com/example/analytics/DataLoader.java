package com.example.analytics;

import com.example.analytics.entity.Summary;
import com.example.analytics.repository.SummaryRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Loads 6 example summary rows on first start so pagination and Postman tests work immediately.
@Component
public class DataLoader implements CommandLineRunner {

    private final SummaryRepo summaryRepo;

    public DataLoader(SummaryRepo summaryRepo) {
        this.summaryRepo = summaryRepo;
    }

    @Override
    public void run(String... args) {
        if (summaryRepo.count() > 0) {
            return;
        }
        summaryRepo.save(row("REGISTERED", 5, "Device 1 Dell laptop and 4 starter devices registered"));
        summaryRepo.save(row("DONATED", 1, "Working Samsung phone handed over to student"));
        summaryRepo.save(row("REPAIRED", 1, "HP Pavilion laptop keyboard and battery repaired"));
        summaryRepo.save(row("REFURBISHED", 1, "Repaired laptop cleaned and checked for reuse"));
        summaryRepo.save(row("HARVESTED", 2, "Dell laptop RAM and SSD listed on exchange"));
        summaryRepo.save(row("RECYCLED", 1, "Dell laptop dead main board processed safely"));
        System.out.println("Analytics seed data loaded: 6 example summaries");
    }

    private Summary row(String category, Integer totalCount, String note) {
        Summary s = new Summary();
        s.setCategory(category);
        s.setTotalCount(totalCount);
        s.setNote(note);
        return s;
    }
}
