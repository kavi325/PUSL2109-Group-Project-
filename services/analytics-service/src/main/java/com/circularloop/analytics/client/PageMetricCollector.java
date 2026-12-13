package com.circularloop.analytics.client;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.web.client.RestTemplate;

public class PageMetricCollector implements MetricCollector {

    private final String categoryName;
    private final String endpointUrl;
    private final RestTemplate restTemplate;

    public PageMetricCollector(String categoryName, String endpointUrl, RestTemplate restTemplate) {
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
            Map<?, ?> response = restTemplate.getForObject(endpointUrl, Map.class);
            if (response == null) {
                return Optional.empty();
            }
            Object total = response.get("totalElements");
            if (total instanceof Number number) {
                return Optional.of(number.intValue());
            }
            Object content = response.get("content");
            if (content instanceof List<?> list) {
                return Optional.of(list.size());
            }
            return Optional.empty();
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
