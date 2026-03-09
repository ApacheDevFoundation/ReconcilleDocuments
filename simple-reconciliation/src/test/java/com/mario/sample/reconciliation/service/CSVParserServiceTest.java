package com.mario.sample.reconciliation.service;

import com.mario.sample.reconciliation.model.Record;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CSVParserServiceTest {

    private CSVParserService csvParserService;

    @BeforeEach
    void setUp() {
        csvParserService = new CSVParserService();
    }

    @Test
    void testParseValidCSV() throws IOException {
        String csvContent = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                           "TXN001,Payment to Merchant,100.00,WALLET123\n" +
                           "TXN002,Transfer from Account,50.00,WALLET456";

        MultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        assertEquals(2, records.size());
        
        Record firstRecord = records.get(0);
        assertEquals(2, firstRecord.getRow());
        assertEquals("TXN001", firstRecord.get("TransactionID"));
        assertEquals("Payment to Merchant", firstRecord.get("TransactionNarrative"));
        assertEquals("100.00", firstRecord.get("Amount"));
        assertEquals("WALLET123", firstRecord.get("WalletReference"));

        Record secondRecord = records.get(1);
        assertEquals(3, secondRecord.getRow());
        assertEquals("TXN002", secondRecord.get("TransactionID"));
        assertEquals("Transfer from Account", secondRecord.get("TransactionNarrative"));
        assertEquals("50.00", secondRecord.get("Amount"));
        assertEquals("WALLET456", secondRecord.get("WalletReference"));
    }

    @Test
    void testParseCSVWithQuotedFields() throws IOException {
        String csvContent = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                           "TXN001,\"Payment with, comma\",100.00,WALLET123\n" +
                           "TXN002,\"Payment with \"\"quotes\"\"\",50.00,WALLET456";

        MultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        assertEquals(2, records.size());
        
        Record firstRecord = records.get(0);
        assertEquals("Payment with, comma", firstRecord.get("TransactionNarrative"));

        Record secondRecord = records.get(1);
        assertEquals("Payment with \"quotes\"", secondRecord.get("TransactionNarrative"));
    }

    @Test
    void testParseEmptyCSV() throws IOException {
        String csvContent = "";

        MultipartFile file = new MockMultipartFile(
            "file", "empty.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        assertEquals(0, records.size());
    }

    @Test
    void testParseCSVWithEmptyLines() throws IOException {
        String csvContent = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                           "TXN001,Payment to Merchant,100.00,WALLET123\n" +
                           "\n" +
                           "TXN002,Transfer from Account,50.00,WALLET456\n" +
                           "\n";

        MultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        assertEquals(2, records.size());
        assertEquals("TXN001", records.get(0).get("TransactionID"));
        assertEquals("TXN002", records.get(1).get("TransactionID"));
    }

    @Test
    void testParseCSVWithHeaderOnly() throws IOException {
        String csvContent = "TransactionID,TransactionNarrative,Amount,WalletReference";

        MultipartFile file = new MockMultipartFile(
            "file", "headers.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        assertEquals(0, records.size());
    }

    @Test
    void testHeaderMapping() throws IOException {
        String csvContent = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                           "TXN001,Payment,100.00,WALLET123";

        MultipartFile file = new MockMultipartFile(
            "file", "test.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        Record record = records.get(0);
        Map<String, Integer> headerMapping = record.getHeaderMapping();

        assertEquals(4, headerMapping.size());
        assertEquals(0, headerMapping.get("TransactionID"));
        assertEquals(1, headerMapping.get("TransactionNarrative"));
        assertEquals(2, headerMapping.get("Amount"));
        assertEquals(3, headerMapping.get("WalletReference"));
    }

    @Test
    void testParseCSVWithUnequalColumns() throws IOException {
        String csvContent = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                           "TXN001,Payment,100.00\n" +  // Missing last column
                           "TXN002,Transfer,50.00,WALLET456,Extra"; // Extra column

        MultipartFile file = new MockMultipartFile(
            "file", "unequal.csv", "text/csv", csvContent.getBytes()
        );

        List<Record> records = csvParserService.parseCSV(file);

        assertEquals(2, records.size());
        
        Record firstRecord = records.get(0);
        assertEquals("TXN001", firstRecord.get("TransactionID"));
        assertEquals(null, firstRecord.get("WalletReference")); // Null for missing column

        Record secondRecord = records.get(1);
        assertEquals("TXN002", secondRecord.get("TransactionID"));
        assertEquals("Extra", secondRecord.get(4)); // Extra column indexed by number
    }
}
