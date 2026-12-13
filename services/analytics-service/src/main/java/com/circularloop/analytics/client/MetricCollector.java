package com.circularloop.analytics.client;

import java.util.Optional;

public interface MetricCollector {

    String category();

    Optional<Integer> fetchCount();
}
