package devtools;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class SnapshotApplication {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        boolean cleanup = args.length == 1 && args[0].equals("--cleanup");
        if (args.length > 0 && !cleanup) throw new IllegalArgumentException("Usage: SnapshotApplication [--cleanup]");
        String bucket = cleanup ? "snapshot-check-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20)
                : "developer-tools-nightly";
        NightlySnapshotService service = new NightlySnapshotService(new InfraiClient(key), bucket);
        List<String> diagnostics = List.of("INFO: course catalog build completed");
        if (!NightlySnapshotService.shouldPublish(diagnostics)) throw new IllegalStateException("snapshot blocked");
        String objectKey = service.snapshot(LocalDate.now(), List.of("build-1842:passed"),
                List.of("release-2026.09:published"), diagnostics, cleanup);
        System.out.println(cleanup ? "Nightly snapshot created and cleaned up: " + bucket + "/" + objectKey
                : "Nightly snapshot stored at " + objectKey);
    }
}
