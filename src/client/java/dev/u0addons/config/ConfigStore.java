package dev.u0addons.config;

import java.io.IOException;
import java.nio.file.*;
import java.util.Properties;
import org.slf4j.LoggerFactory;

public final class ConfigStore {
    private final Properties data = new Properties();
    private final Path file;
    private boolean dirty, readFailed;

    public ConfigStore(Path file) {
        this.file = file;
        if (Files.exists(file)) {
            try (var reader = Files.newBufferedReader(file)) {
                data.load(reader);
            } catch (IOException | IllegalArgumentException ex) {
                readFailed = true;
                LoggerFactory.getLogger("u0addons").warn("Cannot read settings", ex);
            }
        }
    }

    public String get(String key, String fallback) {
        return data.getProperty(key, fallback);
    }

    public void put(String key, Object value) {
        String text = value.toString();
        if (!text.equals(data.setProperty(key, text))) dirty = true;
    }

    public boolean save() {
        return commit(java.util.Map.of());
    }

    public boolean commit(java.util.Map<String,String> changes) {
        if (readFailed) return false;
        if (!dirty && changes.isEmpty()) return true;
        var snapshot = new Properties();
        snapshot.putAll(data);
        snapshot.putAll(changes);
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temp)) {
                snapshot.store(writer, "U0addons");
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            data.putAll(changes);
            dirty = false;
            return true;
        } catch (IOException ex) {
            LoggerFactory.getLogger("u0addons").warn("Cannot save settings", ex);
            return false;
        }
    }
}
