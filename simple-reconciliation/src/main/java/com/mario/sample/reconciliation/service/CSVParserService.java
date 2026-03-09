package com.mario.sample.reconciliation.service;

import com.mario.sample.reconciliation.model.Record;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

/**
 * Service for parsing CSV files and creating Record objects.
 */
@Service
public class CSVParserService {

    public List<Record> parseCSV(MultipartFile file) throws IOException {
        List<Record> records = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return records; // Empty file
            }
            
            // Parse headers and create mapping
            Map<String, Integer> headerMapping = createHeaderMapping(headerLine);
            
            String line;
            int rowNumber = 2; // Start from 2 since header is row 1
            
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue; // Skip empty lines
                }
                
                List<String> values = parseCSVLine(line);
                Record record = new Record(rowNumber, values, headerMapping);
                records.add(record);
                rowNumber++;
            }
        }
        
        return records;
    }

    private Map<String, Integer> createHeaderMapping(String headerLine) {
        Map<String, Integer> mapping = new HashMap<>();
        String[] headers = parseCSVLine(headerLine).toArray(new String[0]);
        
        for (int i = 0; i < headers.length; i++) {
            mapping.put(headers[i].trim(), i);
        }
        
        return mapping;
    }

    private List<String> parseCSVLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Escaped quote
                    currentValue.append('"');
                    i++; // Skip next quote
                } else {
                    // Toggle quote state
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                // End of field
                values.add(currentValue.toString());
                currentValue = new StringBuilder();
            } else {
                currentValue.append(c);
            }
        }
        
        // Add the last value
        values.add(currentValue.toString());
        
        return values;
    }
}
