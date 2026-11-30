package com.travelplanner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

@SpringBootApplication
public class BackendApplication {

    public static void main(String[] args) {
        loadDotEnv();
        fixDatabaseUrl();
        SpringApplication.run(BackendApplication.class, args);
    }

    private static void fixDatabaseUrl() {
        String dbUrl = System.getenv("SPRING_DATASOURCE_URL");
        if (dbUrl == null || dbUrl.isEmpty()) {
            dbUrl = System.getenv("DATABASE_URL");
        }
        if (dbUrl == null || dbUrl.isEmpty()) {
            dbUrl = System.getProperty("SPRING_DATASOURCE_URL");
        }
        if (dbUrl == null || dbUrl.isEmpty()) {
            dbUrl = System.getProperty("spring.datasource.url");
        }
        if (dbUrl != null) {
            if (!dbUrl.startsWith("jdbc:")) {
                if (dbUrl.startsWith("postgres://")) {
                    dbUrl = "jdbc:postgresql://" + dbUrl.substring("postgres://".length());
                } else if (dbUrl.startsWith("postgresql://")) {
                    dbUrl = "jdbc:postgresql://" + dbUrl.substring("postgresql://".length());
                }
            }
            System.setProperty("SPRING_DATASOURCE_URL", dbUrl);
            System.setProperty("spring.datasource.url", dbUrl);
        }
    }

    private static void loadDotEnv() {
        File[] envFiles = new File[] { new File(".env"), new File("../.env") };
        for (File f : envFiles) {
            if (f.exists() && f.isFile()) {
                try {
                    List<String> lines = Files.readAllLines(f.toPath());
                    for (String line : lines) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                            continue;
                        }
                        int idx = line.indexOf('=');
                        String key = line.substring(0, idx).trim();
                        String value = line.substring(idx + 1).trim();
                        if (System.getProperty(key) == null && System.getenv(key) == null) {
                            System.setProperty(key, value);
                        }
                    }
                } catch (Exception ignored) {
                }
                break;
            }
        }
    }
}
