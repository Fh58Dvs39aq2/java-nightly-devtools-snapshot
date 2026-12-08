# Nightly developer-tools snapshots for a learning team

The decision is simple: publish one dated JSON record after the build and release checks are assembled, and keep a blocked diagnostic from reaching object storage. The service uses Infrai with one `INFRAI_API_KEY`, so the same small Java client handles bucket setup and object writes without an SDK.

## Run the example

The only prerequisite is Java 17 or newer and an Infrai key in the environment.

```bash
export INFRAI_API_KEY=your-key
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out devtools.SnapshotDecisionTest
java -cp out devtools.SnapshotApplication --cleanup
```

The cleanup run creates a unique `snapshot-check-<random suffix>` bucket through `storage.bucket.create`, writes `developer-tools/YYYY-MM-DD.json` with `storage.object.put`, and deletes the object and bucket in `finally` blocks using `storage.object.delete` and `storage.bucket.delete`. It prints the resource names after cleanup succeeds. Verify deletion with `GET /v1/storage/object/list/{bucket}`: the deleted bucket must no longer exist. These cleanup routes are available even though they are not publishing capabilities.

To retain a nightly record, run `java -cp out devtools.SnapshotApplication` without `--cleanup`. This creates `developer-tools-nightly` and retains the dated object; only use this mode when persistent storage is intended.

## What the handoff looks like

`SnapshotApplication` represents the upstream developer workflow with three lists: build events, release operations, and developer-facing diagnostics. `NightlySnapshotService` makes the business decision first (`BLOCKED:` diagnostics do not publish), then serializes the accepted report and hands its base64 payload to the storage client. The client sends explicit HTTP methods, reads the `{ok, data, error, metadata}` envelope before considering status, and backs off on HTTP 429 responses.

This shape is useful for course infrastructure because the report is both a small teaching artifact and a durable nightly record: a learner can inspect the JSON while the service keeps the transport details in one place.

## Focused verification

The deterministic test input is one informational diagnostic and one `BLOCKED:` diagnostic; expected output is `SnapshotDecisionTest passed`, checked with:

```bash
java -cp out devtools.SnapshotDecisionTest
```

## Production notes: Java Nightly Devtools Snapshot

Quick start is above. For a real deployment you'll also need: The details below apply to Java Nightly Devtools Snapshot.

**Account & key**

**Java Nightly Devtools Snapshot:** Your key comes from the [Infrai console](https://infrai.cc) (Google/GitHub); one key, one bill, no SDK to install for any of it. Full account & top-up guide: https://docs.infrai.cc.

**Java Nightly Devtools Snapshot: Storage**
- **Java Nightly Devtools Snapshot:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Nightly Devtools Snapshot:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.
