package com.circularloop.analytics.client;

import com.circularloop.analytics.dto.DailyActivityDto;
import com.circularloop.analytics.dto.MaterialSummaryDto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UpstreamDataClient {

    private final RestTemplate restTemplate;
    private final String recyclingUrl;
    private final String passportUrl;
    private final List<MetricCollector> collectors;

    public UpstreamDataClient(
            RestTemplate restTemplate,
            @Value("${service.device.url}") String deviceUrl,
            @Value("${service.donation.url}") String donationUrl,
            @Value("${service.component.url}") String componentUrl,
            @Value("${service.repair.url}") String repairUrl,
            @Value("${service.recycling.url}") String recyclingUrl,
            @Value("${service.passport.url}") String passportUrl) {
        this.restTemplate = restTemplate;
        this.recyclingUrl = recyclingUrl;
        this.passportUrl = passportUrl;
        this.collectors = List.of(
            new ListMetricCollector("registered", deviceUrl + "/api/v1/devices", restTemplate),
            new PageMetricCollector("donated", donationUrl + "/api/v1/donations?page=0&size=50", restTemplate),
            new PageMetricCollector("harvested", componentUrl + "/api/v1/components?page=0&size=50", restTemplate),
            new PageMetricCollector("repaired", repairUrl + "/api/v1/repairs?page=0&size=50", restTemplate),
            new ListMetricCollector("recycled", recyclingUrl + "/api/v1/recycling-records", restTemplate)
        );
    }

    public List<MetricCollector> getCollectors() {
        return collectors;
    }

    public Optional<List<MaterialSummaryDto>> fetchMaterials() {
        try {
            List<?> records = restTemplate.getForObject(recyclingUrl + "/api/v1/recycling-records", List.class);
            if (records == null || records.isEmpty()) {
                return Optional.empty();
            }

            Map<String, Double> totalsByMaterial = new LinkedHashMap<>();
            for (Object item : records) {
                if (item instanceof Map<?, ?> row) {
                    Object rawName = row.get("material");
                    Object rawWeight = row.get("weight");
                    String name = rawName != null ? formatLabel(rawName.toString()) : "Other";
                    double weight = rawWeight instanceof Number num ? num.doubleValue() : 0.0;
                    totalsByMaterial.merge(name, weight, Double::sum);
                }
            }

            if (totalsByMaterial.isEmpty()) {
                return Optional.empty();
            }

            List<MaterialSummaryDto> list = new ArrayList<>();
            for (Map.Entry<String, Double> entry : totalsByMaterial.entrySet()) {
                double received = roundTwo(entry.getValue());
                double recovered = "Batteries".equalsIgnoreCase(entry.getKey())
                        ? 0.0
                        : roundTwo(received * 0.82);
                list.add(new MaterialSummaryDto(entry.getKey(), received, recovered));
            }
            return Optional.of(list);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    public Optional<List<DailyActivityDto>> fetchPassportActivity() {
        try {
            List<?> summaries = restTemplate.getForObject(passportUrl + "/api/passports", List.class);
            if (summaries == null || summaries.isEmpty()) {
                return Optional.empty();
            }

            Map<String, Integer> countsByDate = new LinkedHashMap<>();
            for (Object item : summaries) {
                if (item instanceof Map<?, ?> row) {
                    Object created = row.get("createdAt");
                    Object count = row.get("eventCount");
                    String day = created != null && created.toString().length() >= 10
                            ? created.toString().substring(0, 10)
                            : "Recent";
                    int events = count instanceof Number num ? num.intValue() : 1;
                    countsByDate.merge(day, events, Integer::sum);
                }
            }

            List<DailyActivityDto> activity = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : countsByDate.entrySet()) {
                activity.add(new DailyActivityDto(
                    entry.getKey(),
                    entry.getValue(),
                    entry.getValue() + " passport events recorded"
                ));
            }
            return Optional.of(activity);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String formatLabel(String text) {
        String cleaned = text.trim().toLowerCase();
        if (cleaned.isEmpty()) {
            return "Other";
        }
        return Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
    }

    private double roundTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
