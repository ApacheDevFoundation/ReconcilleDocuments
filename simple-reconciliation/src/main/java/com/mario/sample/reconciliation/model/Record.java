package com.mario.sample.reconciliation.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a CSV record with header mapping and values.
 */
public class Record {
    
    private final Map<String, Integer> headerMapping;
    private final int rowNumber;
    private final List<String> values;

    public Record(int rowNumber, List<String> values, Map<String, Integer> headerMapping) {
        if (rowNumber < 0) {
            throw new IllegalArgumentException("rowNumber cannot be less than 0.");
        }
        this.rowNumber = rowNumber;
        this.values = values != null ? Collections.unmodifiableList(values) : Collections.emptyList();
        this.headerMapping = Collections.unmodifiableMap(headerMapping);
    }

    @Override
    public boolean equals(Object obj) {
        if (!Record.class.isInstance(obj)) {
            return false;
        }
        Record other = (Record) obj;
        try {
            for (String header : headerMapping.keySet()) {
                String thisValue = this.get(header);
                String otherValue = other.get(header);
                if (!Objects.equals(thisValue, otherValue)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(rowNumber, values);
    }

    @Override
    public String toString() {
        return String.format("Row: %d, Values: [%s]", getRow(), 
            values.stream().collect(Collectors.joining(", ")));
    }

    public String get(String headerName) {
        Integer index = headerMapping.get(headerName);
        if (index == null) {
            throw new IllegalArgumentException(String.format(
                "Header '%s' not found. Available headers: %s", 
                headerName, headerMapping.keySet()));
        }
        if (index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    public String get(int index) {
        if (index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    public List<String> getValues() {
        return values;
    }

    public Map<String, Integer> getHeaderMapping() {
        return headerMapping;
    }

    public int getRow() {
        return rowNumber;
    }
}
