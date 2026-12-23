package com.minisiem.service;

import com.minisiem.dao.SandboxRunDAO;
import com.minisiem.model.LogEntry;
import com.minisiem.sandbox.FakeSandboxWorker;
import com.minisiem.sandbox.SandboxManager;
import com.minisiem.sandbox.SandboxPolicy;
import com.minisiem.sandbox.SandboxResult;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

/** Import flow: sandbox -> record the run -> hand the validated entries to the detection step. */
public class ImportService {

    /** Plug-in point for Youssef's DetectionEngine + Aya Aassaf's LogDAO/AlertDAO. */
    @FunctionalInterface
    public interface EntryProcessor {
        void process(List<LogEntry> entries) throws Exception;
    }

    // TODO: set to false once the real SandboxWorker is pushed
    private static final boolean USE_FAKE_WORKER = true;

    private final SandboxManager manager;
    private final SandboxRunDAO runDAO = new SandboxRunDAO();
    private EntryProcessor processor = entries -> { };   // does nothing for now

    public ImportService() {
        this.manager = USE_FAKE_WORKER
                ? new SandboxManager(SandboxPolicy.defaults(), FakeSandboxWorker.class.getName())
                : new SandboxManager();
    }

    public void setProcessor(EntryProcessor processor) {
        this.processor = processor;
    }

    public SandboxResult importFile(Path file, String logType, int userId) throws Exception {
        SandboxResult result = manager.analyze(file, logType);
        runDAO.insert(result, userId);                   // history, also for failures
        if (result.isSuccess()) {
            processor.process(result.entries());
        }
        return result;
    }
}
