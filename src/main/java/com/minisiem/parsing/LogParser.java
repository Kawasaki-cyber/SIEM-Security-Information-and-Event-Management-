package com.minisiem.parsing;

import com.minisiem.model.LogEntry;
import java.util.Optional;

public interface LogParser {
    /** Returns empty if the line is malformed. Never throws for bad input. */
    Optional<LogEntry> parse(String line);
}
