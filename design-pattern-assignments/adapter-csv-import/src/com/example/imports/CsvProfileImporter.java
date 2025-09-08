package com.example.imports;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class CsvProfileImporter implements ProfileImporter {
    private final NaiveCsvReader csvReader;
    private final ProfileService profileService;

    public CsvProfileImporter(NaiveCsvReader csvReader, ProfileService profileService) {
        this.csvReader = Objects.requireNonNull(csvReader, "csvReader");
        this.profileService = Objects.requireNonNull(profileService, "profileService");
    }

    @Override
    public int importFrom(Path csvFile) {
        Objects.requireNonNull(csvFile, "csvFile");
        List<String[]> rows = csvReader.read(csvFile);
        int imported = 0;

        for (String[] row : rows) {
            if (row.length < 3) {
                System.out.println("Skipping invalid row: insufficient columns");
                continue;
            }

            String id = row[0].trim();
            String email = row[1].trim();
            String displayName = row[2].trim();

            if (id.isEmpty() || email.isEmpty()) {
                System.out.println("Skipping invalid row: missing id or email");
                continue;
            }

            if (!email.contains("@")) {
                System.out.println("Skipping invalid row: bad email format - " + email);
                continue;
            }

            try {
                profileService.createProfile(id, email, displayName);
                imported++;
            } catch (Exception e) {
                System.out.println("Skipping row due to error: " + e.getMessage());
            }
        }

        return imported;
    }
}
