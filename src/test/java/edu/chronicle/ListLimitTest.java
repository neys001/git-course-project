package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {

    @TempDir
    Path tempDir;

    private String runList(String... args) throws IOException {
        Path file = tempDir.resolve("journal.txt");

        String previousFile = System.getProperty("chronicle.file");
        PrintStream previousOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream stream = new PrintStream(
                output, true, StandardCharsets.UTF_8)) {

            System.setProperty("chronicle.file", file.toString());
            System.setOut(stream);

            ChronicleCli.run(args);

            return output.toString(StandardCharsets.UTF_8)
                    .replace("\r\n", "\n");

        } finally {
            System.setOut(previousOut);

            if (previousFile == null) {
                System.clearProperty("chronicle.file");
            } else {
                System.setProperty("chronicle.file", previousFile);
            }
        }
    }

    @Test
    void returnsLastEntriesInOrder() throws IOException {
        Files.write(
                tempDir.resolve("journal.txt"),
                Arrays.asList("First", "Second", "Third"),
                StandardCharsets.UTF_8
        );

        String result = runList("list", "--limit", "2");

        assertEquals("Second\nThird\n", result);
    }

    @Test
    void limitExceedsJournalSize() throws IOException {
        Files.write(
                tempDir.resolve("journal.txt"),
                Arrays.asList("First", "Second", "Third"),
                StandardCharsets.UTF_8
        );

        String result = runList("list", "--limit", "5");

        assertEquals("First\nSecond\nThird\n", result);
    }

    @Test
    void emptyJournalReturnsNothing() throws IOException {
        Files.createFile(tempDir.resolve("journal.txt"));

        assertEquals("", runList("list", "--limit", "2"));
    }

    @Test
    void missingJournalReturnsNothing() throws IOException {
        assertEquals("", runList("list", "--limit", "2"));
    }

    @Test
    void rejectsInvalidLimits() {
        assertThrows(IllegalArgumentException.class,
                () -> runList("list", "--limit", "0"));

        assertThrows(IllegalArgumentException.class,
                () -> runList("list", "--limit", "-1"));

        assertThrows(IllegalArgumentException.class,
                () -> runList("list", "--limit", "abc"));

        assertThrows(IllegalArgumentException.class,
                () -> runList("list", "--limit"));
    }
}