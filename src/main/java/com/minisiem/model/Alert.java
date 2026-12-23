package com.minisiem.model;

import java.time.LocalDateTime;

public record Alert(
        String ruleType,     // same value as rules.type in the database
        Severity severity,
        String sourceIp,
        LocalDateTime detectedAt,
        String description,
        LogEntry trigger) {
}
