package com.mario.sample.reconciliation.service;

import com.mario.sample.reconciliation.model.Record;
import com.mario.sample.reconciliation.model.RecordPair;
import com.mario.sample.reconciliation.model.ReconciliationResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for performing reconciliation between two sets of records.
 */
@Service
public class ReconciliationService {

    private static final String DEFAULT_KEY_COLUMN = "TransactionID";

    public ReconciliationResult reconcile(String file1Name, String file2Name, 
                                        List<Record> file1Records, List<Record> file2Records) {
        return reconcile(file1Name, file2Name, file1Records, file2Records, DEFAULT_KEY_COLUMN);
    }

    public ReconciliationResult reconcile(String file1Name, String file2Name, 
                                        List<Record> file1Records, List<Record> file2Records,
                                        String keyColumn) {
        
        // Find exact matches
        List<Record> unmatchedFile1 = new ArrayList<>(file1Records);
        List<Record> unmatchedFile2 = new ArrayList<>(file2Records);
        List<Record> matchedFile1 = new ArrayList<>();
        List<Record> matchedFile2 = new ArrayList<>();

        // Find identical records
        for (Iterator<Record> it1 = unmatchedFile1.iterator(); it1.hasNext();) {
            Record record1 = it1.next();
            for (Iterator<Record> it2 = unmatchedFile2.iterator(); it2.hasNext();) {
                Record record2 = it2.next();
                
                // Check if both records have the key column and they match
                try {
                    String key1 = record1.get(keyColumn);
                    String key2 = record2.get(keyColumn);
                    
                    if (key1 != null && key2 != null && 
                        key1.equals(key2) && record1.equals(record2)) {
                        matchedFile1.add(record1);
                        matchedFile2.add(record2);
                        it1.remove();
                        it2.remove();
                        break;
                    }
                } catch (Exception e) {
                    // Skip records that don't have the key column
                    continue;
                }
            }
        }

        // Find similar records (same key but different other fields)
        List<RecordPair> similarRecords = new ArrayList<>();
        
        // Convert to arrays to avoid iterator modification issues
        List<Record> file1Copy = new ArrayList<>(unmatchedFile1);
        List<Record> file2Copy = new ArrayList<>(unmatchedFile2);
        
        for (Record record1 : file1Copy) {
            for (Record record2 : file2Copy) {
                if (areSimilar(record1, record2, keyColumn)) {
                    similarRecords.add(new RecordPair(record1, record2));
                    unmatchedFile1.remove(record1);
                    unmatchedFile2.remove(record2);
                    break;
                }
            }
        }

        return new ReconciliationResult(
            file1Name, file2Name,
            file1Records.size(), file2Records.size(),
            matchedFile1.size(),
            unmatchedFile1, unmatchedFile2,
            similarRecords
        );
    }

    private boolean areSimilar(Record record1, Record record2, String keyColumn) {
        try {
            // Check if key column matches
            String key1 = record1.get(keyColumn);
            String key2 = record2.get(keyColumn);
            
            if (key1 == null || key2 == null) {
                return false;
            }
            
            if (!key1.equals(key2)) {
                return false;
            }
            
            // Check if other fields are different (making them similar but not identical)
            boolean hasDifferences = false;
            for (String header : record1.getHeaderMapping().keySet()) {
                if (keyColumn.equals(header)) {
                    continue; // Skip key column as we already know it matches
                }
                
                String value1 = record1.get(header);
                String value2 = record2.get(header);
                
                if (!Objects.equals(value1, value2)) {
                    hasDifferences = true;
                    break;
                }
            }
            
            return hasDifferences;
            
        } catch (Exception e) {
            return false;
        }
    }
}
