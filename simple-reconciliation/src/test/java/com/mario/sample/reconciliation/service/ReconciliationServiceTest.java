package com.mario.sample.reconciliation.service;

import com.mario.sample.reconciliation.model.Record;
import com.mario.sample.reconciliation.model.RecordPair;
import com.mario.sample.reconciliation.model.ReconciliationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ReconciliationServiceTest {

    private ReconciliationService reconciliationService;

    @BeforeEach
    void setUp() {
        reconciliationService = new ReconciliationService();
    }

    @Test
    void testReconcileExactMatches() {
        // Create identical records
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",
            "TXN002,Transfer,50.00,WALLET456"
        );
        
        List<Record> file2Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",
            "TXN002,Transfer,50.00,WALLET456"
        );

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(2, result.getMatchingRecords());
        assertEquals(0, result.getUnmatchedFile1Count());
        assertEquals(0, result.getUnmatchedFile2Count());
        assertEquals(0, result.getSimilarRecords().size());
        assertEquals("file1.csv", result.getFile1Name());
        assertEquals("file2.csv", result.getFile2Name());
    }

    @Test
    void testReconcileNoMatches() {
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",
            "TXN002,Transfer,50.00,WALLET456"
        );
        
        List<Record> file2Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN003,Payment,200.00,WALLET789",
            "TXN004,Transfer,75.00,WALLET012"
        );

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(0, result.getMatchingRecords());
        assertEquals(2, result.getUnmatchedFile1Count());
        assertEquals(2, result.getUnmatchedFile2Count());
        assertEquals(0, result.getSimilarRecords().size());
    }

    @Test
    void testReconcileSimilarRecords() {
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",
            "TXN002,Transfer,50.00,WALLET456"
        );
        
        List<Record> file2Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",  // Exact match
            "TXN002,Transfer,55.00,WALLET456"   // Similar - different amount
        );

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(1, result.getMatchingRecords()); // TXN001
        assertEquals(0, result.getUnmatchedFile1Count());
        assertEquals(0, result.getUnmatchedFile2Count());
        assertEquals(1, result.getSimilarRecords().size()); // TXN002

        RecordPair similarPair = result.getSimilarRecords().get(0);
        assertEquals("TXN002", similarPair.getRecord1().get("TransactionID"));
        assertEquals("TXN002", similarPair.getRecord2().get("TransactionID"));
        assertEquals("50.00", similarPair.getRecord1().get("Amount"));
        assertEquals("55.00", similarPair.getRecord2().get("Amount"));
    }

    @Test
    void testReconcileMixedScenario() {
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",  // Exact match
            "TXN002,Transfer,50.00,WALLET456",   // Similar
            "TXN003,Deposit,25.00,WALLET789"     // No match
        );
        
        List<Record> file2Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",  // Exact match
            "TXN002,Transfer,55.00,WALLET456",   // Similar
            "TXN004,Withdrawal,75.00,WALLET012"  // No match
        );

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(1, result.getMatchingRecords()); // TXN001
        assertEquals(1, result.getUnmatchedFile1Count()); // TXN003
        assertEquals(1, result.getUnmatchedFile2Count()); // TXN004
        assertEquals(1, result.getSimilarRecords().size()); // TXN002
    }

    @Test
    void testReconcileEmptyFiles() {
        List<Record> file1Records = new ArrayList<>();
        List<Record> file2Records = new ArrayList<>();

        ReconciliationResult result = reconciliationService.reconcile(
            "empty1.csv", "empty2.csv", file1Records, file2Records
        );

        assertEquals(0, result.getMatchingRecords());
        assertEquals(0, result.getUnmatchedFile1Count());
        assertEquals(0, result.getUnmatchedFile2Count());
        assertEquals(0, result.getSimilarRecords().size());
        assertEquals(0, result.getTotalRecordsFile1());
        assertEquals(0, result.getTotalRecordsFile2());
    }

    @Test
    void testReconcileOneEmptyFile() {
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123"
        );
        List<Record> file2Records = new ArrayList<>();

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "empty.csv", file1Records, file2Records
        );

        assertEquals(0, result.getMatchingRecords());
        assertEquals(1, result.getUnmatchedFile1Count());
        assertEquals(0, result.getUnmatchedFile2Count());
        assertEquals(0, result.getSimilarRecords().size());
        assertEquals(1, result.getTotalRecordsFile1());
        assertEquals(0, result.getTotalRecordsFile2());
    }

    @Test
    void testSimilarRecordsWithMissingTransactionId() {
        List<Record> file1Records = new ArrayList<>();
        List<Record> file2Records = new ArrayList<>();

        // Create records without TransactionID
        Map<String, Integer> headers = Map.of("Amount", 0, "Description", 1);
        Record record1 = new Record(1, List.of("100.00", "Payment"), headers);
        Record record2 = new Record(1, List.of("100.00", "Payment"), headers);

        file1Records.add(record1);
        file2Records.add(record2);

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(0, result.getMatchingRecords());
        assertEquals(1, result.getUnmatchedFile1Count());
        assertEquals(1, result.getUnmatchedFile2Count());
        assertEquals(0, result.getSimilarRecords().size());
    }

    @Test
    void testSimilarRecordsWithSameContent() {
        // Records with same TransactionID but identical content should be exact matches, not similar
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123"
        );
        List<Record> file2Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123"
        );

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(1, result.getMatchingRecords()); // Should be exact match
        assertEquals(0, result.getSimilarRecords().size()); // Not similar
    }

    @Test
    void testReconcileWithDuplicateTransactionIds() {
        List<Record> file1Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123",
            "TXN001,Payment,100.00,WALLET123"  // Duplicate
        );
        List<Record> file2Records = createTestRecords(
            "TransactionID,TransactionNarrative,Amount,WalletReference",
            "TXN001,Payment,100.00,WALLET123"
        );

        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        assertEquals(1, result.getMatchingRecords()); // One exact match
        assertEquals(1, result.getUnmatchedFile1Count()); // One duplicate left in file1
        assertEquals(0, result.getUnmatchedFile2Count());
        assertEquals(0, result.getSimilarRecords().size());
    }

    private List<Record> createTestRecords(String... csvLines) {
        List<Record> records = new ArrayList<>();
        
        if (csvLines.length == 0) {
            return records;
        }

        // Create header mapping from first line
        String[] headers = csvLines[0].split(",");
        Map<String, Integer> headerMapping = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            headerMapping.put(headers[i].trim(), i);
        }

        // Create records from each line (starting from second line, since first is headers)
        for (int i = 1; i < csvLines.length; i++) {
            String[] values = csvLines[i].split(",");
            List<String> valueList = Arrays.asList(values);
            Record record = new Record(i, valueList, headerMapping); // Use i as row number (not i+1)
            records.add(record);
        }

        return records;
    }
}
