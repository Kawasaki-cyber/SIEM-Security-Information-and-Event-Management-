package com.minisiem.model;

import java.time.LocalDateTime;

/** One normalized log line. Unknown fields are null. */
public record LogEntry(
        LocalDateTime timestamp,
        String sourceIp,
        Integer destinationPort,
        String username,
        String eventType,   // LOGIN_FAILED, LOGIN_SUCCESS, HTTP_REQUEST, CONNECTION
        String url,
        Integer statusCode,
        String rawLine) {
}
