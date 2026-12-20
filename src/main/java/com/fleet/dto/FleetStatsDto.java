package com.fleet.dto;

import java.util.Map;

public record FleetStatsDto(
        int totalVehicles,
        double totalFleetValue,
        Map<String, Long> countByType,
        long pendingRequests,
        long completedRequests
) {
}
