package devtools;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class InfraiClient {
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final String key;
    private final String base = "https://api.infrai.cc";

    public InfraiClient(String key) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
        this.key = key;
    }

    public void createBucket(String name) throws IOException, InterruptedException {
        call("POST", "/v1/storage/bucket/create", "{\"name\":\"" + escape(name) + "\"}");
    }

    public void putObject(String bucket, String objectKey, String dataBase64, String contentType)
            throws IOException, InterruptedException {
        String body = "{\"data_base64\":\"" + dataBase64 + "\",\"content_type\":\"" + escape(contentType) + "\"}";
        call("PUT", "/v1/storage/object/put/" + path(bucket) + "/" + path(objectKey), body);
    }

    public void deleteObject(String bucket, String objectKey) throws IOException, InterruptedException {
        call("DELETE", "/v1/storage/object/delete/" + path(bucket) + "/" + path(objectKey), "");
    }

    public void deleteBucket(String bucket) throws IOException, InterruptedException {
        call("DELETE", "/v1/storage/bucket/delete/" + path(bucket), "");
    }

    private String call(String method, String path, String body) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                    .timeout(Duration.ofSeconds(30)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false")) throw new IOException("Infrai request rejected: " + envelope);
            if (response.statusCode() == 429 && attempt < 3) {
                Thread.sleep((long) Math.pow(2, attempt) * 500L);
                continue;
            }
            if (response.statusCode() >= 500) throw new IOException("Infrai transport failure: HTTP " + response.statusCode());
            return envelope;
        }
        throw new IOException("Infrai request could not be completed");
    }

    private static String path(String value) { return value.replace(" ", "%20"); }
    private static String escape(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
