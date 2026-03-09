package com.mario.sample.reconciliation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mario.sample.reconciliation.model.Record;
import com.mario.sample.reconciliation.model.ReconciliationResult;
import com.mario.sample.reconciliation.service.CSVParserService;
import com.mario.sample.reconciliation.service.PDFParserService;
import com.mario.sample.reconciliation.service.ReconciliationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReconciliationController.class)
class ReconciliationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CSVParserService csvParserService;

    @MockBean
    private PDFParserService pdfParserService;

    @MockBean
    private ReconciliationService reconciliationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testReconcileFilesSuccess() throws Exception {
        // Mock CSV parsing
        when(csvParserService.parseCSV(any())).thenReturn(new ArrayList<>());

        // Mock reconciliation result
        ReconciliationResult mockResult = new ReconciliationResult(
            "file1.csv", "file2.csv",
            10, 8, 6,
            new ArrayList<>(), new ArrayList<>(),
            new ArrayList<>()
        );
        when(reconciliationService.reconcile(anyString(), anyString(), any(), any(), anyString()))
            .thenReturn(mockResult);

        // Create mock files
        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "file1.csv", "text/csv", "id,name\n1,test".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "file2", "file2.csv", "text/csv", "id,name\n2,test".getBytes()
        );

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(file2))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.file1Name").value("file1.csv"))
                .andExpect(jsonPath("$.file2Name").value("file2.csv"))
                .andExpect(jsonPath("$.totalRecordsFile1").value(10))
                .andExpect(jsonPath("$.totalRecordsFile2").value(8))
                .andExpect(jsonPath("$.matchingRecords").value(6));
    }

    @Test
    void testReconcileFilesWithEmptyFiles() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "empty.csv", "text/csv", "".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "file2", "empty.csv", "text/csv", "".getBytes()
        );

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(file2))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testReconcileFilesWithMissingFile() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "file1.csv", "text/csv", "id,name\n1,test".getBytes()
        );
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file2", "empty.csv", "text/csv", "".getBytes()
        );

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(emptyFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testReconcileFilesWithParsingException() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "file1.csv", "text/csv", "invalid,csv".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "file2", "file2.csv", "text/csv", "invalid,csv".getBytes()
        );

        // Mock parsing exception
        when(csvParserService.parseCSV(any()))
            .thenThrow(new RuntimeException("Invalid CSV format"));

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(file2))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testReconcileFilesWithReconciliationException() throws Exception {
        // Mock CSV parsing
        when(csvParserService.parseCSV(any())).thenReturn(new ArrayList<>());

        // Mock reconciliation exception
        when(reconciliationService.reconcile(anyString(), anyString(), any(), any(), anyString()))
            .thenThrow(new RuntimeException("Reconciliation failed"));

        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "file1.csv", "text/csv", "id,name\n1,test".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "file2", "file2.csv", "text/csv", "id,name\n2,test".getBytes()
        );

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(file2))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/reconcile/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Reconciliation API is running"));
    }

    @Test
    void testReconcileFilesWithRealData() throws Exception {
        // Create mock records
        List<Record> mockRecords = new ArrayList<>();
        when(csvParserService.parseCSV(any())).thenReturn(mockRecords);

        // Create detailed mock result
        ReconciliationResult mockResult = new ReconciliationResult(
            "sample1.csv", "sample2.csv",
            3, 3, 1,
            new ArrayList<>(), new ArrayList<>(),
            new ArrayList<>()
        );
        when(reconciliationService.reconcile(anyString(), anyString(), any(), any(), anyString()))
            .thenReturn(mockResult);

        String csvContent1 = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                             "TXN001,Payment to Merchant,100.00,WALLET123\n" +
                             "TXN002,Transfer from Account,50.00,WALLET456\n" +
                             "TXN003,Deposit,25.00,WALLET789";

        String csvContent2 = "TransactionID,TransactionNarrative,Amount,WalletReference\n" +
                             "TXN001,Payment to Merchant,100.00,WALLET123\n" +
                             "TXN002,Transfer from Account,55.00,WALLET456\n" +
                             "TXN004,Withdrawal,75.00,WALLET012";

        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "sample1.csv", "text/csv", csvContent1.getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "file2", "sample2.csv", "text/csv", csvContent2.getBytes()
        );

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(file2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.file1Name").value("sample1.csv"))
                .andExpect(jsonPath("$.file2Name").value("sample2.csv"));
    }

    @Test
    void testReconcileFilesContentType() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
            "file1", "file1.csv", "text/csv", "id,name\n1,test".getBytes()
        );
        MockMultipartFile file2 = new MockMultipartFile(
            "file2", "file2.csv", "text/csv", "id,name\n2,test".getBytes()
        );

        when(csvParserService.parseCSV(any())).thenReturn(new ArrayList<>());
        when(reconciliationService.reconcile(anyString(), anyString(), any(), any(), anyString()))
            .thenReturn(new ReconciliationResult("file1.csv", "file2.csv", 1, 1, 0, 
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));

        mockMvc.perform(multipart("/api/reconcile")
                .file(file1)
                .file(file2))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
