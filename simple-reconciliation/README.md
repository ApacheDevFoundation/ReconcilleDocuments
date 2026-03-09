# Generic CSV Reconciliation API

A simple reconciliation engine built with Spring Boot. Upload **any two CSV files**, specify which column is the unique key, and the service finds exact matches, similar records, and unmatched rows.

Works for bank transactions, stock trades, warehouse inventory — any tabular data.

## 🚀 Features

- **Generic CSV & PDF Reconciliation**: Works with CSV and PDF files — just specify the key column
- **Auto-detect Key Column**: If no key column specified, automatically uses the first column
- **Intelligent Matching**:
  - Exact matches (same key and all fields identical)
  - Similar records (same key but different values in other fields)
  - Unmatched records (key exists in only one file)
- **PDF Table Extraction**: Upload PDF files containing tabular data (bank statements, reports)
- **Auto File Detection**: Automatically detects CSV vs PDF by file extension
- **Error Handling**: Proper error responses for invalid files

## 📊 API Endpoints

```
POST /api/reconcile          # Upload 2 CSVs, get reconciliation result
GET  /api/reconcile/health   # Health check
```

### POST /api/reconcile

| Parameter | Required | Description |
|-----------|----------|-------------|
| `file1` | Yes | First file (CSV or PDF) |
| `file2` | Yes | Second file (CSV or PDF) |
| `keyColumn` | No | Column name to match by. Default: `auto` (uses first column) |

## 🏃‍♂️ Quick Start

### Prerequisites
- Java 21 or higher
- Maven 3.6 or higher

### Run
```bash
mvn clean install
mvn spring-boot:run
```

App starts at **http://localhost:8080**

## 📝 Usage Examples

### 1. Bank Transactions (key: TransactionID)
```bash
curl -X POST http://localhost:8080/api/reconcile \
  -F "file1=@samples/bank/bank_system1.csv" \
  -F "file2=@samples/bank/bank_system2.csv" \
  -F "keyColumn=TransactionID"
```

### 2. Stock Trades (key: TradeID)
```bash
curl -X POST http://localhost:8080/api/reconcile \
  -F "file1=@samples/stock/broker_trades.csv" \
  -F "file2=@samples/stock/exchange_trades.csv" \
  -F "keyColumn=TradeID"
```

### 3. Warehouse / Yard Inventory (key: SKU)
```bash
curl -X POST http://localhost:8080/api/reconcile \
  -F "file1=@samples/inventory/warehouse_stock.csv" \
  -F "file2=@samples/inventory/system_stock.csv" \
  -F "keyColumn=SKU"
```

### 4. Auto-detect Key Column (uses first column)
```bash
curl -X POST http://localhost:8080/api/reconcile \
  -F "file1=@samples/bank/bank_system1.csv" \
  -F "file2=@samples/bank/bank_system2.csv"
```

### Response
```json
{
  "file1Name": "bank_system1.csv",
  "file2Name": "bank_system2.csv",
  "totalRecordsFile1": 5,
  "totalRecordsFile2": 5,
  "matchingRecords": 3,
  "unmatchedFile1Count": 1,
  "unmatchedFile2Count": 1,
  "unmatchedFile1": [ ... ],
  "unmatchedFile2": [ ... ],
  "similarRecords": [
    {
      "record1": { "row": 3, "values": ["TXN002", "Transfer", "50.00"] },
      "record2": { "row": 3, "values": ["TXN002", "Transfer", "55.00"] }
    }
  ]
}
```

## 📁 File Format

### CSV
- First row must be headers
- Comma-separated values
- Max file size: 50MB

### PDF
- Must contain tabular data with headers in the first row
- Supports comma, pipe (`|`), tab, or space-delimited tables
- Text is extracted automatically using Apache PDFBox

### Common
- Specify `keyColumn` to tell the service which column is the unique identifier
- If omitted, the first column is used as the key

### Sample CSV Files Included

| Domain | Files | Key Column |
|--------|-------|------------|
| **Banking** | `samples/bank/bank_system1.csv`, `bank_system2.csv` | `TransactionID` |
| **Stock Trading** | `samples/stock/broker_trades.csv`, `exchange_trades.csv` | `TradeID` |
| **Inventory/Yard** | `samples/inventory/warehouse_stock.csv`, `system_stock.csv` | `SKU` |

## 🔧 How It Works

```
User uploads 2 files (CSV or PDF) + keyColumn
        │
        ▼
  ReconciliationController (REST API)
        │
        ├── .csv? → CSVParserService.parseCSV()   → List<Record>
        ├── .pdf? → PDFParserService.parsePDF()   → List<Record>
        │
        └── ReconciliationService.reconcile()  → ReconciliationResult
              │
              ├── Pass 1: Find EXACT matches (same key + all values identical)
              ├── Pass 2: Find SIMILAR records (same key + some values differ)
              └── Remaining = UNMATCHED
```

## 🧪 Testing

```bash
mvn test
```

**30 tests** covering:
- CSV parsing (headers, values, empty files, quoted fields)
- PDF parsing (comma/pipe delimited tables, empty PDFs, header detection)
- Core reconciliation logic (exact, similar, unmatched, edge cases)
- Controller endpoints (success, errors, validation)
- End-to-end integration test

## 📂 Project Structure

```
src/main/java/
  controller/
    ReconciliationController.java   ← REST API endpoint
  model/
    Record.java                     ← One CSV row
    RecordPair.java                 ← Pair of similar records
    ReconciliationResult.java       ← Output of reconciliation
  service/
    CSVParserService.java           ← Parses CSV into Records
    PDFParserService.java           ← Extracts tables from PDF into Records
    ReconciliationService.java      ← Core matching logic
samples/
  bank/                             ← Bank transaction CSVs
  stock/                            ← Stock trade CSVs
  inventory/                        ← Warehouse inventory CSVs
```

## 📄 License

This project is for educational and demonstration purposes.
