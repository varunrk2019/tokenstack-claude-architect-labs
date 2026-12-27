package com.tripdesk.extract;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** The checks a schema can't do. fixable: asking again can help. missing: it can't, the paper doesn't say it. */
public record InvoiceCheck(List<String> fixable, List<String> missing) {

    public static InvoiceCheck of(SupplierInvoice inv) {
        List<String> fixable = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        long sum = inv.calculatedTotalPaise();
        if (inv.statedTotalPaise() == null) {
            missing.add("The invoice prints no total.");
        } else if (inv.statedTotalPaise() != sum && !inv.conflictDetected()) {
            fixable.add("The lines add up to %d paise, but the printed total is %d paise. Read the lines again."
                .formatted(sum, inv.statedTotalPaise()));
        }
        if (inv.invoiceDate() == null) {
            missing.add("The invoice prints no date.");
        } else if (!isDate(inv.invoiceDate())) {
            fixable.add("invoiceDate must be YYYY-MM-DD, not '" + inv.invoiceDate() + "'.");
        }
        return new InvoiceCheck(fixable, missing);
    }

    private static boolean isDate(String text) {
        try {
            LocalDate.parse(text);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
