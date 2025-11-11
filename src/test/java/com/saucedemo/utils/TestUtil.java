package com.saucedemo.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class TestUtil {

    // Reads CSV with header (username,password,expected). Returns Object[][] for TestNG.
    public static Object[][] readCredentialsCsv(String csvPath) {
        List<String[]> rows = new ArrayList<>();
        Path path = Paths.get(csvPath);
        if (!Files.exists(path)) {
            System.err.println("CSV file not found at: " + csvPath);
            return new Object[0][];
        }
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // skip header
                String[] parts = line.split(",", -1);
                if (parts.length >= 3) {
                    rows.add(new String[] { parts[0].trim(), parts[1].trim(), parts[2].trim() });
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        Object[][] data = new Object[rows.size()][3];
        for (int i = 0; i < rows.size(); i++) data[i] = rows.get(i);
        return data;
    }

    // take screenshot and return path
    public static String takeScreenshot(WebDriver driver, String prefix) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date());
            Path destDir = Paths.get("test-output", "screenshots");
            Files.createDirectories(destDir);
            Path dest = destDir.resolve(prefix + "_" + ts + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
