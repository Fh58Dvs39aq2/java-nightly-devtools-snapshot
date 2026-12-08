package devtools;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

public record SnapshotReport(LocalDate date, List<String> buildEvents, List<String> releases, List<String> diagnostics) {
    public String json() {
        return "{\"date\":\"" + date + "\",\"buildEvents\":" + array(buildEvents)
                + ",\"releases\":" + array(releases) + ",\"diagnostics\":" + array(diagnostics) + "}";
    }

    public String base64() { return Base64.getEncoder().encodeToString(json().getBytes(StandardCharsets.UTF_8)); }

    private static String array(List<String> values) {
        return values.stream().map(v -> "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
                .reduce((a, b) -> a + "," + b).map(s -> "[" + s + "]").orElse("[]");
    }
}
