package com.mangomart.utils;

import java.nio.file.Files;
import java.nio.file.Path;

import com.mangomart.models.TestData;

/**
 * The single place where tests get their data from.
 *
 * First call of a run: random data is generated and written to the JSON file.
 * Every call: the data is read back from that JSON file, so the file is always the source of truth.
 * Tests can change the data (for example save the order id) and call save().
 */
public final class TestDataStore {

    private static boolean preparedThisRun = false;

    private TestDataStore() { }

    public static Path path() {
        return Path.of(ConfigReader.get("testdata.path", "test-data/testdata.json"));
    }

    public static synchronized TestData get() {
        if (!preparedThisRun) {
            boolean reuse = ConfigReader.getBoolean("testdata.reuse", false) && Files.exists(path());
            if (!reuse) {
                JsonUtils.write(TestDataFactory.generate(), path());
            }
            preparedThisRun = true;
        }
        return JsonUtils.read(path(), TestData.class);
    }

    public static synchronized void save(TestData data) {
        JsonUtils.write(data, path());
    }
}
