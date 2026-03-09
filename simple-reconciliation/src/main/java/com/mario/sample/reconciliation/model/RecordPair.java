package com.mario.sample.reconciliation.model;

/**
 * Represents a pair of records that are similar or related.
 */
public class RecordPair {
    
    private final Record record1;
    private final Record record2;

    public RecordPair(Record record1, Record record2) {
        if (record1 == null && record2 == null) {
            throw new IllegalArgumentException("At least one record must not be null.");
        }
        this.record1 = record1;
        this.record2 = record2;
    }

    public Record getRecord1() { return record1; }
    public Record getRecord2() { return record2; }
}
