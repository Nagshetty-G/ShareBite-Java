package com.sharebite.model;

/**
 * Interface implemented by models that can be exported to CSV reports.
 */
public interface Exportable {
    String csvHeader();
    String toCsvRow();
}
