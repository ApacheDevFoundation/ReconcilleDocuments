package com.mario.sample.reconciliation;

import com.mario.sample.reconciliation.model.Record;
import com.mario.sample.reconciliation.model.ReconciliationResult;
import com.mario.sample.reconciliation.service.CSVParserService;
import com.mario.sample.reconciliation.service.ReconciliationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SimpleReconciliationApplicationIntegrationTest {

    @Autowired
    private CSVParserService csvParserService;

    @Autowired
    private ReconciliationService reconciliationService;

    @Test
    void testFullReconciliationWorkflow() throws IOException {
        // Create test CSV data
        String csvContent1 = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                             "TXN001,Payment to Merchant,100.00,WALLET123\n" +
                             "TXN002,Transfer from Account,50.00,WALLET456\n" +
                             "TXN003,Deposit,25.00,WALLET789";

        String csvContent2 = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                             "TXN001,Payment to Merchant,100.00,WALLET123\n" +
                             "TXN002,Transfer from Account,55.00,WALLET456\n" +
                             "TXN004,Withdrawal,75.00,WALLET012";

        // Create mock files
        MultipartFile file1 = new MockMultipartFile(
            "file1", "file1.csv", "text/csv", csvContent1.getBytes()
        );
        MultipartFile file2 = new MockMultipartFile(
            "file2", "file2.csv", "text/csv", csvContent2.getBytes()
        );

        // Parse CSV files
        List<Record> file1Records = csvParserService.parseCSV(file1);
        List<Record> file2Records = csvParserService.parseCSV(file2);

        // Verify parsing
        assertEquals(3, file1Records.size());
        assertEquals(3, file2Records.size());

        // Perform reconciliation
        ReconciliationResult result = reconciliationService.reconcile(
            "file1.csv", "file2.csv", file1Records, file2Records
        );

        // Verify results
        assertEquals("file1.csv", result.getFile1Name());
        assertEquals("file2.csv", result.getFile2Name());
        assertEquals(3, result.getTotalRecordsFile1());
        assertEquals(3, result.getTotalRecordsFile2());
        assertEquals(1, result.getMatchingRecords()); // TXN001
        assertEquals(1, result.getUnmatchedFile1Count()); // TXN003
        assertEquals(1, result.getUnmatchedFile2Count()); // TXN004
        assertEquals(1, result.getSimilarRecords().size()); // TXN002
    }

    @Test
    void testApplicationContextLoads() {
        // Test that Spring context loads successfully
        assertNotNull(csvParserService);
        assertNotNull(reconciliationService);
    }
}
