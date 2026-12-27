package com.tripdesk.extract;

import java.util.List;

/** Same shape as invoice.schema.json. Money is in paise. Date, detail and total are null when not printed. */
public record SupplierInvoice(
    String supplierName,
    String invoiceDate,
    Category category,
    String categoryDetail,
    List<Line> lines,
    Long statedTotalPaise,
    boolean conflictDetected) {

    public enum Category { HOTEL, TRANSPORT, ACTIVITY, UNCLEAR, OTHER }

    public record Line(String description, long amountPaise) {}

    long calculatedTotalPaise() {
        return lines.stream().mapToLong(Line::amountPaise).sum();
    }
}
