package com.circularloop.analytics.client;

import java.util.List;
import java.util.Optional;
import org.springframework.web.client.RestTemplate;

public class ListMetricCollector implements MetricCollector {

    private final String categoryName;
    private final String endpointUrl;
    private final RestTemplate restTemplate;

    public ListMetricCollector(String categoryName, String endpointUrl, RestTemplate restTemplate) {
        this.categoryName = categoryName;
        this.endpointUrl = endpointUrl;
        this.restTemplate = restTemplate;
    }

    @Override
    public String category() {
        return categoryName;
    }

    @Override
    public Optional<Integer> fetchCount() {
        try {
            List<?> items = restTemplate.getForObject(endpointUrl, List.class);
            if (items == null) {
                return Optional.empty();
            }
            return Optional.of(items.size());
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
