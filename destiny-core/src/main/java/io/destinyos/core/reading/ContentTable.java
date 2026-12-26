package io.destinyos.core.reading;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Authored Vietnamese prose, one {@code key = paragraph} per line, kept in
 * resource files so it can be read and edited without touching Java.
 *
 * <p>A missing key throws instead of returning null: a hole in the prose is a
 * bug in the content file, and each engine has a completeness test for it.
 */
public final class ContentTable {

    private final String name;
    private final Map<String, String> entries;

    private ContentTable(String name, Map<String, String> entries) {
        this.name = name;
        this.entries = Map.copyOf(entries);
    }

    /** Loads and merges UTF-8 resources, resolved from the owner's module. */
    public static ContentTable load(Class<?> owner, String... resources) {
        Map<String, String> entries = new HashMap<>();
        for (String resource : resources) {
            try (InputStream in = owner.getResourceAsStream(resource)) {
                if (in == null) {
                    throw new IllegalStateException("Missing content resource " + resource);
                }
                var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                    if (line.isBlank() || line.startsWith("#")) {
                        continue;
                    }
                    int split = line.indexOf(" = ");
                    if (split < 0 || entries.put(line.substring(0, split).trim(),
                            line.substring(split + 3).trim()) != null) {
                        throw new IllegalStateException(
                                "Malformed or duplicate entry in " + resource + ": " + line);
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return new ContentTable(String.join(", ", resources), entries);
    }

    public String get(String key) {
        String text = entries.get(key);
        if (text == null) {
            throw new IllegalStateException("No content for '" + key + "' in " + name);
        }
        return text;
    }

    public Set<String> keys() {
        return entries.keySet();
    }
}
