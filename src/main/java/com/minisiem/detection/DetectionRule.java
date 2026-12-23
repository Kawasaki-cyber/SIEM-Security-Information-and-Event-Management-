package com.minisiem.detection;

import com.minisiem.model.Alert;
import com.minisiem.model.LogEntry;
import java.util.Optional;

public interface DetectionRule {
    /** Called once per entry, in file order. A rule may keep state (brute force, port scan). */
    Optional<Alert> evaluate(LogEntry entry);
}
