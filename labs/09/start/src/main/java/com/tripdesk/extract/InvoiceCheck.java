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

        // TODO fixable: the lines don't add up to the printed total, or the date isn't YYYY-MM-DD
        // TODO missing: no date or no total is printed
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
