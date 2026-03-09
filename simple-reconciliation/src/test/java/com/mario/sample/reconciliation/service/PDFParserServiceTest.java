package com.mario.sample.reconciliation.service;

import com.mario.sample.reconciliation.model.Record;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PDFParserServiceTest {

    private PDFParserService pdfParserService;

    @BeforeEach
    void setUp() {
        pdfParserService = new PDFParserService();
    }

    @Test
    void testParsePDFWithCommaDelimitedTable() throws Exception {
        byte[] pdfBytes = createPDF(
            "TransactionID,Amount,Description",
            "TXN001,100.00,Payment",
            "TXN002,50.00,Transfer"
        );

        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", pdfBytes
        );

        List<Record> records = pdfParserService.parsePDF(file);

        assertEquals(2, records.size());
        assertEquals("TXN001", records.get(0).get("TransactionID"));
        assertEquals("100.00", records.get(0).get("Amount"));
        assertEquals("Payment", records.get(0).get("Description"));
        assertEquals("TXN002", records.get(1).get("TransactionID"));
    }

    @Test
    void testParsePDFWithPipeDelimitedTable() throws Exception {
        byte[] pdfBytes = createPDF(
            "SKU|ProductName|Quantity",
            "SKU-001|Steel Beam|500",
            "SKU-002|Copper Pipe|1200"
        );

        MockMultipartFile file = new MockMultipartFile(
            "file", "inventory.pdf", "application/pdf", pdfBytes
        );

        List<Record> records = pdfParserService.parsePDF(file);

        assertEquals(2, records.size());
        assertEquals("SKU-001", records.get(0).get("SKU"));
        assertEquals("500", records.get(0).get("Quantity"));
    }

    @Test
    void testParseEmptyPDF() throws Exception {
        byte[] pdfBytes = createEmptyPDF();

        MockMultipartFile file = new MockMultipartFile(
            "file", "empty.pdf", "application/pdf", pdfBytes
        );

        List<Record> records = pdfParserService.parsePDF(file);

        assertTrue(records.isEmpty());
    }

    @Test
    void testParsePDFHeaderDetection() throws Exception {
        byte[] pdfBytes = createPDF(
            "TradeID,Symbol,Price",
            "T1001,AAPL,185.50"
        );

        MockMultipartFile file = new MockMultipartFile(
            "file", "trades.pdf", "application/pdf", pdfBytes
        );

        List<Record> records = pdfParserService.parsePDF(file);

        assertEquals(1, records.size());
        assertNotNull(records.get(0).getHeaderMapping().get("TradeID"));
        assertNotNull(records.get(0).getHeaderMapping().get("Symbol"));
        assertNotNull(records.get(0).getHeaderMapping().get("Price"));
    }

    private byte[] createPDF(String... lines) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setFont(new PDType1Font(Standard14Fonts.FontName.COURIER), 12);
                float y = 700;
                for (String line : lines) {
                    content.beginText();
                    content.newLineAtOffset(50, y);
                    content.showText(line);
                    content.endText();
                    y -= 20;
                }
            }

            document.save(out);
            return out.toByteArray();
        }
    }

    private byte[] createEmptyPDF() throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.save(out);
            return out.toByteArray();
        }
    }
}
