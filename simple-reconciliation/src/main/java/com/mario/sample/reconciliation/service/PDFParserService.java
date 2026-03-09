package com.mario.sample.reconciliation.service;

import com.mario.sample.reconciliation.model.Record;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * Service for parsing PDF files containing tabular data into Record objects.
 * Extracts text from PDF, detects table structure, and converts rows to Records.
 */
@Service
public class PDFParserService {

    public List<Record> parsePDF(MultipartFile file) throws IOException {
        List<Record> records = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            List<String> lines = text.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();

            if (lines.isEmpty()) {
                return records;
            }

            // First non-empty line is the header
            String headerLine = lines.get(0);
            String delimiter = detectDelimiter(headerLine);
            Map<String, Integer> headerMapping = createHeaderMapping(headerLine, delimiter);

            // Parse data rows
            int rowNumber = 2;
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                List<String> values = splitLine(line, delimiter);

                // Skip lines that don't match header column count (likely not data rows)
                if (values.size() != headerMapping.size()) {
                    continue;
                }

                Record record = new Record(rowNumber, values, headerMapping);
                records.add(record);
                rowNumber++;
            }
        }

        return records;
    }

    /**
     * Detects the delimiter used in the PDF table.
     * Checks for common delimiters: comma, pipe, tab, or multiple spaces.
     */
    private String detectDelimiter(String headerLine) {
        if (headerLine.contains("|")) {
            return "\\|";
        }
        if (headerLine.contains(",")) {
            return ",";
        }
        if (headerLine.contains("\t")) {
            return "\t";
        }
        // Fall back to multiple spaces (common in PDF table extraction)
        return "\\s{2,}";
    }

    private Map<String, Integer> createHeaderMapping(String headerLine, String delimiter) {
        Map<String, Integer> mapping = new HashMap<>();
        String[] headers = headerLine.split(delimiter);

        for (int i = 0; i < headers.length; i++) {
            String header = headers[i].trim();
            if (!header.isEmpty()) {
                mapping.put(header, i);
            }
        }

        return mapping;
    }

    private List<String> splitLine(String line, String delimiter) {
        String[] parts = line.split(delimiter);
        List<String> values = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                values.add(trimmed);
            }
        }
        return values;
    }
}
