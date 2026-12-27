package com.tripdesk.labs;

import com.tripdesk.extract.InvoiceBatch;
import com.tripdesk.extract.InvoiceReader;
import com.tripdesk.offline.StandIn;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lab 9: perfect JSON, wrong numbers. */
public class Lab09 {

    static final String SEA_BREEZE = """
        SEA BREEZE HOTEL, GOA          Date: 12 Jan 2027
        Room, 3 nights x 4,500 ........ 13,500
        Breakfast ..................... 1,500
        Airport pickup ................ 1,200
        TOTAL ......................... 16,200""";
    static final String NO_DATE = """
        Kochi Backwater Tours
        Houseboat, half day ... 6,000
        TOTAL ................. 6,000""";
    static final String DISAGREES = """
        Manali Adventure Co.           Date: 3 Jan 2027
        Rafting 4 x 900 ............... 3,600
        Photos ........................ 500
        TOTAL ......................... 4,600""";

    /** Money in paise. */
    static String invoice(String name, String date, String category, String lines, long total, boolean conflict) {
        return """
            {"supplierName":"%s","invoiceDate":%s,"category":"%s","categoryDetail":null,
             "lines":[%s],"statedTotalPaise":%d,"conflictDetected":%b}"""
            .formatted(name, date == null ? "null" : "\"" + date + "\"", category, lines, total, conflict);
    }

    static String line(String what, long paise) {
        return "{\"description\":\"%s\",\"amountPaise\":%d}".formatted(what, paise);
    }

    static final String ROOM = line("Room, 3 nights", 1_350_000) + "," + line("Breakfast", 150_000) + ",";
    static final String MISREAD = invoice("Sea Breeze Hotel", "2027-01-12", "HOTEL", ROOM + line("Airport pickup", 12_000), 1_620_000, false);
    static final String CORRECT = invoice("Sea Breeze Hotel", "2027-01-12", "HOTEL", ROOM + line("Airport pickup", 120_000), 1_620_000, false);

    public static void main(String[] args) {
        try (StandIn s = new StandIn()
                .thenText(MISREAD).thenText(CORRECT)
                .thenText(invoice("Kochi Backwater Tours", null, "ACTIVITY", line("Houseboat, half day", 600_000), 600_000, false))
                .thenText(invoice("Manali Adventure Co.", "2027-01-03", "ACTIVITY",
                    line("Rafting", 360_000) + "," + line("Photos", 50_000), 460_000, true))) {
            InvoiceReader reader = new InvoiceReader(Lab.client(args, s), Lab.MODEL);
            show("Sea Breeze Hotel", reader.read(SEA_BREEZE));
            show("Kochi Backwater Tours", reader.read(NO_DATE));
            show("Manali Adventure Co.", reader.read(DISAGREES));
        }
        if (!Lab.live(args)) overnight(args);
    }

    static void show(String name, InvoiceReader.Outcome out) {
        System.out.println(name + "  ->  " + out.route() + " after " + out.attempts() + (out.attempts() == 1 ? " try" : " tries"));
        out.reasons().forEach(r -> System.out.println("   " + r));
    }

    /** Four invoices go in as A, B, C, D. The answers come back in another order, and two aren't usable. */
    static void overnight(String[] args) {
        try (StandIn s = new StandIn().batchResults(String.join("\n",
                answer("INV-C", "end_turn", "third"), answer("INV-A", "end_turn", "first"),
                "{\"custom_id\":\"INV-D\",\"result\":{\"type\":\"expired\"}}",
                answer("INV-B", "refusal", "")))) {
            System.out.println("\nOvernight batch:");
            InvoiceBatch batch = new InvoiceBatch(
                com.anthropic.client.okhttp.AnthropicOkHttpClient.builder().apiKey("offline").baseUrl(s.url()).build(), Lab.MODEL);
            Map<String, String> invoices = new LinkedHashMap<>();
            for (String id : new String[] {"INV-A", "INV-B", "INV-C", "INV-D"}) invoices.put(id, SEA_BREEZE);
            InvoiceBatch.Results r = batch.collect(batch.submit(invoices));
            System.out.println("   done:       " + r.done());
            System.out.println("   send again: " + r.sendAgain());
        }
    }

    static String answer(String id, String stop, String text) {
        String content = text.isEmpty() ? "" : "{\"type\":\"text\",\"text\":\"" + text + "\"}";
        return """
            {"custom_id":"%s","result":{"type":"succeeded","message":{"id":"msg_1","type":"message","role":"assistant",\
            "model":"stand-in","content":[%s],"stop_reason":"%s","stop_sequence":null,\
            "usage":{"input_tokens":0,"output_tokens":0}}}}""".formatted(id, content, stop);
    }
}
