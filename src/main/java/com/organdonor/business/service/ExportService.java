package com.organdonor.business.service;

import com.organdonor.business.dto.DonorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportService {

    private static final Logger log = LoggerFactory.getLogger(ExportService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter FILE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    
    public void exportDonorsToCsv(List<DonorDto> donors, String filePath) throws IOException {
        log.info("Exporting {} donors to CSV: {}", donors.size(), filePath);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {

            
            writer.write('\uFEFF');

            
            writer.write("ID,Ім'я,Прізвище,Дата народження,Стать,Група крові,Телефон,Email,Адреса,Заклад,Статус,Нотатки");
            writer.newLine();

            
            for (DonorDto d : donors) {
                writer.write(String.join(",",
                        safe(d.getId() != null ? d.getId().toString() : ""),
                        csvEscape(d.getFirstName()),
                        csvEscape(d.getLastName()),
                        safe(d.getBirthDate() != null ? d.getBirthDate().toString() : ""),
                        safe(d.getGender()),
                        safe(d.getBloodType()),
                        csvEscape(d.getPhone()),
                        csvEscape(d.getEmail()),
                        csvEscape(d.getAddress()),
                        csvEscape(d.getInstitutionName()),
                        safe(d.getStatus()),
                        csvEscape(d.getNotes())
                ));
                writer.newLine();
            }
        }

        log.info("CSV export completed: {}", filePath);
    }

    
    public void exportDonorsToReport(List<DonorDto> donors, String filePath) throws IOException {
        log.info("Exporting report for {} donors to: {}", donors.size(), filePath);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {

            writer.write('\uFEFF');

            
            writer.write("=".repeat(70));
            writer.newLine();
            writer.write("       ЗВІТ: СПИСОК ДОНОРІВ ОРГАНІВ");
            writer.newLine();
            writer.write("       Дата формування: " + LocalDateTime.now().format(FMT));
            writer.newLine();
            writer.write("=".repeat(70));
            writer.newLine();
            writer.newLine();

            
            long active   = donors.stream().filter(d -> "ACTIVE".equals(d.getStatus())).count();
            long deceased = donors.stream().filter(d -> "DECEASED".equals(d.getStatus())).count();
            long inactive = donors.stream().filter(d -> "INACTIVE".equals(d.getStatus())).count();

            writer.write("ЗВЕДЕНА СТАТИСТИКА:");
            writer.newLine();
            writer.write(String.format("  Всього донорів : %d", donors.size()));
            writer.newLine();
            writer.write(String.format("  Активних       : %d", active));
            writer.newLine();
            writer.write(String.format("  Померлих       : %d", deceased));
            writer.newLine();
            writer.write(String.format("  Неактивних     : %d", inactive));
            writer.newLine();
            writer.newLine();
            writer.write("-".repeat(70));
            writer.newLine();
            writer.newLine();

            
            writer.write("СПИСОК ДОНОРІВ:");
            writer.newLine();
            writer.newLine();

            int num = 1;
            for (DonorDto d : donors) {
                writer.write(String.format("%d. %s %s", num++, safe(d.getFirstName()), safe(d.getLastName())));
                writer.newLine();
                writer.write(String.format("   Дата народження : %s", d.getBirthDate() != null ? d.getBirthDate() : "—"));
                writer.newLine();
                writer.write(String.format("   Стать           : %s", translateGender(d.getGender())));
                writer.newLine();
                writer.write(String.format("   Група крові     : %s", safe(d.getBloodType())));
                writer.newLine();
                writer.write(String.format("   Телефон         : %s", safe(d.getPhone())));
                writer.newLine();
                writer.write(String.format("   Email           : %s", safe(d.getEmail())));
                writer.newLine();
                writer.write(String.format("   Адреса          : %s", safe(d.getAddress())));
                writer.newLine();
                writer.write(String.format("   Заклад          : %s", safe(d.getInstitutionName())));
                writer.newLine();
                writer.write(String.format("   Статус          : %s", translateStatus(d.getStatus())));
                writer.newLine();
                if (d.getNotes() != null && !d.getNotes().isBlank()) {
                    writer.write(String.format("   Нотатки         : %s", d.getNotes()));
                    writer.newLine();
                }
                writer.newLine();
            }

            writer.write("=".repeat(70));
            writer.newLine();
            writer.write("Кінець звіту");
            writer.newLine();
        }

        log.info("Report export completed: {}", filePath);
    }

    

    private String csvEscape(String value) {
        if (value == null || value.isBlank()) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String safe(String value) {
        return value != null ? value : "";
    }

    private String translateGender(String gender) {
        if (gender == null) return "—";
        return switch (gender) {
            case "MALE"   -> "Чоловіча";
            case "FEMALE" -> "Жіноча";
            default       -> gender;
        };
    }

    private String translateStatus(String status) {
        if (status == null) return "—";
        return switch (status) {
            case "ACTIVE"   -> "Активний";
            case "DECEASED" -> "Помер";
            case "INACTIVE" -> "Неактивний";
            default         -> status;
        };
    }

    
    public String generateFileName(String prefix, String ext) {
        return prefix + "_" + LocalDateTime.now().format(FILE_FMT) + "." + ext;
    }
}
