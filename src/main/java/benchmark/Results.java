package benchmark;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Results {
    private final Path directory;

    public Results(Path root, String experiment, int scenario) throws IOException {
        final Path scenarioDirectory = Files.createDirectories(
                root.resolve(experiment).resolve("scenario-" + scenario));

        final Instant startedAt = Instant.now();
        final String localTime = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH'h'mm'm'ss's'")
                .withZone(ZoneId.systemDefault())
                .format(startedAt);
        directory = Files.createDirectory(scenarioDirectory.resolve(localTime));

        record("started_at_utc", startedAt.toString());
    }

    public Path directory() { return directory.toAbsolutePath(); }

    public void record(String key, String value) throws IOException {
        Files.writeString(directory.resolve("context.txt"), key + "=\n" + value + "\n\n",
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public void save(String name, String text) throws IOException {
        Files.writeString(directory.resolve(name), text, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
    }

    public BufferedWriter openFile(final String fileName) throws IOException {
        return Files.newBufferedWriter(directory.resolve(fileName + ".txt"), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW);
    }

}
