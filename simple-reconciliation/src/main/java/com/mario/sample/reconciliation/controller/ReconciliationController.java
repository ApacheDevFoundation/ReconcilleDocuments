package com.mario.sample.reconciliation.controller;

import com.mario.sample.reconciliation.model.ReconciliationResult;
import com.mario.sample.reconciliation.model.Record;
import com.mario.sample.reconciliation.service.CSVParserService;
import com.mario.sample.reconciliation.service.PDFParserService;
import com.mario.sample.reconciliation.service.ReconciliationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST controller for reconciliation operations.
 */
@RestController
@RequestMapping("/api/reconcile")
public class ReconciliationController {

    private final CSVParserService csvParserService;
    private final PDFParserService pdfParserService;
    private final ReconciliationService reconciliationService;

    @Autowired
    public ReconciliationController(CSVParserService csvParserService,
                                   PDFParserService pdfParserService,
                                   ReconciliationService reconciliationService) {
        this.csvParserService = csvParserService;
        this.pdfParserService = pdfParserService;
        this.reconciliationService = reconciliationService;
    }

    @PostMapping
    public ResponseEntity<ReconciliationResult> reconcileFiles(
            @RequestParam("file1") MultipartFile file1,
            @RequestParam("file2") MultipartFile file2,
            @RequestParam(value = "keyColumn", defaultValue = "auto") String keyColumn) {
        
        try {
            // Validate files
            if (file1.isEmpty() || file2.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Parse files (CSV or PDF based on extension)
            List<Record> file1Records = parseFile(file1);
            List<Record> file2Records = parseFile(file2);

            // Resolve key column - if auto, use first column from headers
            String resolvedKey = keyColumn;
            if ("auto".equalsIgnoreCase(keyColumn) && !file1Records.isEmpty()) {
                resolvedKey = file1Records.get(0).getHeaderMapping().entrySet().stream()
                    .min(java.util.Map.Entry.comparingByValue())
                    .map(java.util.Map.Entry::getKey)
                    .orElse(keyColumn);
            }

            // Perform reconciliation
            ReconciliationResult result = reconciliationService.reconcile(
                file1.getOriginalFilename(), 
                file2.getOriginalFilename(),
                file1Records, 
                file2Records,
                resolvedKey
            );

            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Reconciliation API is running");
    }

    private List<Record> parseFile(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();
        if (filename != null && filename.toLowerCase().endsWith(".pdf")) {
            return pdfParserService.parsePDF(file);
        }
        return csvParserService.parseCSV(file);
    }
}
