package com.minisiem.model;

import java.time.LocalDateTime;

/** One row of the sandbox_runs table, with the username of who launched it. */
public record SandboxRun(
        long id,
        String fileName,
        String sha256,
        String status,
        int linesRead,
        int linesRejected,
        long durationMs,
        LocalDateTime startedAt,
        String username) {
}
