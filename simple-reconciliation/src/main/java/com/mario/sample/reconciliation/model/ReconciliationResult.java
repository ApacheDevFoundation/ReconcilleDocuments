package com.mario.sample.reconciliation.model;

import java.util.List;

/**
 * Represents the result of reconciliation between two CSV files.
 */
public class ReconciliationResult {
    
    private final String file1Name;
    private final String file2Name;
    private final int totalRecordsFile1;
    private final int totalRecordsFile2;
    private final int matchingRecords;
    private final List<Record> unmatchedFile1;
    private final List<Record> unmatchedFile2;
    private final List<RecordPair> similarRecords;

    public ReconciliationResult(String file1Name, String file2Name, 
                              int totalRecordsFile1, int totalRecordsFile2,
                              int matchingRecords, List<Record> unmatchedFile1, 
                              List<Record> unmatchedFile2, List<RecordPair> similarRecords) {
        this.file1Name = file1Name;
        this.file2Name = file2Name;
        this.totalRecordsFile1 = totalRecordsFile1;
        this.totalRecordsFile2 = totalRecordsFile2;
        this.matchingRecords = matchingRecords;
        this.unmatchedFile1 = unmatchedFile1;
        this.unmatchedFile2 = unmatchedFile2;
        this.similarRecords = similarRecords;
    }

    public String getFile1Name() { return file1Name; }
    public String getFile2Name() { return file2Name; }
    public int getTotalRecordsFile1() { return totalRecordsFile1; }
    public int getTotalRecordsFile2() { return totalRecordsFile2; }
    public int getMatchingRecords() { return matchingRecords; }
    public int getUnmatchedFile1Count() { return unmatchedFile1.size(); }
    public int getUnmatchedFile2Count() { return unmatchedFile2.size(); }
    public List<Record> getUnmatchedFile1() { return unmatchedFile1; }
    public List<Record> getUnmatchedFile2() { return unmatchedFile2; }
    public List<RecordPair> getSimilarRecords() { return similarRecords; }
}
