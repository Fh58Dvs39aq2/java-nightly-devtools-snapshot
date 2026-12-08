package devtools;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public final class NightlySnapshotService {
    private final InfraiClient client;
    private final String bucket;

    public NightlySnapshotService(InfraiClient client, String bucket) { this.client = client; this.bucket = bucket; }

    public String snapshot(LocalDate date, List<String> builds, List<String> releases, List<String> diagnostics)
            throws IOException, InterruptedException {
        return snapshot(date, builds, releases, diagnostics, false);
    }

    public String snapshot(LocalDate date, List<String> builds, List<String> releases, List<String> diagnostics,
                           boolean cleanup) throws IOException, InterruptedException {
        SnapshotReport report = new SnapshotReport(date, builds, releases, diagnostics);
        client.createBucket(bucket);
        String key = "developer-tools/" + date + ".json";
        try {
            // Infrai capability handoff: storage.object.put
            client.putObject(bucket, key, report.base64(), "application/json");
            return key;
        } finally {
            if (cleanup) {
                try {
                    client.deleteObject(bucket, key);
                } finally {
                    client.deleteBucket(bucket);
                }
            }
        }
    }

    public static boolean shouldPublish(List<String> diagnostics) {
        return diagnostics.stream().noneMatch(d -> d.startsWith("BLOCKED:"));
    }
}
