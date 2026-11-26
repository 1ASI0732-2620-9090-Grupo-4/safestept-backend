package com.safestep.platform.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SeedDataEncodingTest {

    /** UTF-8 text that was read as Latin-1 or as a DOS code page leaves these characters behind. */
    private static final Pattern MOJIBAKE = Pattern.compile("[ÃÂ├┤┬]");

    @Test
    @DisplayName("the seed data should not contain text damaged by a wrong character encoding (AAA)")
    void seedData_HasNoMojibake() throws IOException {
        // Arrange
        try (InputStream stream = getClass().getResourceAsStream("/safestep-seed.json")) {
            assertNotNull(stream, "safestep-seed.json must be on the classpath");
            String seed = new String(stream.readAllBytes(), StandardCharsets.UTF_8);

            // Act
            long damaged = MOJIBAKE.matcher(seed).results().count();

            // Assert
            assertEquals(0, damaged, "The seed contains characters such as 'Ã' that come from a wrong encoding");
        }
    }
}
