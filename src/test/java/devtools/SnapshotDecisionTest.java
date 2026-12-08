package devtools;

import java.util.List;

public final class SnapshotDecisionTest {
    public static void main(String[] args) {
        if (!NightlySnapshotService.shouldPublish(List.of("INFO: tests passed"))) throw new AssertionError("healthy diagnostics should publish");
        if (NightlySnapshotService.shouldPublish(List.of("BLOCKED: release approval missing"))) throw new AssertionError("blocked diagnostics should stop publishing");
        System.out.println("SnapshotDecisionTest passed");
    }
}
