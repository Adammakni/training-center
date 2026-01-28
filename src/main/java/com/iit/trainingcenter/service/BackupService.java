package com.iit.trainingcenter.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class BackupService {

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.username}")
    private String dbUsername;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    public String generateBackup() {
        log.info("💾 Starting database backup process...");

        // Extract database name from URL
        String dbName = dbUrl.substring(dbUrl.lastIndexOf("/") + 1);
        if (dbName.contains("?")) {
            dbName = dbName.substring(0, dbName.indexOf("?"));
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "backup_" + dbName + "_" + timestamp + ".sql";

        try {
            // For MySQL, we'll try to use mysqldump if available in the system/container
            // In Docker, this requires mysql-client to be installed
            ProcessBuilder pb = new ProcessBuilder(
                    "mysqldump",
                    "-u" + dbUsername,
                    "-p" + dbPassword,
                    dbName);

            Process process = pb.start();

            StringBuilder sqlContent = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sqlContent.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                log.info("✅ Backup generated successfully: {}", fileName);
                return sqlContent.toString();
            } else {
                log.error("❌ mysqldump failed with exit code: {}", exitCode);
                return "-- Error: mysqldump failed. Ensure mysql-client is installed.";
            }

        } catch (Exception e) {
            log.error("❌ Backup failed: {}", e.getMessage());
            return "-- Error: " + e.getMessage();
        }
    }
}
