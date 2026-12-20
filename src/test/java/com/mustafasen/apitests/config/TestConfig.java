package com.mustafasen.apitests.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Test ayarlarını tek bir yerden okur.
 * <p>
 * Öncelik sırası: JVM sistem özelliği (-Dkey=value) &gt; ortam değişkeni (API_BASEURI gibi) &gt; config.properties.
 * Böylece aynı testler kod değiştirmeden farklı ortamlara (test, staging, prod) karşı çalıştırılabilir.
 */
public final class TestConfig {

    private static final String FILE = "config.properties";
    private static final Properties PROPS = load();

    private TestConfig() {
    }

    public static String baseUri() {
        return get("api.baseUri");
    }

    /** Bir isteğin "başarılı" sayılması için kabul edilen azami cevap süresi (milisaniye). */
    public static long maxResponseTimeMs() {
        return Long.parseLong(get("api.maxResponseTimeMs"));
    }

    public static boolean logOnFailure() {
        return Boolean.parseBoolean(get("api.logOnFailure"));
    }

    private static String get(String key) {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if (value == null) {
            value = PROPS.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Eksik test ayarı: " + key);
        }
        return value.trim();
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " classpath üzerinde bulunamadı");
            }
            props.load(in);
            return props;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
